package com.screenpilot.ai;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView status;
    private EditText command;
    private LinearLayout root;
    private static final int SPEECH_REQUEST = 41;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); return b;
    }
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(10,12,19));
        getWindow().setNavigationBarColor(Color.rgb(10,12,19));
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(26),dp(20),dp(24)); root.setBackgroundColor(Color.rgb(10,12,19));
        scroll.addView(root);

        TextView logo = text("◉  SCREENPILOT", 25, Color.rgb(112,235,196));
        logo.setTypeface(null, 1); root.addView(logo);
        TextView tag = text("AI DEVICE COPILOT  /  ANDROID", 12, Color.LTGRAY);
        tag.setPadding(0,dp(7),0,dp(20)); root.addView(tag);

        LinearLayout card = new LinearLayout(this); card.setOrientation(1); card.setPadding(dp(14),dp(14),dp(14),dp(14)); card.setBackgroundColor(Color.rgb(25,29,40));
        TextView heading = text("Give your phone an instruction",18,Color.WHITE); heading.setTypeface(null,1); card.addView(heading);
        TextView hint = text("Use natural phrases for supported actions. Review the target screen before running commands.",12,Color.LTGRAY); hint.setPadding(0,dp(7),0,dp(12)); card.addView(hint);
        command = new EditText(this); command.setTextColor(Color.WHITE); command.setHintTextColor(Color.GRAY);
        command.setHint("e.g. scan screen, tap Search, type hello");
        command.setMinLines(2); command.setGravity(Gravity.TOP); command.setPadding(dp(12),dp(12),dp(12),dp(12));
        command.setBackgroundColor(Color.rgb(38,43,56)); card.addView(command,new LinearLayout.LayoutParams(-1,dp(100)));
        Button run = button("▶  Run instruction"); run.setTextColor(Color.BLACK); run.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(112,235,196)));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1,dp(52)); rp.topMargin=dp(10); card.addView(run,rp);
        Button voice = button("🎙  Speak instruction"); card.addView(voice,new LinearLayout.LayoutParams(-1,dp(48)));
        root.addView(card);

        TextView statusTitle = text("ACTIVITY LOG",12,Color.rgb(112,235,196)); statusTitle.setPadding(0,dp(20),0,dp(6)); root.addView(statusTitle);
        status = text("Ready. Enable the accessibility service to let ScreenPilot perform actions.",14,Color.WHITE);
        status.setPadding(dp(12),dp(12),dp(12),dp(12)); status.setBackgroundColor(Color.rgb(25,29,40)); root.addView(status,new LinearLayout.LayoutParams(-1,-2));

        TextView quickTitle = text("QUICK ACTIONS",12,Color.rgb(112,235,196)); quickTitle.setPadding(0,dp(20),0,dp(8)); root.addView(quickTitle);
        String[][] examples = {{"Scan visible screen","scan screen"},{"Scroll down","scroll down"},{"Go back","back"},{"Go home","home"}};
        for (String[] ex : examples) {
            Button b = button(ex[0]); root.addView(b,new LinearLayout.LayoutParams(-1,dp(46)));
            b.setOnClickListener(v -> { command.setText(ex[1]); runCommand(); });
        }
        Button enable = button("⚙  Enable Accessibility permission"); root.addView(enable,new LinearLayout.LayoutParams(-1,dp(50)));
        TextView capabilities = text(
            "SUPPORTED NOW\n• Read accessible text from the active screen\n• Tap a visible label, e.g. “tap Search”\n• Enter text in a focused text field\n• Scroll, swipe, Back and Home\n• Launch an installed app by name\n• Voice dictation where Android speech recognition is available\n\nSAFETY & LIMITS\nAndroid will ask you to enable Accessibility manually. Actions are initiated by you. This build uses Android's accessible UI tree and simple command matching; it is not yet a connected cloud vision/LLM agent and cannot reliably interpret every app or image-only screen.",
            12, Color.LTGRAY);
        capabilities.setPadding(0,dp(18),0,0); root.addView(capabilities);
        setContentView(scroll);

        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        run.setOnClickListener(v -> runCommand());
        voice.setOnClickListener(v -> startVoice());
    }

    private void runCommand() {
        String result = PilotAccessibilityService.executeCommand(command.getText().toString());
        status.setText(result);
    }

    private void startVoice() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a phone instruction");
            startActivityForResult(intent, SPEECH_REQUEST);
        } catch (Exception e) {
            status.setText("Voice recognition isn't available on this device. You can type the instruction instead.");
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                command.setText(results.get(0));
                status.setText("Voice instruction ready. Review it, then tap Run instruction.");
            }
        }
    }
}
