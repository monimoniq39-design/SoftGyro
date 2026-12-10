package fr.frazew.virtualgyroscope.gui;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import fr.frazew.virtualgyroscope.BuildConfig;
import fr.frazew.virtualgyroscope.R;
import fr.frazew.virtualgyroscope.UpdateChecker;
import fr.frazew.virtualgyroscope.VirtualSensorListener;
import fr.frazew.virtualgyroscope.hooks.SensorChange;

public class MainActivity extends AppCompatActivity {

    private SensorManager sensorManager;

    private SensorEventListener accelerometerListener;
    private SensorEventListener magneticListener;
    private SensorEventListener gyroListener;
    private VirtualSensorListener virtualListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            Bitmap bm = BitmapFactory.decodeResource(
                getResources(),
                R.mipmap.ic_launcher
            );

            ActivityManager.TaskDescription taskDesc =
                new ActivityManager.TaskDescription(
                    getString(R.string.app_name),
                    bm,
                    getResources().getColor(R.color.cyan_900)
                );

            setTaskDescription(taskDesc);
        }

        Toolbar myToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolbar);

        // Botón visible para buscar actualizaciones en GitHub
        Button btnUpdates = findViewById(R.id.btnCheckUpdates);
        if (btnUpdates != null) {
            btnUpdates.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UpdateChecker.checkForUpdates(MainActivity.this);
                }
            });
        }

        sensorManager = (SensorManager) getSystemService(
            Context.SENSOR_SERVICE
        );

        TextView version = findViewById(R.id.versionValue);
        version.setText(BuildConfig.VERSION_NAME);

        TextView accelerometer = findViewById(R.id.accelerometerValue);
        accelerometer.setText(
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
                ? "true" : "false"
        );

        final TextView accelerometerValues =
            findViewById(R.id.accelerometerValuesTextValues);

        if (sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null) {

            accelerometerListener = new SensorEventListener() {

                @Override
                public void onSensorChanged(SensorEvent event) {
                    String text = "";

                    for (int i = 0; i < event.values.length; i++) {
                        text += Math.round(event.values[i] * 100) / (float) 100;

                        if (i < event.values.length - 1) {
                            text += "; ";
                        }
                    }

                    accelerometerValues.setText(text);
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {
                }
            };

            sensorManager.registerListener(
                accelerometerListener,
                sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_UI
            );
        }

        TextView magnetic = findViewById(R.id.magneticSensorValue);

        magnetic.setText(
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null
                ? "true" : "false"
        );

        final TextView magneticValues =
            findViewById(R.id.magneticValuesTextValues);

        if (sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null) {

            magneticListener = new SensorEventListener() {

                @Override
                public void onSensorChanged(SensorEvent event) {
                    String text = "";

                    for (int i = 0; i < event.values.length; i++) {
                        text += Math.round(event.values[i] * 100) / (float) 100;

                        if (i < event.values.length - 1) {
                            text += "; ";
                        }
                    }

                    magneticValues.setText(text);
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {
                }
            };

            sensorManager.registerListener(
                magneticListener,
                sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
                SensorManager.SENSOR_DELAY_UI
            );
        }

        TextView gyroscope = findViewById(R.id.gyroscopeValue);

        gyroscope.setText(
            sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
                ? "true" : "false"
        );

        final TextView gyroscopeValues =
            findViewById(R.id.gyroscopeValuesTextValues);

        if (sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null) {

            gyroListener = new SensorEventListener() {

                @Override
                public void onSensorChanged(SensorEvent event) {
                    String text = "";

                    for (int i = 0; i < event.values.length; i++) {
                        text += Math.round(event.values[i] * 100) / (float) 100;

                        if (i < event.values.length - 1) {
                            text += "; ";
                        }
                    }

                    gyroscopeValues.setText(text);
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {
                }
            };

            sensorManager.registerListener(
                gyroListener,
                sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE),
                SensorManager.SENSOR_DELAY_UI
            );
        }

        final TextView theoryGyro =
            findViewById(R.id.gyroscopeTheoryValues);

        if (sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
                && sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null) {

            final float accelerometerResolution =
                sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                    .getResolution();

            final float magneticResolution =
                sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
                    .getResolution();

            this.virtualListener = new VirtualSensorListener(null, null) {

                private SensorChange mSensorChange = new SensorChange();

                @Override
                public void onSensorChanged(SensorEvent event) {

                    if (event.sensor != null) {

                        float[] values = this.mSensorChange.handleListener(
                            event.sensor,
                            this,
                            event.values,
                            event.accuracy,
                            event.timestamp,
                            accelerometerResolution,
                            magneticResolution
                        );

                        if (values != null) {

                            String text = "";

                            for (int i = 0; i < values.length; i++) {
                                text += Math.round(values[i] * 100) / (float) 100;

                                if (i < values.length - 1) {
                                    text += "; ";
                                }
                            }

                            theoryGyro.setText(text);
                        }
                    }
                }
            };

            this.virtualListener.isDummyGyroListener = true;

            sensorManager.registerListener(
                virtualListener,
                sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_UI
            );

            sensorManager.registerListener(
                virtualListener,
                sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
                SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    @Override
    protected void onDestroy() {
        // v0.4 MEDIANA: CORREGIDO - si un listener es null (porque
        // el celu no tiene ese sensor), no intentar desregistrarlo
        // porque puede crashear al salir de la app.
        if (sensorManager != null) {
            if (accelerometerListener != null) {
                sensorManager.unregisterListener(accelerometerListener);
            }
            if (magneticListener != null) {
                sensorManager.unregisterListener(magneticListener);
            }
            if (gyroListener != null) {
                sensorManager.unregisterListener(gyroListener);
            }
            if (virtualListener != null) {
                sensorManager.unregisterListener(virtualListener);
            }
        }

        super.onDestroy();
    }
                }
