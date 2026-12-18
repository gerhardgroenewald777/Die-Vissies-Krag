
package com.dievissies.krag;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int background = Color.rgb(18, 20, 20);
    private final int green = Color.rgb(57, 255, 20);
    private final int white = Color.WHITE;
    private final int grey = Color.rgb(170, 175, 170);

    private SharedPreferences prefs;
    private TextView morningText, eveningText, purchaseText, usageText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("DieVissiesData", MODE_PRIVATE);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(24, 30, 24, 30);
        main.setBackgroundColor(background);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(main);

        TextView title = new TextView(this);
        title.setText("DIE VISSIES KRAG");
        title.setTextColor(green);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 15, 0, 5);
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR ELECTRICITY DASHBOARD");
        subtitle.setTextColor(grey);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 25);
        main.addView(subtitle);

        morningText = addInfo(main, "Morning Reading");
        eveningText = addInfo(main, "Evening Reading");
        usageText = addInfo(main, "Recorded Consumption");
        purchaseText = addInfo(main, "Total Electricity Purchases");

        addButton(main, "ADD METER READING", () -> showReadingDialog());
        addButton(main, "RECORD ELECTRICITY PURCHASE", () -> showPurchaseDialog());

        TextView footer = new TextView(this);
        footer.setText("YOUR POWER. YOUR CONTROL.");
        footer.setTextColor(green);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 30, 0, 10);
        main.addView(footer);

        refreshDashboard();
        setContentView(scroll);
    }

    private TextView addInfo(LinearLayout layout, String heading) {
        TextView view = new TextView(this);
        view.setTextColor(white);
        view.setTextSize(17);
        view.setPadding(18, 18, 18, 18);
        view.setBackgroundColor(Color.rgb(35, 39, 39));
        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 7, 0, 7);
        layout.addView(view, params);
        return view;
    }

    private void addButton(LinearLayout layout, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.BLACK);
        button.setTextSize(14);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(green)
        );
        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 12, 0, 5);
        layout.addView(button, params);
        button.setOnClickListener(v -> action.run());
    }

    private void showReadingDialog() {
        String suggestion = new SimpleDateFormat("HH", Locale.getDefault())
            .format(new Date());

        boolean morning = Integer.parseInt(suggestion) < 12;

        String[] choices = {"Morning Reading", "Evening Reading"};

        new AlertDialog.Builder(this)
            .setTitle("Choose Reading")
            .setSingleChoiceItems(choices, morning ? 0 : 1,
                (dialog, which) -> {
                    dialog.dismiss();
                    enterReading(which == 0);
                })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void enterReading(boolean morning) {
        EditText input = new EditText(this);
        input.setInputType(8194);
        input.setHint("Enter meter reading in kWh");

        new AlertDialog.Builder(this)
            .setTitle(morning ? "Morning Reading" : "Evening Reading")
            .setView(input)
            .setPositiveButton("Save", (dialog, which) -> {
                try {
                    double value = Double.parseDouble(
                        input.getText().toString()
                    );

                    if (value < 0) throw new NumberFormatException();

                    prefs.edit()
                        .putFloat(morning ? "morning" : "evening",
                            (float) value)
                        .putBoolean(morning ? "hasMorning" : "hasEvening", true)
                        .apply();

                    refreshDashboard();
                    Toast.makeText(this, "Reading saved!",
                        Toast.LENGTH_SHORT).show();

                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Enter a valid meter reading",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showPurchaseDialog() {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(20, 10, 20, 0);

        EditText amount = new EditText(this);
        amount.setHint("Amount paid (R)");
        amount.setInputType(8194);

        EditText units = new EditText(this);
        units.setHint("Units purchased (kWh)");
        units.setInputType(8194);

        fields.addView(amount);
        fields.addView(units);

        new AlertDialog.Builder(this)
            .setTitle("Electricity Purchase")
            .setView(fields)
            .setPositiveButton("Save", (dialog, which) -> {
                try {
                    double rand = Double.parseDouble(
                        amount.getText().toString()
                    );
                    double kwh = Double.parseDouble(
                        units.getText().toString()
                    );

                    if (rand <= 0 || kwh <= 0)
                        throw new NumberFormatException();

                    float oldRand = prefs.getFloat("totalRand", 0);
                    float oldUnits = prefs.getFloat("totalUnits", 0);

                    prefs.edit()
                        .putFloat("totalRand", oldRand + (float) rand)
                        .putFloat("totalUnits", oldUnits + (float) kwh)
                        .apply();

                    refreshDashboard();

                    Toast.makeText(this, "Purchase saved!",
                        Toast.LENGTH_SHORT).show();

                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Enter valid amounts and units",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void refreshDashboard() {
        boolean hasMorning = prefs.getBoolean("hasMorning", false);
        boolean hasEvening = prefs.getBoolean("hasEvening", false);

        float morning = prefs.getFloat("morning", 0);
        float evening = prefs.getFloat("evening", 0);

        morningText.setText("MORNING READING\n" +
            (hasMorning ? morning + " kWh" : "Not recorded"));

        eveningText.setText("EVENING READING\n" +
            (hasEvening ? evening + " kWh" : "Not recorded"));

        if (hasMorning && hasEvening && evening >= morning) {
            usageText.setText("RECORDED CONSUMPTION\n" +
                (evening - morning) + " kWh");
        } else {
            usageText.setText("RECORDED CONSUMPTION\nNot yet available");
        }

        float totalRand = prefs.getFloat("totalRand", 0);
        float totalUnits = prefs.getFloat("totalUnits", 0);

        purchaseText.setText("TOTAL ELECTRICITY PURCHASES\nR " +
            String.format(Locale.getDefault(), "%.2f", totalRand) +
            "\nUnits purchased: " + totalUnits + " kWh");
    }
}
