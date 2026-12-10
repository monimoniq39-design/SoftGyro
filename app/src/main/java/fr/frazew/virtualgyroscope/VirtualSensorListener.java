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

        // v0.4 MEDIANA: CORREGIDO
        // Antes hacia: if (event.sensor.getType() != registeredSensor.getType()) return;
        // Eso estaba mal, vos. Porque este listener escucha
        // acelerometro y brujula, pero registeredSensor es
        // giroscopio virtual. Entonces tiraba todos los eventos
        // de acelerometro y brujula y no llegaba nada.
        // Ahora no filtramos por tipo, dejamos que API24 y
        // SensorChange hagan el trabajo. Este solo reenvia.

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

        // v0.4 MEDIANA: mismo arreglo, no filtrar por tipo
        // El sensor que llega aca es acelerometro o brujula,
        // no el virtual. Lo reenviamos igual.
        realListener.onAccuracyChanged(registeredSensor, accuracy);
    }
}
