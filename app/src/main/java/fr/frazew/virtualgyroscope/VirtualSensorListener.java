
package fr.frazew.virtualgyroscope;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;

public class VirtualSensorListener implements SensorEventListener {

    private final SensorEventListener realListener;
    private final Sensor registeredSensor;

    public Sensor sensorRef = null;
    public boolean isDummyGyroListener = false;

    public VirtualSensorListener(
            SensorEventListener realListener,
            Sensor registeredSensor
    ) {
        this.realListener = realListener;
        this.registeredSensor = registeredSensor;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event == null || event.sensor == null) {
            return;
        }

        if (realListener == null || registeredSensor == null) {
            return;
        }

        if (event.sensor.getType() != registeredSensor.getType()) {
            return;
        }

        realListener.onSensorChanged(event);
    }

    public Sensor getSensor() {
        return registeredSensor;
    }

    public SensorEventListener getRealListener() {
        return realListener;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

        if (realListener == null || registeredSensor == null || sensor == null) {
            return;
        }

        if (sensor.getType() == registeredSensor.getType()) {
            realListener.onAccuracyChanged(registeredSensor, accuracy);
        }
    }
}
