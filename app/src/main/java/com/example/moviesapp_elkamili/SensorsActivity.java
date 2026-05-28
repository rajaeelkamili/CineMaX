package com.example.moviesapp_elkamili;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SensorsActivity — Tableau de bord de tous les capteurs Android
 * Capteurs utilisés :
 *  1. Lumière ambiante (TYPE_LIGHT) → suggestion Mode Sombre/Clair
 *  2. Gyroscope (TYPE_GYROSCOPE) → détection rotation
 *  3. Proximité (TYPE_PROXIMITY) → détection poche
 *  4. Magnétomètre (TYPE_MAGNETIC_FIELD) → boussole
 *  5. Accéléromètre (TYPE_ACCELEROMETER) → inclinaison
 *  6. Pression (TYPE_PRESSURE) → altitude
 */
public class SensorsActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;

    // Sensors
    private Sensor lightSensor, gyroSensor, proximitySensor,
            magneticSensor, accelSensor, pressureSensor;

    // UI - Lumière
    private TextView  tvLightValue, tvLightAdvice;
    private ProgressBar pbLight;

    // UI - Gyroscope
    private TextView tvGyroX, tvGyroY, tvGyroZ, tvGyroStatus;

    // UI - Proximité
    private TextView tvProximityValue, tvProximityStatus;

    // UI - Magnétomètre
    private TextView tvMagX, tvMagY, tvMagZ, tvCompass;

    // UI - Accéléromètre
    private TextView tvAccX, tvAccY, tvAccZ, tvOrientation;

    // UI - Pression
    private TextView tvPressure, tvAltitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensors);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        // Init sensors
        lightSensor    = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        gyroSensor     = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        proximitySensor= sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        accelSensor    = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);

        // Bind UI - Lumière
        tvLightValue  = findViewById(R.id.tvLightValue);
        tvLightAdvice = findViewById(R.id.tvLightAdvice);
        pbLight       = findViewById(R.id.pbLight);

        // Bind UI - Gyroscope
        tvGyroX      = findViewById(R.id.tvGyroX);
        tvGyroY      = findViewById(R.id.tvGyroY);
        tvGyroZ      = findViewById(R.id.tvGyroZ);
        tvGyroStatus = findViewById(R.id.tvGyroStatus);

        // Bind UI - Proximité
        tvProximityValue  = findViewById(R.id.tvProximityValue);
        tvProximityStatus = findViewById(R.id.tvProximityStatus);

        // Bind UI - Magnétomètre
        tvMagX    = findViewById(R.id.tvMagX);
        tvMagY    = findViewById(R.id.tvMagY);
        tvMagZ    = findViewById(R.id.tvMagZ);
        tvCompass = findViewById(R.id.tvCompass);

        // Bind UI - Accéléromètre
        tvAccX       = findViewById(R.id.tvAccX);
        tvAccY       = findViewById(R.id.tvAccY);
        tvAccZ       = findViewById(R.id.tvAccZ);
        tvOrientation= findViewById(R.id.tvOrientation);

        // Bind UI - Pression
        tvPressure = findViewById(R.id.tvPressure);
        tvAltitude = findViewById(R.id.tvAltitude);

        // Bouton retour
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Enregistrer tous les capteurs disponibles
        registerSensor(lightSensor);
        registerSensor(gyroSensor);
        registerSensor(proximitySensor);
        registerSensor(magneticSensor);
        registerSensor(accelSensor);
        registerSensor(pressureSensor);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    private void registerSensor(Sensor sensor) {
        if (sensor != null)
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {

            // ── 1. LUMIÈRE ────────────────────────────────────────────
            case Sensor.TYPE_LIGHT: {
                float lux = event.values[0];
                tvLightValue.setText(String.format("💡 %.0f lux", lux));
                // ProgressBar (max 10000 lux = plein soleil)
                pbLight.setProgress(Math.min((int)(lux / 100), 100));
                // Conseil
                String advice;
                if (lux < 10)        advice = "🌑 Très sombre — Mode cinéma idéal 🎬";
                else if (lux < 100)  advice = "🌘 Lumière faible — Mode sombre recommandé";
                else if (lux < 1000) advice = "🌤 Lumière normale — Mode clair OK";
                else                 advice = "☀️ Très lumineux — Augmenter luminosité écran";
                tvLightAdvice.setText(advice);
                break;
            }

            // ── 2. GYROSCOPE ─────────────────────────────────────────
            case Sensor.TYPE_GYROSCOPE: {
                float rx = event.values[0];
                float ry = event.values[1];
                float rz = event.values[2];
                tvGyroX.setText(String.format("X: %.2f rad/s", rx));
                tvGyroY.setText(String.format("Y: %.2f rad/s", ry));
                tvGyroZ.setText(String.format("Z: %.2f rad/s", rz));
                float total = Math.abs(rx) + Math.abs(ry) + Math.abs(rz);
                tvGyroStatus.setText(total > 1.0f ? "🌀 En rotation..." : "⚡ Stable");
                break;
            }

            // ── 3. PROXIMITÉ ──────────────────────────────────────────
            case Sensor.TYPE_PROXIMITY: {
                float dist = event.values[0];
                tvProximityValue.setText(String.format("📏 %.1f cm", dist));
                tvProximityStatus.setText(dist < 3f
                        ? "🙈 Objet proche (poche détectée)"
                        : "✅ Écran libre");
                break;
            }

            // ── 4. MAGNÉTOMÈTRE ──────────────────────────────────────
            case Sensor.TYPE_MAGNETIC_FIELD: {
                float mx = event.values[0];
                float my = event.values[1];
                float mz = event.values[2];
                tvMagX.setText(String.format("X: %.1f µT", mx));
                tvMagY.setText(String.format("Y: %.1f µT", my));
                tvMagZ.setText(String.format("Z: %.1f µT", mz));
                // Calcul direction boussole (azimuth approximatif)
                double azimuth = Math.toDegrees(Math.atan2(my, mx));
                if (azimuth < 0) azimuth += 360;
                String dir;
                if      (azimuth < 45)  dir = "⬆️ Nord";
                else if (azimuth < 135) dir = "➡️ Est";
                else if (azimuth < 225) dir = "⬇️ Sud";
                else if (azimuth < 315) dir = "⬅️ Ouest";
                else                    dir = "⬆️ Nord";
                tvCompass.setText(String.format("🧭 %.0f° — %s", azimuth, dir));
                break;
            }

            // ── 5. ACCÉLÉROMÈTRE ─────────────────────────────────────
            case Sensor.TYPE_ACCELEROMETER: {
                float ax = event.values[0];
                float ay = event.values[1];
                float az = event.values[2];
                tvAccX.setText(String.format("X: %.2f m/s²", ax));
                tvAccY.setText(String.format("Y: %.2f m/s²", ay));
                tvAccZ.setText(String.format("Z: %.2f m/s²", az));
                // Orientation
                String orientation;
                if (Math.abs(ay) > Math.abs(ax)) {
                    orientation = ay > 0 ? "📱 Portrait normal" : "🙃 Portrait inversé";
                } else {
                    orientation = ax > 0 ? "📱 Paysage gauche" : "📱 Paysage droite";
                }
                tvOrientation.setText(orientation);
                break;
            }

            // ── 6. PRESSION (Baromètre) ───────────────────────────────
            case Sensor.TYPE_PRESSURE: {
                float pressure = event.values[0];
                tvPressure.setText(String.format("🌡 %.1f hPa", pressure));
                // Calcul altitude approximative (formule barométrique)
                double altitude = SensorManager.getAltitude(
                        SensorManager.PRESSURE_STANDARD_ATMOSPHERE, pressure);
                tvAltitude.setText(String.format("🏔 %.0f m d'altitude", altitude));
                break;
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { /* ignored */ }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }
}
