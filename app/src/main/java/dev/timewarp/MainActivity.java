package dev.timewarp;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private TextView speedLabel, status;
    private SeekBar speed;
    private EditText packages;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(0xFF101722);

        TextView title = new TextView(this);
        title.setText("TIMEWARP 10X");
        title.setTextSize(26);
        title.setTextColor(0xFF60A5FA);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView disclaimer = new TextView(this);
        disclaimer.setText("EXPERIMENTAL LSPOSED MODULE\nChanges selected clock APIs inside scoped apps only. This is not universal game-speed control. Incompatible apps may malfunction.");
        disclaimer.setTextColor(0xFFFFD28A);
        disclaimer.setPadding(0, 22, 0, 22);
        root.addView(disclaimer);

        speedLabel = new TextView(this);
        speedLabel.setTextColor(0xFFFFFFFF);
        speedLabel.setTextSize(22);
        speedLabel.setGravity(Gravity.CENTER);
        root.addView(speedLabel);

        speed = new SeekBar(this);
        speed.setMax(99);
        float saved = prefs.getFloat("speed", 1.0f);
        speed.setProgress(Math.max(0, Math.min(99, Math.round((saved - 0.1f) * 10f))));
        updateLabel();
        speed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean u) { updateLabel(); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        root.addView(speed);

        TextView hint = new TextView(this);
        hint.setText("Target app package names (comma-separated). Example: com.example.game");
        hint.setTextColor(0xFFCFD8E3);
        hint.setPadding(0, 18, 0, 8);
        root.addView(hint);

        packages = new EditText(this);
        packages.setSingleLine(false);
        packages.setMinLines(2);
        packages.setTextColor(0xFFFFFFFF);
        packages.setHintTextColor(0xFF8796A8);
        packages.setHint("com.example.game");
        packages.setText(prefs.getString("packages", ""));
        root.addView(packages);

        Button save = new Button(this);
        save.setText("SAVE SETTINGS");
        save.setOnClickListener(v -> {
            float multiplier = 0.1f + speed.getProgress() / 10f;
            prefs.edit().putFloat("speed", multiplier)
                    .putString("packages", packages.getText().toString().trim())
                    .apply();
            status.setText("Saved. Force-stop and reopen scoped apps. LSPosed activation and device restart may be required.");
        });
        root.addView(save);

        status = new TextView(this);
        status.setTextColor(0xFF86EFAC);
        status.setPadding(0, 16, 0, 0);
        status.setText("Framework status cannot be verified from this screen. Check LSPosed manager.");
        root.addView(status);

        TextView limitations = new TextView(this);
        limitations.setTextColor(0xFF9FB0C5);
        limitations.setPadding(0, 24, 0, 0);
        limitations.setText("Limitations:\n• Requires root + compatible LSPosed installation and module scope.\n• Hooks selected Java clock APIs only.\n• Native game engines, custom clocks, GPU frame pacing and server time may be unaffected.\n• Accelerated timers can break animations, cooldowns, physics and app logic.\n• No 10x compatibility or crash-free guarantee.");
        root.addView(limitations);
        setContentView(root);
    }

    private void updateLabel() {
        float m = 0.1f + speed.getProgress() / 10f;
        speedLabel.setText(String.format(java.util.Locale.US, "%.1fx clock scale", m));
    }
}
