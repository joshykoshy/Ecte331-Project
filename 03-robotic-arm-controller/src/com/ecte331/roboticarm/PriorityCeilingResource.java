package com.ecte331.roboticarm;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Shared resource for Task 5 - Priority Ceiling Protocol.
 *
 * Unlike PriorityInheritanceResource (Task 4), which only boosts the
 * holder's priority reactively when a higher-priority thread actually
 * blocks on it, this class assigns a fixed CEILING priority to the
 * resource itself. Any thread that acquires this resource immediately
 * runs at the ceiling priority for as long as it holds it, regardless of
 * whether any other thread is currently waiting.
 *
 * The ceiling priority should be set to the highest priority of any thread
 * that could ever need this resource (here, SafetyMonitor's MAX_PRIORITY).
 * Because the holder always runs at this ceiling, no lower-or-equal
 * priority thread (e.g. MotionPlanner) can ever preempt it while it holds
 * the resource - which prevents priority inversion from occurring at all,
 * rather than reacting to it after it has already started (as inheritance
 * does).
 *
 * As with the other protocols in this project, the actual priority
 * boost/restore calls are real (Thread.setPriority()), but their effect on
 * scheduling is only guaranteed on a true real-time JVM such as JamaicaVM 
 */
public class PriorityCeilingResource {

    private final ReentrantLock lock = new ReentrantLock();
    private final int ceilingPriority;

    private volatile String holderName = "NONE";
    private volatile int holderOriginalPriority = -1;

    public PriorityCeilingResource(int ceilingPriority) {
        this.ceilingPriority = ceilingPriority;
    }

    public void acquire(String name) {
        Thread self = Thread.currentThread();

        lock.lock();

        int originalPriority = self.getPriority();

        if (originalPriority != ceilingPriority) {
            System.out.println("[" + MotorController.timestamp() + "] CEILING: " + name
                    + " priority raised from " + originalPriority
                    + " to ceiling priority " + ceilingPriority);
            self.setPriority(ceilingPriority);
        }

        holderOriginalPriority = originalPriority;
        holderName = name;

        System.out.println("[" + MotorController.timestamp() + "] " + name
                + " ACQUIRED the resource (running at ceiling priority " + ceilingPriority + ")");
    }

    public void release(String name) {
        Thread self = Thread.currentThread();

        System.out.println("[" + MotorController.timestamp() + "] " + name + " RELEASED the resource");

        if (self.getPriority() != holderOriginalPriority) {
            System.out.println("[" + MotorController.timestamp() + "] CEILING: " + name
                    + " priority restored from " + ceilingPriority
                    + " to " + holderOriginalPriority);
            self.setPriority(holderOriginalPriority);
        }

        holderName = "NONE";
        lock.unlock();
    }

    public String getCurrentHolder() {
        return holderName;
    }

    public int getCeilingPriority() {
        return ceilingPriority;
    }
}