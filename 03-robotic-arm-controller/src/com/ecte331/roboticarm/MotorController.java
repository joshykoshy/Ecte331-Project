package com.ecte331.roboticarm;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * MotorController - the shared critical resource in the robotic arm system.
 *
 * All three real-time threads (Safety Monitor, Motion Planner, Logger) need
 * to access this to send commands to the motor. Only one thread should be
 * "inside" the critical section at a time.
 *
 * This class exposes TWO access methods on purpose:
 *   - unsynchronizedAccess() : no locking at all (used for Task 1, to show
 *     what goes wrong without synchronization)
 *   - synchronizedAccess()   : proper mutual exclusion using the synchronized
 *     keyword (used for Task 2 onward)
 *
 * NOTE ON JamaicaVM:
 * This project spec asks for JamaicaVM, which is a real-time JVM that gives
 * hard guarantees on thread priority scheduling. We don't have access to it,
 * so this is built and tested on a standard JVM in Eclipse instead. Because
 * a normal JVM only treats Thread.setPriority() as an advisory hint (the OS
 * scheduler can ignore it), the priority inversion/inheritance/ceiling
 * behaviour in later tasks is not guaranteed to appear just from setting
 * thread priorities. To get around this, later classes (Task 3-5) use a
 * custom priority-aware locking mechanism that explicitly checks and manages
 * priority ourselves instead of depending on the OS scheduler. This is
 * explained again in the report.
 */
public class MotorController {

    // used to detect overlapping access when NOT synchronized
    private volatile boolean busy = false;
    private volatile String currentUser = "NONE";

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /**
     * Access the motor WITHOUT any synchronization.
     * This is here to deliberately demonstrate a race condition for Task 1.
     * If two threads are "inside" at the same time, we print a warning so
     * it's obvious in the console output / report, instead of relying on
     * just eyeballing interleaved print statements.
     */
    public void unsynchronizedAccess(String threadName) throws InterruptedException {
        if (busy) {
            System.out.println(">>> RACE CONDITION DETECTED: " + threadName
                    + " entered the critical section while " + currentUser
                    + " was still inside! <<<");
        }
        busy = true;
        currentUser = threadName;

        System.out.println("[" + timestamp() + "] " + threadName
                + " ACQUIRED motor control (UNSYNCHRONIZED)");

        // simulate the actual work of sending a command to the motor
        Thread.sleep(50);

        System.out.println("[" + timestamp() + "] " + threadName
                + " RELEASED motor control");

        busy = false;
        currentUser = "NONE";
    }

    /**
     * Access the motor WITH synchronization (mutual exclusion).
     * Only one thread can be inside this method at a time.
     */
    public synchronized void synchronizedAccess(String threadName) throws InterruptedException {
        System.out.println("[" + timestamp() + "] " + threadName
                + " ACQUIRED motor control (SYNCHRONIZED)");

        Thread.sleep(50);

        System.out.println("[" + timestamp() + "] " + threadName
                + " RELEASED motor control");
    }

    public static String timestamp() {
        return LocalTime.now().format(TIME_FORMAT);
    }
}