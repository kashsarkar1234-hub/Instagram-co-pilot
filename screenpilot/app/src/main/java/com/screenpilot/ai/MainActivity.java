package com.screenpilot.ai;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    private EditText command;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(13,15,22));
        getWindow().setNavigationBarColor(Color.rgb(13,15,22));
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(22),dp(28),dp(22),dp(18)); root.setBackgroundColor(Color.rgb(13,15,22));
        TextView logo = new TextView(this); logo.setText("◉  SCREENPILOT AI"); logo.setTextColor(Color.rgb(117,223,190)); logo.setTextSize(23); logo.setGravity(Gravity.CENTER_VERTICAL); root.addView(logo);
        TextView intro = new TextView(this); intro.setText("Your device assistant · permission-based control"); intro.setTextColor(Color.LTGRAY); intro.setTextSize(14); intro.setPadding(0,dp(8),0,dp(22)); root.addView(intro);
        TextView label = new TextView(this); label.setText("INSTRUCTION"); label.setTextColor(Color.WHITE); label.setTextSize(12); root.addView(label);
        command = new EditText(this); command.setTextColor(Color.WHITE); command.setHintTextColor(Color.GRAY); command.setHint("Try: tap 500 900  |  swipe 500 1200 500 400  |  back"); command.setMinLines(2); command.setGravity(Gravity.TOP); command.setPadding(dp(12),dp(12),dp(12),dp(12)); command.setBackgroundColor(Color.rgb(31,35,47)); root.addView(command, new LinearLayout.LayoutParams(-1,dp(112)));
        Button execute = new Button(this); execute.setText("RUN DEVICE ACTION"); root.addView(execute, new LinearLayout.LayoutParams(-1,dp(54)));
        Button permissions = new Button(this); permissions.setText("ENABLE ACCESSIBILITY"); root.addView(permissions, new LinearLayout.LayoutParams(-1,dp(54)));
        status = new TextView(this); status.setTextColor(Color.rgb(117,223,190)); status.setTextSize(14); status.setPadding(0,dp(18),0,dp(8)); status.setText("Ready. Enable accessibility to execute basic commands."); root.addView(status);
        TextView note = new TextView(this); note.setTextColor(Color.LTGRAY); note.setTextSize(12); note.setPadding(0,dp(14),0,0); note.setText("Privacy: actions run only after you enable Android Accessibility. This prototype supports basic tap/swipe/back/home commands. Natural-language AI vision, continuous screen understanding and app-specific workflows are not connected yet. Review each action before running it."); root.addView(note);
        setContentView(root);
        permissions.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        execute.setOnClickListener(v -> {
            String result = PilotAccessibilityService.executeCommand(command.getText().toString());
            status.setText(result);
        });
    }
}
