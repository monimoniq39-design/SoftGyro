package fr.frazew.virtualgyroscope.hooks;

import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Build;
import android.util.SparseArray;

import de.robv.android.xposed.XposedBridge;

import fr.frazew.virtualgyroscope.Util;
import fr.frazew.virtualgyroscope.VirtualSensorListener;

public class SensorChange {

    private static final float[] GRAVITY = {
            0F, 0F, 9.81F
    };

    private static final float NS2S = 1.0F / 1_000_000_000F;
    private static final float LOWPASS_ALPHA = 0.35F;
    private static final float YAW_LOWPASS_ALPHA = 0.6F;
    private static final float MAX_GYRO_RATE = 12.0F;
    private static final float DEADZONE = 0.01F;

    private static final int DUMMY_GYROSCOPE = 42;

    private final float[] magneticValues = new float[3];
    private final float[] accelerometerValues = new float[3];

    private final float[] previousRotationMatrix = new float[9];

    // Arrays reutilizables para no crear basura - Arreglo Problema E
    private final float[] reuseRotationMatrix = new float[9];
    private final float[] reuseGravityRot = new float[3];
    private final float[] reuseAngleChange = new float[3];
    private final float[] reuseAngularRates = new float[3];
    private final float[] reuseQuaternion = new float[4];

    private float lastYawRate = 0F;
    private float predictedYaw = 0F;
    private long lastYawTime = 0L;

    private boolean hasAccelerometer;
    private boolean hasMagnetometer;
    private boolean hasPreviousRotation;

    private long previousTimestamp;

    private final SparseArray<float[]> filterValues =
            new SparseArray<>();

    public synchronized float[] handleListener(
            Sensor sensor,
            VirtualSensorListener listener,
            float[] values,
            int accuracy,
            long timestamp,
            float accResolution,
            float magResolution
    ) {

        if (sensor == null || listener == null ||
                values == null || values.length < 3) {
            return null;
        }

        if (!isValid(values)) {
            return null;
        }

        if (sensor.getType() == Sensor.TYPE_ACCELEROMETER) {

            if (!hasAccelerometer ||
                    Util.checkSensorResolution(
                            accelerometerValues,
                            values,
                            accResolution
                    )) {

                System.arraycopy(
                        values, 0,
                        accelerometerValues, 0, 3
                );

                hasAccelerometer = true;
            }

            if (listener.isDummyGyroListener ||
                    listener.getSensor() != null) {

                return getSensorValues(listener, timestamp);
            }

        } else if (sensor.getType() ==
                Sensor.TYPE_MAGNETIC_FIELD) {

            if (!hasMagnetometer ||
                    Util.checkSensorResolution(
                            magneticValues,
                            values,
                            magResolution
                    )) {

                System.arraycopy(
                        values, 0,
                        magneticValues, 0, 3
                );

                hasMagnetometer = true;
            }
        }

        return null;
    }

    private float[] getSensorValues(
            VirtualSensorListener listener,
            long timestamp
    ) {

        Sensor targetSensor = listener.getSensor();

        if (!listener.isDummyGyroListener &&
                targetSensor == null) {
            return null;
        }

        int sensorType = listener.isDummyGyroListener
                ? DUMMY_GYROSCOPE
                : targetSensor.getType();

        float[] values = new float[3];

        listener.sensorRef = null;

        if (!hasAccelerometer || !hasMagnetometer) {
            return null;
        }

        if (sensorType == Sensor.TYPE_GYROSCOPE ||
                sensorType == DUMMY_GYROSCOPE) {

            if (previousTimestamp == 0L) {
                previousTimestamp = timestamp;
                return sensorLowPass(values, sensorType);
            }

            long delta = timestamp - previousTimestamp;
            previousTimestamp = timestamp;

            if (delta <= 0L || delta > 1_000_000_000L) {
                hasPreviousRotation = false;
                return sensorLowPass(values, sensorType);
            }

            float timeDifference = delta * NS2S;

            values = getGyroscopeValues(timeDifference);

        } else if (
                sensorType == Sensor.TYPE_ROTATION_VECTOR ||
                (Build.VERSION.SDK_INT >= 19 &&
                        sensorType == Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
        ) {

            float[] rotationMatrix = new float[9];

            if (!SensorManager.getRotationMatrix(
                    rotationMatrix,
                    null,
                    accelerometerValues,
                    magneticValues
            )) {
                return null;
            }

            float[] quaternion =
                    Util.rotationMatrixToQuaternion(rotationMatrix);

            values[0] = quaternion[1];
            values[1] = quaternion[2];
            values[2] = quaternion[3];

        } else if (Build.VERSION.SDK_INT >= 18 &&
                sensorType == Sensor.TYPE_GAME_ROTATION_VECTOR) {

            // Arreglo Problema C: Game Rotation Vector SIN magnetometro
            // Solo acelerometro, yaw en 0, solo inclinacion
            float[] quaternion = getGameRotationQuaternion();

            values[0] = quaternion[1];
            values[1] = quaternion[2];
            values[2] = quaternion[3];

        } else if (sensorType == Sensor.TYPE_GRAVITY) {

            float[] rotationMatrix = new float[9];

            if (!SensorManager.getRotationMatrix(
                    rotationMatrix,
                    null,
                    accelerometerValues,
                    magneticValues
            )) {
                return null;
            }

            values[0] = GRAVITY[0] * rotationMatrix[0]
                    + GRAVITY[1] * rotationMatrix[3]
                    + GRAVITY[2] * rotationMatrix[6];

            values[1] = GRAVITY[0] * rotationMatrix[1]
                    + GRAVITY[1] * rotationMatrix[4]
                    + GRAVITY[2] * rotationMatrix[7];

            values[2] = GRAVITY[0] * rotationMatrix[2]
                    + GRAVITY[1] * rotationMatrix[5]
                    + GRAVITY[2] * rotationMatrix[8];

        } else if (sensorType == Sensor.TYPE_LINEAR_ACCELERATION) {

            float[] rotationMatrix = new float[9];

            if (!SensorManager.getRotationMatrix(
                    rotationMatrix,
                    null,
                    accelerometerValues,
                    magneticValues
            )) {
                return null;
            }

            float gravityX =
                    GRAVITY[0] * rotationMatrix[0]
                    + GRAVITY[1] * rotationMatrix[3]
                    + GRAVITY[2] * rotationMatrix[6];

            float gravityY =
                    GRAVITY[0] * rotationMatrix[1]
                    + GRAVITY[1] * rotationMatrix[4]
                    + GRAVITY[2] * rotationMatrix[7];

            float gravityZ =
                    GRAVITY[0] * rotationMatrix[2]
                    + GRAVITY[1] * rotationMatrix[5]
                    + GRAVITY[2] * rotationMatrix[8];

            values[0] = accelerometerValues[0] - gravityX;
            values[1] = accelerometerValues[1] - gravityY;
            values[2] = accelerometerValues[2] - gravityZ;

        } else {
            return null;
        }

        if (!isValid(values)) {
            XposedBridge.log(
                    "VirtualSensor: Invalid sensor values detected"
            );

            return null;
        }

        return sensorLowPass(values, sensorType);
    }

    private float[] getGameRotationQuaternion() {
        // Solo con acelerometro: calculamos inclinacion, yaw = 0
        float ax = accelerometerValues[0];
        float ay = accelerometerValues[1];
        float az = accelerometerValues[2];

        float norm = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        if (norm == 0F) {
            reuseQuaternion[0] = 1F;
            reuseQuaternion[1] = 0F;
            reuseQuaternion[2] = 0F;
            reuseQuaternion[3] = 0F;
            return reuseQuaternion;
        }

        ax /= norm;
        ay /= norm;
        az /= norm;

        // Pitch y Roll desde acelerometro, sin magnetometro
        float pitch = (float) Math.atan2(-ax, Math.sqrt(ay * ay + az * az));
        float roll = (float) Math.atan2(ay, az);

        float cy = 1F;
        float sy = 0F;
        float cp = (float) Math.cos(pitch * 0.5F);
        float sp = (float) Math.sin(pitch * 0.5F);
        float cr = (float) Math.cos(roll * 0.5F);
        float sr = (float) Math.sin(roll * 0.5F);

        reuseQuaternion[0] = cr * cp * cy + sr * sp * sy;
        reuseQuaternion[1] = sr * cp * cy - cr * sp * sy;
        reuseQuaternion[2] = cr * sp * cy + sr * cp * sy;
        reuseQuaternion[3] = cr * cp * sy - sr * sp * cy;

        return reuseQuaternion;
    }

    private float[] sensorLowPass(
            float[] values,
            int sensorType
    ) {

        float[] previous = filterValues.get(sensorType);
        float[] filtered = new float[3];

        if (previous == null) {

            System.arraycopy(values, 0, filtered, 0, 3);

        } else {

            for (int i = 0; i < 3; i++) {
                // Arreglo Problema B: Yaw solo para giroscopio
                float alpha;
                if ((sensorType == Sensor.TYPE_GYROSCOPE || sensorType == DUMMY_GYROSCOPE) && i == 2) {
                    alpha = YAW_LOWPASS_ALPHA;
                } else {
                    alpha = LOWPASS_ALPHA;
                }
                filtered[i] = lowPass(
                        alpha,
                        values[i],
                        previous[i]
                );
            }
        }

        filterValues.put(sensorType, filtered.clone());

        return filtered;
    }

    private static float lowPass(
            float alpha,
            float value,
            float previous
    ) {
        return previous + alpha * (value - previous);
    }

    private float[] getGyroscopeValues(
            float timeDifference
    ) {

        reuseAngularRates[0] = 0F;
        reuseAngularRates[1] = 0F;
        reuseAngularRates[2] = 0F;

        if (timeDifference <= 0F ||
                !hasAccelerometer ||
                !hasMagnetometer) {
            return new float[]{reuseAngularRates[0], reuseAngularRates[1], reuseAngularRates[2]};
        }

        float accMag = (float) Math.sqrt(
                accelerometerValues[0] * accelerometerValues[0] +
                accelerometerValues[1] * accelerometerValues[1] +
                accelerometerValues[2] * accelerometerValues[2]
        );

        if (Math.abs(accMag - 9.81F) > 3.0F) {
            return new float[3];
        }

        if (!SensorManager.getRotationMatrix(
                reuseRotationMatrix,
                null,
                accelerometerValues,
                magneticValues
        )) {
            return new float[]{reuseAngularRates[0], reuseAngularRates[1], reuseAngularRates[2]};
        }

        reuseGravityRot[0] =
                GRAVITY[0] * reuseRotationMatrix[0]
                + GRAVITY[1] * reuseRotationMatrix[3]
                + GRAVITY[2] * reuseRotationMatrix[6];

        reuseGravityRot[1] =
                GRAVITY[0] * reuseRotationMatrix[1]
                + GRAVITY[1] * reuseRotationMatrix[4]
                + GRAVITY[2] * reuseRotationMatrix[7];

        reuseGravityRot[2] =
                GRAVITY[0] * reuseRotationMatrix[2]
                + GRAVITY[1] * reuseRotationMatrix[5]
                + GRAVITY[2] * reuseRotationMatrix[8];

        if (!SensorManager.getRotationMatrix(
                reuseRotationMatrix,
                null,
                reuseGravityRot,
                magneticValues
        )) {
            return new float[]{reuseAngularRates[0], reuseAngularRates[1], reuseAngularRates[2]};
        }

        if (!hasPreviousRotation) {

            System.arraycopy(
                    reuseRotationMatrix, 0,
                    previousRotationMatrix, 0, 9
            );

            hasPreviousRotation = true;

            return new float[]{reuseAngularRates[0], reuseAngularRates[1], reuseAngularRates[2]};
        }

        SensorManager.getAngleChange(
                reuseAngleChange,
                reuseRotationMatrix,
                previousRotationMatrix
        );

        reuseAngularRates[0] =
                -reuseAngleChange[1] / timeDifference;

        reuseAngularRates[1] =
                reuseAngleChange[2] / timeDifference;

        reuseAngularRates[2] =
                reuseAngleChange[0] / timeDifference;

        // Arreglo Problema A: Prediccion con caducidad de 100ms
        long now = System.currentTimeMillis();
        if (Math.abs(reuseAngularRates[2]) < 0.05F && Math.abs(lastYawRate) > 0.05F) {
            if (now - lastYawTime < 100L) {
                predictedYaw = lastYawRate * 0.9F;
                reuseAngularRates[2] = predictedYaw;
            } else {
                reuseAngularRates[2] = 0F;
                lastYawRate = 0F;
                predictedYaw = 0F;
            }
        } else {
            lastYawRate = reuseAngularRates[2];
            predictedYaw = reuseAngularRates[2];
            lastYawTime = now;
        }

        float[] result = new float[3];

        for (int i = 0; i < 3; i++) {
            float v = reuseAngularRates[i];
            if (Math.abs(v) < DEADZONE) v = 0F;
            if (v > MAX_GYRO_RATE) v = MAX_GYRO_RATE;
            if (v < -MAX_GYRO_RATE) v = -MAX_GYRO_RATE;
            result[i] = v;
        }

        System.arraycopy(
                reuseRotationMatrix, 0,
                previousRotationMatrix, 0, 9
        );

        return isValid(result)
                ? result
                : new float[3];
    }

    private static boolean isValid(float[] values) {

        if (values == null || values.length < 3) {
            return false;
        }

        for (int i = 0; i < 3; i++) {

            if (Float.isNaN(values[i]) ||
                    Float.isInfinite(values[i])) {
                return false;
            }
        }

        return true;
    }
                }
