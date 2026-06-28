package drone.nav;

import java.util.Random;

/**
 * Simulates an altitude sensor that can produce valid readings,
 * corrupted readings, or fail entirely based on random chance.
 * @author Joshua Koshy
 */
public class AltitudeSensor {

    private String name;
    private int baseline;
    private int range;
    private Random rng;

    /**
     * Sets up the sensor with a name and reading parameters.
     * @param name sensor identifier like "A", "B", or "C"
     * @param baseline the base altitude for generating readings
     * @param range how much the reading can vary from baseline
     */
    public AltitudeSensor(String name, int baseline, int range) {
        this.name = name;
        this.baseline = baseline;
        this.range = range;
        this.rng = new Random();
    }

    /**
     * Tries to get an altitude reading from this sensor.
     * Has a 15% chance of failing, 15% of returning garbage,
     * and 70% of giving a good reading.
     * @return the altitude reading as an integer
     * @throws SensorReadException if the sensor "malfunctions"
     */
    public int readSensor() throws SensorReadException {
        int chance = rng.nextInt(100);

        if (chance < 15) {
            // sensor broke, throw exception
            throw new SensorReadException(name + " sensor malfunction");
        } else if (chance < 30) {
            // corrupted data - value outside [0, 200]
            // pick either a negative number or something over 200
            boolean goNegative = rng.nextBoolean();
            if (goNegative) {
                return -(rng.nextInt(80) + 1);   // -1 to -80
            } else {
                return 201 + rng.nextInt(150);     // 201 to 350
            }
        } else {
            // normal reading
            return baseline + rng.nextInt(range);
        }
    }

    /**
     * @return the name/id of this sensor
     */
    public String getName() {
        return name;
    }
}