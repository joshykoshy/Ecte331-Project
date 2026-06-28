package drone.nav;

import java.io.IOException;

/**
 * Thrown when a sensor fails to produce a reading.
 * Extends IOException as specified in the project requirements.
 * @author Joshua Koshy
 */
public class SensorReadException extends IOException {

    /**
     * @param message description of the failure
     */
    public SensorReadException(String message) {
        super(message);
    }
}