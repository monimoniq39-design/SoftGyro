
package fr.frazew.virtualgyroscope.hooks.sensorchange;

import android.hardware.Sensor;
import android.util.SparseArray;

import java.util.Map;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import fr.frazew.virtualgyroscope.VirtualSensorListener;
import fr.frazew.virtualgyroscope.XposedMod;
import fr.frazew.virtualgyroscope.hooks.SensorChange;

@SuppressWarnings("unchecked")
public class API24 extends XC_MethodHook {

    private final SensorChange mSensorChange;

    public API24() {
        super(XC_MethodHook.PRIORITY_HIGHEST);
        mSensorChange = new SensorChange();
    }

    @Override
    protected void beforeHookedMethod(MethodHookParam param)
            throws Throwable {

        Object listenerObject;

        try {
            listenerObject = XposedHelpers.getObjectField(
                    param.thisObject,
                    "mListener"
            );
        } catch (Throwable ignored) {
            return;
        }

        if (!(listenerObject instanceof VirtualSensorListener)) {
            return;
        }

        VirtualSensorListener listener =
                (VirtualSensorListener) listenerObject;

        Sensor targetSensor = listener.getSensor();

        if (targetSensor == null) {
            return;
        }

        if (param.args == null || param.args.length < 4) {
            return;
        }

        if (!(param.args[0] instanceof Integer)
                || !(param.args[1] instanceof float[])
                || !(param.args[2] instanceof Integer)
                || !(param.args[3] instanceof Long)) {
            return;
        }

        int handle = (Integer) param.args[0];

        float[] originalValues = (float[]) param.args[1];

        if (originalValues == null || originalValues.length < 3) {
            return;
        }

        Object manager;
        Object sensorMap;

        try {

            manager = XposedHelpers.getObjectField(
                    param.thisObject,
                    "mManager"
            );

            if (manager == null) {
                return;
            }

            sensorMap = XposedHelpers.getObjectField(
                    manager,
                    "mHandleToSensor"
            );

        } catch (Throwable ignored) {
            return;
        }

        Sensor physicalSensor = null;

        if (sensorMap instanceof SparseArray) {

            physicalSensor =
                    ((SparseArray<Sensor>) sensorMap).get(handle);

        } else if (sensorMap instanceof Map) {

            physicalSensor =
                    ((Map<Integer, Sensor>) sensorMap).get(handle);
        }

        if (physicalSensor == null) {
            return;
        }

        int physicalType = physicalSensor.getType();
        int virtualType = targetSensor.getType();

        /*
         * GAME ROTATION VECTOR:
         * Solo necesita eventos del acelerómetro.
         * Los eventos magnéticos no deben convertirse
         * en eventos de Game Rotation Vector.
         */
        if (virtualType == Sensor.TYPE_GAME_ROTATION_VECTOR
                && physicalType != Sensor.TYPE_ACCELEROMETER) {
            return;
        }

        float[] inputValues = originalValues.clone();

        float[] values = mSensorChange.handleListener(
                physicalSensor,
                listener,
                inputValues,
                (Integer) param.args[2],
                (Long) param.args[3],
                XposedMod.ACCELEROMETER_RESOLUTION,
                XposedMod.MAGNETIC_RESOLUTION
        );

        if (values == null || values.length < 3) {
            return;
        }

        int virtualHandle = XposedMod.sensorTypetoHandle.get(
                virtualType,
                0
        );

        if (virtualHandle == 0) {
            return;
        }

        /*
         * Copiar los valores calculados al evento.
         */
        System.arraycopy(
                values,
                0,
                originalValues,
                0,
                Math.min(values.length, originalValues.length)
        );

        /*
         * Sustituir el handle físico por el virtual.
         */
        param.args[0] = virtualHandle;
    }
}
