package com.ecte331.roboticarm;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Shared resource for Task 4 - Priority Inheritance Protocol.
 *
 * Java has no built-in priority inheritance mechanism, so this is simulated
 * by dynamically adjusting thread priorities using Thread.setPriority() at
 * runtime.
 *
 * It works as follows:
 *   - When a thread calls acquire() and finds the resource already held by
 *     another thread with a LOWER priority than its own, it boosts the
 *     holder's priority to match its own BEFORE blocking on the lock.
 *   - When the holder releases the resource, its original priority
 *     (recorded at the moment it first acquired the lock) is restored.
 *
 * This is a real, working implementation of the boost/restore mechanic
 * (Thread.setPriority() calls actually happen and are logged). What is NOT
 * guaranteed, per the JamaicaVM deviation discussed in the report, is that
 * a standard JVM's scheduler will necessarily use this boosted priority to
 * prevent a medium-priority thread from running during that window - that
 * guarantee only holds on a true real-time OS/JVM. The Task4 demo class
 * accounts for this.
 */
public class PriorityInheritanceResource {

    private final ReentrantLock lock = new ReentrantLock();

    private volatile Thread holderThread = null;
    private volatile String holderName = "NONE";
    private volatile int holderOriginalPriority = -1;

    public void acquire(String name, int priority) {
        Thread self = Thread.currentThread();

        Thread currentHolder = holderThread;
        if (currentHolder != null && !lock.isHeldByCurrentThread()) {
            int holderCurrentPriority = currentHolder.getPriority();
            if (priority > holderCurrentPriority) {
                System.out.println("[" + MotorController.timestamp() + "] INHERITANCE: "
                        + holderName + " priority boosted from " + holderCurrentPriority
                        + " to " + priority + " (blocked by " + name + ")");
                currentHolder.setPriority(priority);
            }
        }

        lock.lock();

        // record this thread's priority as it was at the moment it actually
        // acquired the lock - this is its "true" priority before any future
        // boosting happens to it as the new holder
        holderOriginalPriority = self.getPriority();
        holderThread = self;
        holderName = name;

        System.out.println("[" + MotorController.timestamp() + "] " + name
                + " (priority " + self.getPriority() + ") ACQUIRED the resource");
    }

    public void release(String name) {
        Thread self = Thread.currentThread();

        if (self.getPriority() != holderOriginalPriority) {
            System.out.println("[" + MotorController.timestamp() + "] INHERITANCE: " + name
                    + " priority restored from " + self.getPriority()
                    + " to " + holderOriginalPriority);
            self.setPriority(holderOriginalPriority);
        }

        System.out.println("[" + MotorController.timestamp() + "] " + name + " RELEASED the resource");

        holderThread = null;
        holderName = "NONE";
        lock.unlock();
    }

    public String getCurrentHolder() {
        return holderName;
    }
}