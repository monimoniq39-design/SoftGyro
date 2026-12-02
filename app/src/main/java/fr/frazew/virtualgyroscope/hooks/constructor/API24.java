
package fr.frazew.virtualgyroscope.hooks.constructor;

import android.hardware.Sensor;
import android.util.SparseArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import fr.frazew.virtualgyroscope.hooks.SystemSensorManagerHook;

public class API24 extends XC_MethodHook {

    private final SystemSensorManagerHook mSystemSensorManagerHook;

    public API24(XC_LoadPackage.LoadPackageParam lpparam) {
        this.mSystemSensorManagerHook =
                new SystemSensorManagerHook(lpparam);
    }

    @Override
    protected void afterHookedMethod(MethodHookParam param)
            throws Throwable {

        Object manager = param.thisObject;

        // Obtener la lista original de sensores.
        Object originalList = XposedHelpers.getObjectField(
                manager,
                "mFullSensorsList"
        );

        if (!(originalList instanceof ArrayList)) {
            throw new IllegalStateException(
                    "mFullSensorsList no es ArrayList"
            );
        }

        // Trabajar con una copia independiente.
        ArrayList<Sensor> fullSensorList =
                new ArrayList<>((ArrayList<Sensor>) originalList);

        // Obtener el mapa original.
        Object originalMap = XposedHelpers.getObjectField(
                manager,
                "mHandleToSensor"
        );

        Object handleToSensor;

        // Compatibilidad con SparseArray.
        if (originalMap instanceof SparseArray) {

            handleToSensor =
                    ((SparseArray<Sensor>) originalMap).clone();

        // Compatibilidad con Map / HashMap.
        } else if (originalMap instanceof Map) {

            handleToSensor = new HashMap<>(
                    (Map<Integer, Sensor>) originalMap
            );

        } else {

            throw new IllegalStateException(
                    "Tipo de mHandleToSensor no compatible: "
                            + originalMap.getClass().getName()
            );
        }

        // Crear los sensores virtuales.
        mSystemSensorManagerHook.fillSensorLists(
                fullSensorList,
                handleToSensor
        );

        // Instalar las nuevas estructuras.
        XposedHelpers.setObjectField(
                manager,
                "mHandleToSensor",
                handleToSensor
        );

        XposedHelpers.setObjectField(
                manager,
                "mFullSensorsList",
                fullSensorList
        );
    }
}
