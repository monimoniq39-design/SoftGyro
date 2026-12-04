
package fr.frazew.virtualgyroscope;

public class SensorModel {

    public final int sensorType;

    public final String name;
    public final int handle;

    public final float resolution;
    public final int minDelay;
    public final float maxRange;

    public final String stringType;
    public final String permission;

    public boolean isAlreadyNative = false;

    public SensorModel(
            int sensorType,
            String name,
            int handle,
            float resolution,
            int minDelay,
            float maxRange,
            String stringType,
            String permission
    ) {

        this.sensorType = sensorType;

        this.name = name;
        this.handle = handle;

        this.resolution = resolution;
        this.minDelay = minDelay;
        this.maxRange = maxRange;

        this.stringType = stringType;
        this.permission = permission;
    }
}
