package drone.nav;

import java.util.ArrayList;

/**
 * Main class that runs the drone altitude simulation.
 * Reads from 3 sensors, applies majority voting (TMR),
 * tracks reliability, and enters safe mode if needed.
 * @author Joshua Koshy
 */
public class DroneNavigator {

    // valid altitude must be between these
    private static final int MIN_ALT = 0;
    private static final int MAX_ALT = 200;

    /**
     * Entry point. Runs the simulation loop inside a try-catch
     * so that SystemReliabilityException triggers safe mode.
     * @param args not used
     */
    public static void main(String[] args) {
        EventLogger log = new EventLogger();
        log.record("-- drone navigation system starting --");

        // set up sensors with baseline 100 and range 11 (gives 100-110)
        AltitudeSensor sA = new AltitudeSensor("A", 100, 11);
        AltitudeSensor sB = new AltitudeSensor("B", 100, 11);
        AltitudeSensor sC = new AltitudeSensor("C", 100, 11);

        int lastGoodAltitude = 100;   // fallback value
        int failsInARow = 0;          // consecutive failure counter
        int rounds = 15;              // how many cycles to run

        log.record("baseline=100, range=11, rounds=" + rounds);
        log.record("log file: " + log.getFileName());

        try {
            for (int i = 1; i <= rounds; i++) {
                log.record("--- round " + i + " ---");

                // arrays to hold readings and whether each sensor worked
                int[] readings = new int[3];
                boolean[] valid = new boolean[3];
                AltitudeSensor[] sensors = {sA, sB, sC};
                String[] labels = {"A", "B", "C"};

                // try reading each sensor
                for (int s = 0; s < 3; s++) {
                    try {
                        readings[s] = sensors[s].readSensor();

                        // check if reading is within valid range
                        if (readings[s] < MIN_ALT || readings[s] > MAX_ALT) {
                            log.record("sensor " + labels[s]
                                + ": corrupted reading " + readings[s]
                                + " (outside 0-200)");
                            valid[s] = false;
                        } else {
                            log.record("sensor " + labels[s]
                                + ": reading = " + readings[s]);
                            valid[s] = true;
                        }
                    } catch (SensorReadException e) {
                        log.record("sensor " + labels[s]
                            + ": failed - " + e.getMessage());
                        valid[s] = false;
                    }
                }

                // count how many sensors gave us usable data
                int goodCount = 0;
                ArrayList<Integer> goodValues = new ArrayList<>();
                ArrayList<String> goodNames = new ArrayList<>();
                ArrayList<String> badNames = new ArrayList<>();

                for (int s = 0; s < 3; s++) {
                    if (valid[s]) {
                        goodCount++;
                        goodValues.add(readings[s]);
                        goodNames.add(labels[s]);
                    } else {
                        badNames.add(labels[s]);
                    }
                }

                // reliability check - need at least 2 good readings
                if (goodCount < 2) {
                    log.record("not enough valid readings (" + goodCount
                        + "), sensors down: " + badNames);
                    failsInARow++;
                    log.record("reliability failure #" + failsInARow);

                    if (failsInARow >= 2) {
                        throw new SystemReliabilityException(
                            "two consecutive failures, system unreliable");
                    }

                    log.record("using fallback altitude: " + lastGoodAltitude);
                    log.record("---");
                    continue;
                }

                // majority voting
                int decided = -1;
                boolean majorityFound = false;

                if (goodCount == 3) {
                    int a = goodValues.get(0);
                    int b = goodValues.get(1);
                    int c = goodValues.get(2);

                    if (a == b && b == c) {
                        // all three match
                        decided = a;
                        majorityFound = true;
                        log.record("all sensors agree, altitude = " + a);
                    } else if (a == b) {
                        decided = a;
                        majorityFound = true;
                        log.record("sensors " + goodNames.get(0) + " and "
                            + goodNames.get(1) + " agree on " + a
                            + ", outlier: sensor " + goodNames.get(2)
                            + " (had " + c + ")");
                    } else if (a == c) {
                        decided = a;
                        majorityFound = true;
                        log.record("sensors " + goodNames.get(0) + " and "
                            + goodNames.get(2) + " agree on " + a
                            + ", outlier: sensor " + goodNames.get(1)
                            + " (had " + b + ")");
                    } else if (b == c) {
                        decided = b;
                        majorityFound = true;
                        log.record("sensors " + goodNames.get(1) + " and "
                            + goodNames.get(2) + " agree on " + b
                            + ", outlier: sensor " + goodNames.get(0)
                            + " (had " + a + ")");
                    } else {
                        // all three valid but all different
                        log.record("all readings differ ("
                            + goodNames.get(0) + "=" + a + ", "
                            + goodNames.get(1) + "=" + b + ", "
                            + goodNames.get(2) + "=" + c + ")");
                    }
                } else if (goodCount == 2) {
                    int a = goodValues.get(0);
                    int b = goodValues.get(1);

                    if (a == b) {
                        decided = a;
                        majorityFound = true;
                        log.record("sensors " + goodNames.get(0) + " and "
                            + goodNames.get(1) + " agree on " + a);
                    } else {
                        log.record("two valid readings but they differ ("
                            + goodNames.get(0) + "=" + a + ", "
                            + goodNames.get(1) + "=" + b + ")");
                    }
                }

                // update altitude or handle failure
                if (majorityFound) {
                    lastGoodAltitude = decided;
                    failsInARow = 0;
                    log.record("decided altitude: " + decided);
                    log.record("system ok");
                } else {
                    // no majority = reliability failure
                    failsInARow++;
                    log.record("no majority found, reliability failure #"
                        + failsInARow);

                    if (failsInARow >= 2) {
                        throw new SystemReliabilityException(
                            "two consecutive failures, system unreliable");
                    }

                    log.record("falling back to previous altitude: "
                        + lastGoodAltitude);
                }

                log.record("---");
            }

            log.record("simulation finished normally after " + rounds + " rounds");

        } catch (SystemReliabilityException e) {
            // safe mode
            log.record("*** safe mode activated ***");
            log.record("reason: " + e.getMessage());
            log.record("drone is halting operations");
            log.record("*** system stopped ***");
        }

        log.close();
    }
}