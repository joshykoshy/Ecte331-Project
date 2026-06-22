package com.ecte331.roboticarm;

import java.util.concurrent.locks.ReentrantLock;

/**
 * This is the shared resource for Task 3 onward.
 *
 * Because of our special condition, From Task 3
 * onward we switch to an explicit java.util.concurrent.locks.ReentrantLock
 * instead. Reason: ReentrantLock lets us inspect lock state (isLocked(),
 * getQueueLength()) which the implicit synchronized keyword does not expose,
 * and we need that for measuring wait times in Tasks 3-6.
 *
 * The logic here is important; the mutual exclusion here is real because if two threads contend for
 * this resource, one genuinely blocks until the other calls release(). What
 * is NOT guaranteed on a standard JVM is that the OS scheduler will pick the next thread to run based
 * on priority. That part is handled separately by controlled orchestration
 * in the Task 3/4/5 demo classes.
 */
public class PriorityManagedResource {

    private final ReentrantLock lock = new ReentrantLock();

    private volatile String currentHolder = "NONE";
    private volatile int currentHolderPriority = -1;

    public void acquire(String threadName, int priority) {
        lock.lock();
        currentHolder = threadName;
        currentHolderPriority = priority;
        System.out.println("[" + MotorController.timestamp() + "] " + threadName
                + " (priority " + priority + ") ACQUIRED the resource");
    }

    public void release(String threadName) {
        System.out.println("[" + MotorController.timestamp() + "] " + threadName
                + " RELEASED the resource");
        currentHolder = "NONE";
        currentHolderPriority = -1;
        lock.unlock();
    }

    public String getCurrentHolder() {
        return currentHolder;
    }

    public int getCurrentHolderPriority() {
        return currentHolderPriority;
    }

    public boolean isLocked() {
        return lock.isLocked();
    }

    public int getQueueLength() {
        return lock.getQueueLength();
    }
}