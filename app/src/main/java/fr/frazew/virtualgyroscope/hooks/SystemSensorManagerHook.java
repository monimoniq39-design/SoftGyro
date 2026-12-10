package fr.frazew.virtualgyroscope.hooks;

import android.hardware.Sensor;
import android.os.Build;
import android.util.SparseArray;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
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

        // Mapa de handle efectivo, sin tocar el final de SensorModel
        HashMap<SensorModel, Integer> effectiveHandles = new HashMap<>();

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

        // v0.4 MEDIANA - LO CHIQUITITO YA PUESTO ACA, VOS
        // Si no hay acelerometro, minDelay queda en 0 y puede colgar.
        // Lo ponemos en 10000 por defecto.
        int safeMinDelay = minDelayAccelerometer;
        if (safeMinDelay <= 0) {
            safeMinDelay = 10000;
        }

        // Arreglo Duplicados: chequeamos duplicados entre virtuales tambien
        Set<Integer> seenVirtualHandles = new HashSet<>();
        int nextFreeHandle = 1000;
        while (occupiedHandles.contains(nextFreeHandle)) {
            nextFreeHandle++;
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

            int effectiveHandle = model.handle;

            if (occupiedHandles.contains(effectiveHandle)) {
                while (occupiedHandles.contains(nextFreeHandle) || seenVirtualHandles.contains(nextFreeHandle)) {
                    nextFreeHandle++;
                }
                XposedBridge.log("SoftGyro: handle ocupado " + effectiveHandle + ", reasignando a " + nextFreeHandle + " para " + model.name);
                effectiveHandle = nextFreeHandle;
                nextFreeHandle++;
            }

            if (seenVirtualHandles.contains(effectiveHandle)) {
                while (occupiedHandles.contains(nextFreeHandle) || seenVirtualHandles.contains(nextFreeHandle)) {
                    nextFreeHandle++;
                }
                XposedBridge.log("SoftGyro: handle duplicado " + effectiveHandle + ", reasignando a " + nextFreeHandle + " para " + model.name);
                effectiveHandle = nextFreeHandle;
                nextFreeHandle++;
            }

            seenVirtualHandles.add(effectiveHandle);
            effectiveHandles.put(model, effectiveHandle);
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

            int effectiveHandle = effectiveHandles.get(model);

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
                    effectiveHandle
            );

            XposedHelpers.setIntField(
                    virtualSensor,
                    "mMinDelay",
                    model.minDelay == -1
                            ? safeMinDelay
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

            setOptionalIntField(virtualSensor, "mPower", 0);
            setOptionalIntField(virtualSensor, "mFifoReservedEventCount", 0);
            setOptionalIntField(virtualSensor, "mFifoMaxEventCount", 0);
            setOptionalIntField(virtualSensor, "mMaxDelay", 1000000);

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
                        .put(effectiveHandle, virtualSensor);

            } else if (handleToSensor instanceof Map) {

                ((Map<Integer, Sensor>) handleToSensor)
                        .put(effectiveHandle, virtualSensor);
            }

            occupiedHandles.add(effectiveHandle);

            XposedBridge.log(
                    "SoftGyro: sensor virtual creado: "
                            + model.name
                            + " (tipo "
                            + type
                            + ", handle "
                            + effectiveHandle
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

    private void setOptionalIntField(
            Object target,
            String field,
            int value
    ) {
        try {
            XposedHelpers.setIntField(target, field, value);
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
