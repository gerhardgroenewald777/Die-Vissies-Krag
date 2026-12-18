
package com.dievissies.krag;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private final int background = Color.rgb(18, 20, 20);
    private final int green = Color.rgb(57, 255, 20);
    private final int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(28, 40, 28, 28);
        main.setBackgroundColor(background);

        TextView title = new TextView(this);
        title.setText("DIE VISSIES KRAG");
        title.setTextColor(green);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 12);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Electricity Tracker");
        subtitle.setTextColor(white);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 35);

        TextView status = new TextView(this);
        status.setText("WELCOME HOME");
        status.setTextColor(green);
        status.setTextSize(20);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 20);

        TextView info = new TextView(this);
        info.setText(
            "Electricity Management\n\n" +
            "Morning Reading: -- kWh\n\n" +
            "Evening Reading: -- kWh\n\n" +
            "Electricity Balance: R 0.00\n\n" +
            "Monthly Spending: R 0.00\n\n" +
            "Consumption: -- kWh"
        );
        info.setTextColor(white);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);
        info.setPadding(15, 25, 15, 25);

        main.addView(title);
        main.addView(subtitle);
        main.addView(status);
        main.addView(info);

        setContentView(main);
    }
}
