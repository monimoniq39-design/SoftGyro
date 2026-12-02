
package fr.frazew.virtualgyroscope.hooks;

import android.hardware.Sensor;
import android.os.Build;
import android.util.SparseArray;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import fr.frazew.virtualgyroscope.BuildConfig;
import fr.frazew.virtualgyroscope.SensorModel;
import fr.frazew.virtualgyroscope.XposedMod;

public class SystemSensorManagerHook {

    public static Class<?> SYSTEM_SENSOR_MANAGER;

    public SystemSensorManagerHook(
            XC_LoadPackage.LoadPackageParam lpparam
    ) {
        SYSTEM_SENSOR_MANAGER = XposedHelpers.findClass(
                "android.hardware.SystemSensorManager",
                lpparam.classLoader
        );
    }

    @SuppressWarnings("unchecked")
    public void fillSensorLists(
            ArrayList<Sensor> fullSensorList,
            Object handleToSensor
    ) throws Exception {

        if (fullSensorList == null) {
            throw new IllegalArgumentException(
                    "mFullSensorsList es null"
            );
        }

        if (handleToSensor == null) {
            throw new IllegalArgumentException(
                    "mHandleToSensor es null"
            );
        }

        if (!(handleToSensor instanceof SparseArray)
                && !(handleToSensor instanceof Map)) {

            throw new IllegalStateException(
                    "Tipo de mHandleToSensor no compatible: "
                            + handleToSensor.getClass().getName()
            );
        }

        int minDelayAccelerometer = 0;

        List<SensorModel> sensorsNotToAdd = new ArrayList<>();

        Set<Integer> occupiedHandles = new HashSet<>();

        // Examinar los sensores físicos.
        Iterator<Sensor> iterator = fullSensorList.iterator();

        while (iterator.hasNext()) {

            Sensor sensor = iterator.next();

            if (sensor == null) {
                continue;
            }

            occupiedHandles.add(XposedHelpers.getIntField(sensor, "mHandle"));

            int type = sensor.getType();

            if (XposedMod.sensorsToEmulate.indexOfKey(type) >= 0) {

                SensorModel model =
                        XposedMod.sensorsToEmulate.get(type);

                if (model != null) {

                    sensorsNotToAdd.add(model);

                    model.isAlreadyNative =
                            !"Xposed".equals(sensor.getVendor());
                }
            }

            if (type == Sensor.TYPE_ACCELEROMETER) {

                minDelayAccelerometer = sensor.getMinDelay();

                XposedMod.ACCELEROMETER_RESOLUTION =
                        sensor.getResolution();
            }

            if (type == Sensor.TYPE_MAGNETIC_FIELD) {

                XposedMod.MAGNETIC_RESOLUTION =
                        sensor.getResolution();
            }
        }

        // Comprobar los handles antes de crear sensores.
        for (int i = 0;
             i < XposedMod.sensorsToEmulate.size();
             i++) {

            SensorModel model =
                    XposedMod.sensorsToEmulate.valueAt(i);

            if (model == null || sensorsNotToAdd.contains(model)) {
                continue;
            }

            if (occupiedHandles.contains(model.handle)) {

                throw new IllegalStateException(
                        "SoftGyro: handle virtual ocupado: "
                                + model.handle
                );
            }
        }

        // Obtener el constructor de Sensor.
        Constructor<?> constructor =
                XposedHelpers.findConstructorBestMatch(
                        Sensor.class
                );

        constructor.setAccessible(true);

        // Comprobar los campos necesarios.
        String[] requiredFields = {
                "mName",
                "mType",
                "mVendor",
                "mVersion",
                "mHandle",
                "mResolution",
                "mMinDelay",
                "mMaxRange"
        };

        for (String field : requiredFields) {

            XposedHelpers.findField(
                    Sensor.class,
                    field
            ).setAccessible(true);
        }

        // Crear los sensores virtuales.
        for (int i = 0;
             i < XposedMod.sensorsToEmulate.size();
             i++) {

            int type = XposedMod.sensorsToEmulate.keyAt(i);

            SensorModel model =
                    XposedMod.sensorsToEmulate.valueAt(i);

            if (model == null || sensorsNotToAdd.contains(model)) {
                continue;
            }

            Sensor virtualSensor =
                    (Sensor) constructor.newInstance();

            XposedHelpers.setIntField(
                    virtualSensor,
                    "mType",
                    type
            );

            XposedHelpers.setObjectField(
                    virtualSensor,
                    "mName",
                    model.name
            );

            XposedHelpers.setObjectField(
                    virtualSensor,
                    "mVendor",
                    "Xposed"
            );

            XposedHelpers.setIntField(
                    virtualSensor,
                    "mVersion",
                    BuildConfig.VERSION_CODE
            );

            XposedHelpers.setIntField(
                    virtualSensor,
                    "mHandle",
                    model.handle
            );

            XposedHelpers.setIntField(
                    virtualSensor,
                    "mMinDelay",
                    model.minDelay == -1
                            ? minDelayAccelerometer
                            : model.minDelay
            );

            XposedHelpers.setFloatField(
                    virtualSensor,
                    "mResolution",
                    model.resolution == -1
                            ? 0.01F
                            : model.resolution
            );

            if (model.maxRange != -1) {

                XposedHelpers.setFloatField(
                        virtualSensor,
                        "mMaxRange",
                        model.maxRange
                );
            }

            // Campos opcionales: dependen de la versión Android.
            setOptionalField(
                    virtualSensor,
                    "mStringType",
                    model.stringType
            );

            if (model.permission != null
                    && !"none".equals(model.permission)) {

                setOptionalField(
                        virtualSensor,
                        "mRequiredPermission",
                        model.permission
                );
            }

            // Incorporar a la lista de sensores.
            fullSensorList.add(virtualSensor);

            // Incorporar al mapa de identificadores.
            if (handleToSensor instanceof SparseArray) {

                ((SparseArray<Sensor>) handleToSensor)
                        .put(model.handle, virtualSensor);

            } else if (handleToSensor instanceof Map) {

                ((Map<Integer, Sensor>) handleToSensor)
                        .put(model.handle, virtualSensor);
            }

            occupiedHandles.add(model.handle);

            XposedBridge.log(
                    "SoftGyro: sensor virtual creado: "
                            + model.name
                            + " (tipo "
                            + type
                            + ", handle "
                            + model.handle
                            + ")"
            );
        }
    }

    private void setOptionalField(
            Object target,
            String field,
            Object value
    ) {

        try {

            XposedHelpers.setObjectField(
                    target,
                    field,
                    value
            );

        } catch (Throwable t) {

            XposedBridge.log(
                    "SoftGyro: campo opcional no disponible: "
                            + field
                            + " - "
                            + t
            );
        }
    }
}
