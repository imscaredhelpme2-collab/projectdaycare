package com.example.goofball;

import android.app.Activity;
import android.app.AlertDialog;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.InputFilter;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;

public class MainActivity extends Activity implements SensorEventListener, GameView.Host {
    private GameView game;
    private SensorManager sm;
    private Sensor acc;
    private final float[] grav = new float[3];
    private boolean gInit;
    private long lastShake;
    private AlertDialog dialog;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        game = new GameView(this, this);
        setContentView(game);
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUi();
        gInit = false;
        game.onHostResume();
        if (acc != null) sm.registerListener(this, acc, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sm.unregisterListener(this);
        game.onHostPause();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @SuppressWarnings("deprecation")
    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        float[] v = e.values;
        if (!gInit) {
            grav[0] = v[0]; grav[1] = v[1]; grav[2] = v[2];
            gInit = true;
            return;
        }
        for (int i = 0; i < 3; i++) grav[i] = 0.9f * grav[i] + 0.1f * v[i];
        float lx = v[0] - grav[0], ly = v[1] - grav[1], lz = v[2] - grav[2];
        float mag = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        if (mag > 8f) {
            long now = SystemClock.uptimeMillis();
            if (now - lastShake > 100) {
                lastShake = now;
                game.onShake(-lx, ly, Math.min(1f, mag / 28f));
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) { }

    // ---- GameView.Host ----
    @Override
    public void askName() {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                final EditText et = new EditText(MainActivity.this);
                et.setSingleLine(true);
                et.setHint("Your name");
                et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
                dialog = new AlertDialog.Builder(MainActivity.this)
                        .setTitle("ENTER YOUR NAME")
                        .setMessage("Goofball would like to know. For no reason.")
                        .setView(et)
                        .setCancelable(false)
                        .setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface d, int w) {
                                String s = et.getText().toString().trim();
                                if (s.isEmpty()) s = "Friend";
                                game.nameEntered(s);
                            }
                        }).create();
                dialog.show();
            }
        });
    }

    @Override
    public void dismissName() {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
            }
        });
    }
}
