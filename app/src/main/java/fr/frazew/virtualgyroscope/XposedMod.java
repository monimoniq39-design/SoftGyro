package fr.frazew.virtualgyroscope;

import android.content.Context;
import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.util.SparseArray;
import android.util.SparseIntArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class XposedMod implements IXposedHookLoadPackage {

    public static boolean FIRST_LAUNCH_SINCE_BOOT = true;

    public static float MAGNETIC_RESOLUTION;
    public static float ACCELEROMETER_RESOLUTION;

    public static final SparseIntArray sensorTypetoHandle =
            new SparseIntArray();

    public static final SparseArray<SensorModel> sensorsToEmulate =
            new SparseArray<>();

    private static final List<VirtualRegistration> registrations =
            new ArrayList<>();

    private static class VirtualRegistration {

        final SensorManager manager;
        final SensorEventListener realListener;
        final Sensor virtualSensor;
        final VirtualSensorListener virtualListener;

        VirtualRegistration(
                SensorManager manager,
                SensorEventListener realListener,
                Sensor virtualSensor,
                VirtualSensorListener virtualListener
        ) {
            this.manager = manager;
            this.realListener = realListener;
            this.virtualSensor = virtualSensor;
            this.virtualListener = virtualListener;
        }
    }

    static {
        sensorTypetoHandle.put(Sensor.TYPE_ROTATION_VECTOR, 4242);
        sensorTypetoHandle.put(Sensor.TYPE_GYROSCOPE, 4243);
        sensorTypetoHandle.put(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR, 4244);
        sensorTypetoHandle.put(Sensor.TYPE_GRAVITY, 4245);
        sensorTypetoHandle.put(Sensor.TYPE_LINEAR_ACCELERATION, 4246);
        sensorTypetoHandle.put(Sensor.TYPE_GAME_ROTATION_VECTOR, 4247);

        addModel(
                Sensor.TYPE_ROTATION_VECTOR,
                "SoftGyro RotationVector",
                -1,
                Sensor.STRING_TYPE_ROTATION_VECTOR,
                "none"
        );

        addModel(
                Sensor.TYPE_GYROSCOPE,
                "SoftGyro Gyroscope",
                5460,
                Sensor.STRING_TYPE_GYROSCOPE,
                "android.hardware.sensor.gyroscope"
        );

        addModel(
                Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR,
                "SoftGyro GeomagneticRotationVector",
                -1,
                Sensor.STRING_TYPE_GEOMAGNETIC_ROTATION_VECTOR,
                "none"
        );

        addModel(
                Sensor.TYPE_GRAVITY,
                "SoftGyro Gravity",
                -1,
                Sensor.STRING_TYPE_GRAVITY,
                "none"
        );

        addModel(
                Sensor.TYPE_LINEAR_ACCELERATION,
                "SoftGyro LinearAcceleration",
                -1,
                Sensor.STRING_TYPE_LINEAR_ACCELERATION,
                "none"
        );

        addModel(
                Sensor.TYPE_GAME_ROTATION_VECTOR,
                "SoftGyro GameRotationVector",
                -1,
                Sensor.STRING_TYPE_GAME_ROTATION_VECTOR,
                "none"
        );
    }

    private static void addModel(
            int type,
            String name,
            float maxRange,
            String stringType,
            String permission
    ) {
        sensorsToEmulate.put(
                type,
                new SensorModel(
                        type,
                        name,
                        sensorTypetoHandle.get(type),
                        0.01F,
                        -1,
                        maxRange,
                        stringType,
                        permission
                )
        );
    }

    @Override
    public void handleLoadPackage(final LoadPackageParam lpparam)
            throws Throwable {

        if ("android".equals(lpparam.packageName)) {

            if (FIRST_LAUNCH_SINCE_BOOT) {
                FIRST_LAUNCH_SINCE_BOOT = false;
                XposedBridge.log("SoftGyro: cargado");
            }

            try {
                hookSystemFeatures(lpparam);
            } catch (Throwable t) {
                XposedBridge.log(
                        "SoftGyro: fallo hookSystemFeatures: " + t
                );
            }
        }

        try {
            hookAppFeatureCheck(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(
                    "SoftGyro: fallo hookAppFeatureCheck: " + t
            );
        }

        try {
            hookSensorValues(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(
                    "SoftGyro: fallo hookSensorValues: " + t
            );
        }

        try {
            addSensors(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(
                    "SoftGyro: fallo addSensors: " + t
            );
        }

        try {
            enableSensors(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(
                    "SoftGyro: fallo enableSensors: " + t
            );
        }

        try {
            registerListenerHook(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(
                    "SoftGyro: fallo registerListenerHook: " + t
            );
        }
    }

    private void hookSensorValues(final LoadPackageParam lpparam) {

        XposedHelpers.findAndHookMethod(
                "android.hardware.SystemSensorManager$SensorEventQueue",
                lpparam.classLoader,
                "dispatchSensorEvent",
                int.class,
                float[].class,
                int.class,
                long.class,
                new fr.frazew.virtualgyroscope.hooks.sensorchange.API24()
        );
    }

    private void addSensors(final LoadPackageParam lpparam) {

        XposedHelpers.findAndHookConstructor(
                "android.hardware.SystemSensorManager",
                lpparam.classLoader,
                Context.class,
                Looper.class,
                new fr.frazew.virtualgyroscope.hooks.constructor.API24(
                        lpparam
                )
        );
    }

    private void enableSensors(final LoadPackageParam lpparam) {

        final XC_MethodHook enableHook = new XC_MethodHook() {

            @Override
            protected void afterHookedMethod(MethodHookParam param)
                    throws Throwable {

                if (param.args.length == 0
                        || !(param.args[0] instanceof Sensor)) {
                    return;
                }

                SensorModel model = sensorsToEmulate.get(
                        ((Sensor) param.args[0]).getType()
                );

                if (model != null && !model.isAlreadyNative) {
                    param.setResult(0);
                }
            }
        };

        try {
            XposedHelpers.findAndHookMethod(
                    "android.hardware.SystemSensorManager$BaseEventQueue",
                    lpparam.classLoader,
                    "enableSensor",
                    Sensor.class,
                    int.class,
                    int.class,
                    enableHook
            );

        } catch (Throwable e) {

            XposedBridge.log(
                    "SoftGyro: enableSensor(3 args) no encontrado"
            );

            try {
                XposedHelpers.findAndHookMethod(
                        "android.hardware.SystemSensorManager$BaseEventQueue",
                        lpparam.classLoader,
                        "enableSensor",
                        Sensor.class,
                        int.class,
                        int.class,
                        int.class,
                        enableHook
                );

            } catch (Throwable e1) {

                XposedBridge.log(
                        "SoftGyro: tampoco se encontró enableSensor(4 args)"
                );
            }
        }
    }

    private static boolean registerWith(
            SensorManager sm,
            SensorEventListener listener,
            Sensor sensor,
            int period,
            Integer latency,
            Handler handler
    ) {

        if (latency != null && handler != null) {
            return sm.registerListener(
                    listener, sensor, period, latency, handler
            );
        }

        if (latency != null) {
            return sm.registerListener(
                    listener, sensor, period, latency
            );
        }

        if (handler != null) {
            return sm.registerListener(
                    listener, sensor, period, handler
            );
        }

        return sm.registerListener(listener, sensor, period);
    }

    private static VirtualRegistration findRegistration(
            SensorManager manager,
            SensorEventListener listener,
            Sensor sensor
    ) {

        synchronized (registrations) {

            for (VirtualRegistration registration : registrations) {

                if (registration.manager == manager
                        && registration.realListener == listener
                        && registration.virtualSensor.getType()
                        == sensor.getType()) {

                    return registration;
                }
            }
        }

        return null;
    }

    private static VirtualRegistration findAnyRegistration(
            SensorManager manager,
            SensorEventListener listener
    ) {
        synchronized (registrations) {
            for (VirtualRegistration registration : registrations) {
                if (registration.manager == manager
                        && registration.realListener == listener) {
                    return registration;
                }
            }
        }
        return null;
    }

    private static void removeRegistration(
            VirtualRegistration registration
    ) {

        synchronized (registrations) {
            registrations.remove(registration);
        }
    }

    private void registerListenerHook(final LoadPackageParam lpparam) {

        XposedBridge.hookAllMethods(
                SensorManager.class,
                "registerListener",
                new XC_MethodHook() {

                    @Override
                    protected void beforeHookedMethod(MethodHookParam param)
                            throws Throwable {

                        Object[] args = param.args;

                        if (args.length < 3
                                || !(args[0] instanceof SensorEventListener)
                                || !(args[1] instanceof Sensor)
                                || !(args[2] instanceof Integer)) {
                            return;
                        }

                        SensorEventListener listener =
                                (SensorEventListener) args[0];

                        Sensor sensor = (Sensor) args[1];

                        if (listener instanceof VirtualSensorListener) {
                            return;
                        }

                        SensorModel model = sensorsToEmulate.get(
                                sensor.getType()
                        );

                        if (model == null || model.isAlreadyNative) {
                            return;
                        }

                        int period = (Integer) args[2];

                        // Forzar a que sea mas rapido para juegos
                        if (period > 10000) {
                            period = 10000;
                            param.args[2] = period;
                        }

                        // LOS 2 AL MAXIMO: acelerometro y brujula en FASTEST = 0
                        int accelPeriod = 0;
                        int magPeriod = 0;

                        Handler handler = null;
                        Integer latency = null;

                        for (int i = 3; i < args.length; i++) {

                            if (args[i] instanceof Handler) {
                                handler = (Handler) args[i];

                            } else if (args[i] instanceof Integer) {
                                latency = (Integer) args[i];
                            }
                        }

                        SensorManager sm =
                                (SensorManager) param.thisObject;

                        Sensor accel = sm.getDefaultSensor(
                                Sensor.TYPE_ACCELEROMETER
                        );

                        Sensor mag = sm.getDefaultSensor(
                                Sensor.TYPE_MAGNETIC_FIELD
                        );

                        if (accel == null || mag == null) {

                            XposedBridge.log(
                                    "SoftGyro: falta acelerometro o magnetometro"
                            );

                            param.setResult(false);
                            return;
                        }

                        VirtualRegistration existing =
                                findRegistration(sm, listener, sensor);

                        // v0.4 MEDIANA: CORREGIDO
                        // Antes reusaba el mismo VirtualSensorListener para
                        // diferentes sensores virtuales (ej: Giroscopio y
                        // Game Rotation). Eso mezclaba los tipos.
                        // Ahora: si ya existe para ESTE tipo, lo reusamos.
                        // Si es para otro tipo, creamos uno nuevo para ese tipo.
                        // Y borramos la variable alreadyRegistered que no servia.

                        VirtualSensorListener special;

                        if (existing != null) {
                            special = existing.virtualListener;
                        } else {
                            special = new VirtualSensorListener(
                                    listener,
                                    sensor
                            );
                        }

                        // Solo registramos acelerometro y brujula una vez
                        // por listener, no por cada sensor virtual
                        boolean needRegisterSensors = (findAnyRegistration(sm, listener) == null);

                        if (needRegisterSensors) {
                            boolean accelRegistered = registerWith(
                                    sm,
                                    special,
                                    accel,
                                    accelPeriod,
                                    latency,
                                    handler
                            );

                            if (!accelRegistered) {

                                XposedBridge.log(
                                        "SoftGyro: fallo al registrar acelerometro"
                                );

                                if (existing != null) {
                                    XposedHelpers.callMethod(
                                            sm,
                                            "unregisterListenerImpl",
                                            special,
                                            null
                                    );

                                    removeRegistration(existing);
                                }

                                param.setResult(false);
                                return;
                            }

                            boolean magRegistered = registerWith(
                                    sm,
                                    special,
                                    mag,
                                    magPeriod,
                                    latency,
                                    handler
                            );

                            if (!magRegistered) {

                                XposedBridge.log(
                                        "SoftGyro: fallo al registrar magnetometro"
                                );

                                XposedHelpers.callMethod(
                                        sm,
                                        "unregisterListenerImpl",
                                        special,
                                        null
                                );

                                if (existing != null) {
                                    removeRegistration(existing);
                                }

                                param.setResult(false);
                                return;
                            }
                        }

                        if (existing == null) {

                            VirtualRegistration registration =
                                    new VirtualRegistration(
                                            sm,
                                            listener,
                                            sensor,
                                            special
                                    );

                            synchronized (registrations) {
                                registrations.add(registration);
                            }
                        }

                        param.args[0] = special;
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                "android.hardware.SystemSensorManager",
                lpparam.classLoader,
                "unregisterListenerImpl",
                SensorEventListener.class,
                Sensor.class,
                new XC_MethodHook() {

                    @Override
                    protected void afterHookedMethod(MethodHookParam param)
                            throws Throwable {

                        if (!(param.args[0] instanceof SensorEventListener)) {
                            return;
                        }

                        SensorEventListener originalListener =
                                (SensorEventListener) param.args[0];

                        if (originalListener instanceof VirtualSensorListener) {
                            return;
                        }

                        Sensor requestedSensor =
                                param.args[1] instanceof Sensor
                                        ? (Sensor) param.args[1]
                                        : null;

                        List<VirtualRegistration> toRemove =
                                new ArrayList<>();

                        synchronized (registrations) {

                            for (VirtualRegistration registration
                                    : registrations) {

                                if (registration.manager != param.thisObject
                                        || registration.realListener
                                        != originalListener) {
                                    continue;
                                }

                                if (requestedSensor == null
                                        || registration.virtualSensor.getType()
                                        == requestedSensor.getType()) {

                                    toRemove.add(registration);
                                }
                            }

                            registrations.removeAll(toRemove);
                        }

                        for (VirtualRegistration registration : toRemove) {

                            try {
                                XposedHelpers.callMethod(
                                        param.thisObject,
                                        "unregisterListenerImpl",
                                        registration.virtualListener,
                                        null
                                );

                            } catch (Throwable t) {

                                XposedBridge.log(
                                        "SoftGyro: error al desregistrar listener virtual: "
                                                + t
                                );
                            }
                        }
                    }
                }
        );
    }

    @SuppressWarnings("unchecked")
    private void hookSystemFeatures(final LoadPackageParam lpparam) {

        Class<?> cfg = XposedHelpers.findClass(
                "com.android.server.SystemConfig",
                lpparam.classLoader
        );

        XposedBridge.hookAllMethods(
                cfg,
                "getAvailableFeatures",
                new XC_MethodHook() {

                    @Override
                    protected void afterHookedMethod(MethodHookParam param)
                            throws Throwable {

                        Map<String, FeatureInfo> features =
                                (Map<String, FeatureInfo>) param.getResult();

                        if (features != null
                                && !features.containsKey(
                                PackageManager.FEATURE_SENSOR_GYROSCOPE
                        )) {

                            FeatureInfo gyro = new FeatureInfo();

                            gyro.name =
                                    PackageManager.FEATURE_SENSOR_GYROSCOPE;

                            features.put(
                                    PackageManager.FEATURE_SENSOR_GYROSCOPE,
                                    gyro
                            );
                        }
                    }
                }
        );
    }

    private void hookAppFeatureCheck(final LoadPackageParam lpparam) {

        Class<?> apm = XposedHelpers.findClass(
                "android.app.ApplicationPackageManager",
                lpparam.classLoader
        );

        XposedBridge.hookAllMethods(
                apm,
                "hasSystemFeature",
                new XC_MethodHook() {

                    @Override
                    protected void afterHookedMethod(MethodHookParam param)
                            throws Throwable {

                        if (param.args.length > 0
                                && PackageManager.FEATURE_SENSOR_GYROSCOPE
                                .equals(param.args[0])) {

                            param.setResult(true);
                        }
                    }
                }
        );
    }
	}
