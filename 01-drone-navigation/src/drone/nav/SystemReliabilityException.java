package drone.nav;

/**
 * Thrown when the system detects two consecutive reliability failures
 * and needs to enter safe mode.
 * @author Joshua Koshy
 */
public class SystemReliabilityException extends Exception {

    /**
     * @param message description of why safe mode was triggered
     */
    public SystemReliabilityException(String message) {
        super(message);
    }
}