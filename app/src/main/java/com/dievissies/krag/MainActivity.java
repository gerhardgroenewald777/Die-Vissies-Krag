package com.dievissies.krag;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class MainActivity extends Activity {

    private final int bg = Color.rgb(18, 20, 20);
    private final int green = Color.rgb(57, 255, 20);
    private final int white = Color.WHITE;
    private final int grey = Color.LTGRAY;

    private SharedPreferences prefs;

    private TextView dateText, dayText, nightText;
    private TextView monthlyText, morningText, eveningText;
    private TextView purchaseText, historyText;

    private String dateFormat = "dd/MM/yyyy";

    private String today() {
        return new SimpleDateFormat(
            dateFormat, Locale.getDefault()
        ).format(new Date());
    }

    private String now() {
        return new SimpleDateFormat(
            "HH:mm", Locale.getDefault()
        ).format(new Date());
    }

    private long currentTime() {
        return System.currentTimeMillis();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
            "DieVissiesData", MODE_PRIVATE
        );

        buildScreen();
        refresh();

        createNotificationChannel();
        requestNotificationPermission();
        scheduleReadingReminders();
    }

    private void buildScreen() {

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(22, 25, 22, 30);
        main.setBackgroundColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(main);

        TextView title = new TextView(this);
        title.setText("DIE VISSIES KRAG");
        title.setTextColor(green);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 5);
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR ELECTRICITY DASHBOARD");
        subtitle.setTextColor(grey);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 12);
        main.addView(subtitle);

        dateText = new TextView(this);
        dateText.setTextColor(green);
        dateText.setTextSize(17);
        dateText.setGravity(Gravity.CENTER);
        dateText.setPadding(0, 10, 0, 20);
        main.addView(dateText);

        heading(main, "TODAY'S CONSUMPTION");

        dayText = info(main);
        nightText = info(main);

        heading(main, "MONTHLY CONSUMPTION");

        monthlyText = info(main);

        heading(main, "LATEST METER READINGS");

        morningText = info(main);
        eveningText = info(main);

        heading(main, "ELECTRICITY PURCHASES");

        purchaseText = info(main);

        button(main, "ADD METER READING",
            () -> addReading());

        button(main, "RECORD ELECTRICITY PURCHASE",
            () -> addPurchase());

        heading(main, "TRANSACTION HISTORY");

        historyText = info(main);

        button(main, "REFRESH DASHBOARD",
            () -> refresh());

        TextView footer = new TextView(this);
        footer.setText("YOUR POWER. YOUR CONTROL.");
        footer.setTextColor(green);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 25, 0, 10);
        main.addView(footer);

        setContentView(scroll);
    }

    private void heading(LinearLayout layout, String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(green);
        text.setTextSize(18);
        text.setPadding(5, 24, 5, 10);
        layout.addView(text);
    }

    private TextView info(LinearLayout layout) {
        TextView text = new TextView(this);
        text.setTextColor(white);
        text.setTextSize(15);
        text.setPadding(16, 17, 16, 17);
        text.setBackgroundColor(Color.rgb(35, 39, 39));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 5, 0, 5);
        layout.addView(text, params);

        return text;
    }

    private void button(
        LinearLayout layout, String label, Runnable action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.BLACK);
        b.setTextSize(13);
        b.setBackgroundTintList(
            ColorStateList.valueOf(green)
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 10, 0, 5);
        layout.addView(b, params);

        b.setOnClickListener(v -> action.run());
    }

    private String period(long time) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(time);

        int hour = c.get(Calendar.HOUR_OF_DAY);

        return (hour >= 6 && hour < 18) ? "DAY" : "NIGHT";
    }

    private JSONArray getReadings() {
        try {
            return new JSONArray(
                prefs.getString("meterReadings", "[]")
            );
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void addReading() {

        EditText input = new EditText(this);
        input.setHint("Meter reading in kWh");
        input.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        long timestamp = currentTime();
        String selectedPeriod = period(timestamp);

        new AlertDialog.Builder(this)
            .setTitle("New " + selectedPeriod + " Reading")
            .setMessage(
                "Date: " + today() +
                "\nTime: " + now() +
                "\nPeriod: " + selectedPeriod +
                "\n\nEnter your meter reading:"
            )
            .setView(input)
            .setPositiveButton("SAVE", (dialog, which) -> {

                try {
                    double value = Double.parseDouble(
                        input.getText().toString().trim()
                    );

                    if (value < 0) {
                        throw new NumberFormatException();
                    }

                    JSONArray readings = getReadings();

                    if (readings.length() > 0) {
                        JSONObject previous =
                            readings.getJSONObject(
                                readings.length() - 1
                            );

                        double oldValue =
                            previous.getDouble("value");

                        long oldTime =
                            previous.getLong("timestamp");

                        if (timestamp <= oldTime) {
                            message(
                                "A reading already exists at this time."
                            );
                            return;
                        }

                        if (value < oldValue) {
                            message(
                                "The new reading is lower than the previous reading. Please check the meter value."
                            );
                            return;
                        }
                    }

                    JSONObject entry = new JSONObject();
                    entry.put("value", value);
                    entry.put("timestamp", timestamp);
                    entry.put("period", selectedPeriod);
                    entry.put("date", today());
                    entry.put("time", now());

                    readings.put(entry);

                    prefs.edit()
                        .putString(
                            "meterReadings",
                            readings.toString()
                        )
                        .apply();

                    saveHistory(
                        selectedPeriod + " Meter Reading",
                        value + " kWh"
                    );

                    refresh();
                    message("Meter reading saved!");

                } catch (Exception e) {
                    message("Please enter a valid meter reading.");
                }
            })
            .setNegativeButton("CANCEL", null)
            .show();
    }

    private void addPurchase() {

        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(15, 10, 15, 0);

        EditText amount = new EditText(this);
        amount.setHint("Amount paid (R)");
        amount.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        EditText units = new EditText(this);
        units.setHint("Units purchased (kWh)");
        units.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        fields.addView(amount);
        fields.addView(units);

        new AlertDialog.Builder(this)
            .setTitle("Electricity Purchase")
            .setView(fields)
            .setPositiveButton("SAVE", (dialog, which) -> {

                try {
                    double rand = Double.parseDouble(
                        amount.getText().toString().trim()
                    );

                    double kwh = Double.parseDouble(
                        units.getText().toString().trim()
                    );

                    if (rand <= 0 || kwh <= 0) {
                        throw new NumberFormatException();
                    }

                    float oldRand =
                        prefs.getFloat("totalRand", 0);

                    float oldUnits =
                        prefs.getFloat("totalUnits", 0);

                    prefs.edit()
                        .putFloat(
                            "totalRand",
                            oldRand + (float) rand
                        )
                        .putFloat(
                            "totalUnits",
                            oldUnits + (float) kwh
                        )
                        .apply();

                    saveHistory(
                        "Electricity Purchase",
                        String.format(
                            Locale.getDefault(),
                            "R %.2f - %.2f kWh",
                            rand, kwh
                        )
                    );

                    refresh();
                    message("Purchase saved!");

                } catch (Exception e) {
                    message("Please enter valid amounts.");
                }
            })
            .setNegativeButton("CANCEL", null)
            .show();
    }

    private void saveHistory(
        String type, String details
    ) {
        try {
            JSONObject entry = new JSONObject();

            entry.put("type", type);
            entry.put("date", today());
            entry.put("time", now());
            entry.put("details", details);

            JSONArray old = new JSONArray(
                prefs.getString("history", "[]")
            );

            JSONArray updated = new JSONArray();
            updated.put(entry);

            for (int i = 0; i < old.length() && i < 29; i++) {
                updated.put(old.getJSONObject(i));
            }

            prefs.edit()
                .putString("history", updated.toString())
                .apply();

        } catch (Exception e) {
            message("History could not be saved.");
        }
    }

    private void calculateConsumption() {

        JSONArray readings = getReadings();

        double todayDay = 0;
        double todayNight = 0;
        double monthDay = 0;
        double monthNight = 0;

        String todayDate = today();

        String monthDate =
            new SimpleDateFormat(
                "MM/yyyy", Locale.getDefault()
            ).format(new Date());

        for (int i = 1; i < readings.length(); i++) {

            try {
                JSONObject previous =
                    readings.getJSONObject(i - 1);

                JSONObject current =
                    readings.getJSONObject(i);

                double oldValue =
                    previous.getDouble("value");

                double newValue =
                    current.getDouble("value");

                long start =
                    previous.getLong("timestamp");

                long end =
                    current.getLong("timestamp");

                if (end <= start || newValue < oldValue) {
                    continue;
                }

                double usage = newValue - oldValue;

                String classification =
                    previous.optString("period", period(start));

                String startDate =
                    new SimpleDateFormat(
                        dateFormat, Locale.getDefault()
                    ).format(new Date(start));

                String startMonth =
                    new SimpleDateFormat(
                        "MM/yyyy", Locale.getDefault()
                    ).format(new Date(start));

                if (startDate.equals(todayDate)) {
                    if (classification.equals("DAY")) {
                        todayDay += usage;
                    } else {
                        todayNight += usage;
                    }
                }

                if (startMonth.equals(monthDate)) {
                    if (classification.equals("DAY")) {
                        monthDay += usage;
                    } else {
                        monthNight += usage;
                    }
                }

            } catch (Exception ignored) {
            }
        }

        dayText.setText(
            "DAY CONSUMPTION (06:00–18:00)\n" +
            String.format(
                Locale.getDefault(), "%.2f kWh", todayDay
            )
        );

        nightText.setText(
            "NIGHT CONSUMPTION (18:00–06:00)\n" +
            String.format(
                Locale.getDefault(), "%.2f kWh", todayNight
            )
        );

        monthlyText.setText(
            "MONTH: " + monthDate +
            "\nDay: " +
            String.format(
                Locale.getDefault(), "%.2f kWh", monthDay
            ) +
            "\nNight: " +
            String.format(
                Locale.getDefault(), "%.2f kWh", monthNight
            ) +
            "\nTotal: " +
            String.format(
                Locale.getDefault(), "%.2f kWh",
                monthDay + monthNight
            )
        );
    }

    private void refresh() {

        dateText.setText("TODAY: " + today());

        JSONArray readings = getReadings();

        if (readings.length() == 0) {
            morningText.setText("No morning reading recorded.");
            eveningText.setText("No evening reading recorded.");
        } else {
            try {
                JSONObject latest =
                    readings.getJSONObject(
                        readings.length() - 1
                    );

                String details =
                    latest.optString("date") + " " +
                    latest.optString("time") + "\n" +
                    latest.optDouble("value") + " kWh";

                if (latest.optString("period").equals("DAY")) {
                    eveningText.setText(
                        "LATEST DAY READING\n" + details
                    );
                    morningText.setText(
                        "See history for previous readings."
                    );
                } else {
                    morningText.setText(
                        "LATEST NIGHT READING\n" + details
                    );
                    eveningText.setText(
                        "See history for previous readings."
                    );
                }

            } catch (Exception e) {
                morningText.setText("Reading unavailable.");
                eveningText.setText("Reading unavailable.");
            }
        }

        float totalRand =
            prefs.getFloat("totalRand", 0);

        float totalUnits =
            prefs.getFloat("totalUnits", 0);

        purchaseText.setText(
            "Total money spent: R " +
            String.format(
                Locale.getDefault(), "%.2f", totalRand
            ) +
            "\nTotal units purchased: " +
            totalUnits + " kWh"
        );

        calculateConsumption();
        displayHistory();
    }

    private void displayHistory() {

        try {
            JSONArray history = new JSONArray(
                prefs.getString("history", "[]")
            );

            if (history.length() == 0) {
                historyText.setText("No transactions recorded.");
                return;
            }

            StringBuilder output = new StringBuilder();

            for (int i = 0; i < history.length(); i++) {

                JSONObject item =
                    history.getJSONObject(i);

                output.append(item.optString("type"))
                    .append("\n")
                    .append(item.optString("date"))
                    .append(" at ")
                    .append(item.optString("time"))
                    .append("\n")
                    .append(item.optString("details"))
                    .append("\n\n");
            }

            historyText.setText(output.toString());

        } catch (Exception e) {
            historyText.setText("History unavailable.");
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel =
                new android.app.NotificationChannel(
                    "meter_reminders",
                    "Meter Reading Reminders",
                    android.app.NotificationManager.IMPORTANCE_HIGH
                );

            channel.setDescription(
                "Daily electricity meter reminders"
            );

            android.app.NotificationManager manager =
                getSystemService(
                    android.app.NotificationManager.class
                );

            manager.createNotificationChannel(channel);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{
                    android.Manifest.permission.POST_NOTIFICATIONS
                },
                100
            );
        }
    }

    private void scheduleReadingReminders() {
        scheduleReminder(6, 0, 600);
        scheduleReminder(18, 0, 1800);
    }

    private void scheduleReminder(
        int hour, int minute, int requestCode
    ) {
        AlarmManager alarmManager =
            (AlarmManager) getSystemService(ALARM_SERVICE);

        Intent intent = new Intent(
            this, MeterReminderReceiver.class
        );

        PendingIntent pendingIntent =
            PendingIntent.getBroadcast(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

        Calendar calendar = 
Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= currentTime()) {

calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.getTimeInMillis(),
            AlarmManager.INTERVAL_DAY,
            pendingIntent
            );
    }

    private void message(String text) {
        Toast.makeText(
            this, text, Toast.LENGTH_LONG
        ).show();
    }
}
