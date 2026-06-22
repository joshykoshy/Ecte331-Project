package com.ecte331.roboticarm;

import java.util.concurrent.CountDownLatch;

/**
 * Task 3: Priority Inversion Demonstration
 *
 * Scenario 
 *   1. Logger (LOW priority) acquires the shared resource first.
 *   2. SafetyMonitor (HIGH priority) then attempts to acquire it and blocks,
 *      because Logger is still holding it.
 *   3. MotionPlanner (MEDIUM priority) starts running during this window.
 *      Even though MotionPlanner does not need the shared resource at all,
 *      its execution represents the classic priority inversion problem:
 *      a medium-priority thread can run while a high-priority thread is
 *      stuck waiting on a low-priority thread.
 *
 * IMPORTANT
 * On a real-time OS with priority-based preemptive scheduling, Logger would
 * genuinely be starved of CPU time while MotionPlanner runs, which is what
 * delays Logger from finishing its critical section and releasing the lock.
 * On a standard JVM there is no guarantee of this - MotionPlanner might run
 * on a different CPU core with no effect on Logger at all.
 *
 * To make this reproducible, Logger is explicitly made to wait on a
 * CountDownLatch until MotionPlanner has finished, before it is allowed to
 * release the resource. This deterministically simulates the *effect* that
 * priority-based preemption would have caused. The blocking of SafetyMonitor
 * and its measured wait time are NOT simulated - they are the real,
 * observable result of contending for the same ReentrantLock.
 */
public class Task3_PriorityInversionDemo {

    private static final int LOGGER_INITIAL_WORK_MS = 500;
    private static final int LOGGER_FINAL_WORK_MS = 300;
    private static final int MOTION_PLANNER_WORK_MS = 2000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Priority Inversion Demonstration\n");
        System.out.println("Logger (LOW) will acquire the resource first.");
        System.out.println("SafetyMonitor (HIGH) will then try to acquire it and block.");
        System.out.println("MotionPlanner (MEDIUM) will run in the meantime, extending SafetyMonitor's wait.\n");

        PriorityManagedResource resource = new PriorityManagedResource();

        CountDownLatch loggerHasLock = new CountDownLatch(1);
        CountDownLatch motionPlannerDone = new CountDownLatch(1);

        Thread logger = new Thread(() -> {
            resource.acquire("Logger", Thread.MIN_PRIORITY);
            loggerHasLock.countDown();

            try {
                System.out.println("[" + MotorController.timestamp()
                        + "] Logger doing initial low-priority work (" + LOGGER_INITIAL_WORK_MS + "ms)...");
                Thread.sleep(LOGGER_INITIAL_WORK_MS);

                System.out.println("[" + MotorController.timestamp()
                        + "] Logger now waiting on MotionPlanner to finish "
                        + "(simulates being preempted by the medium-priority thread)...");
                motionPlannerDone.await();

                System.out.println("[" + MotorController.timestamp()
                        + "] Logger resumed, finishing remaining work (" + LOGGER_FINAL_WORK_MS + "ms)...");
                Thread.sleep(LOGGER_FINAL_WORK_MS);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            resource.release("Logger");
        }, "Logger");

        Thread safetyMonitor = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(50); // small controlled buffer so Logger has genuinely started
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("[" + MotorController.timestamp()
                    + "] SafetyMonitor attempting to acquire resource (currently held by "
                    + resource.getCurrentHolder() + ", priority " + resource.getCurrentHolderPriority() + ")");

            long waitStart = System.currentTimeMillis();
            resource.acquire("SafetyMonitor", Thread.MAX_PRIORITY);
            long waitTime = System.currentTimeMillis() - waitStart;

            System.out.println(">>> SafetyMonitor was BLOCKED for " + waitTime
                    + " ms before acquiring the resource <<<");

            resource.release("SafetyMonitor");
        }, "SafetyMonitor");

        Thread motionPlanner = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(150); // starts just after SafetyMonitor begins blocking
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("[" + MotorController.timestamp()
                    + "] MotionPlanner starting execution (does NOT need the resource, "
                    + "simulated work: " + MOTION_PLANNER_WORK_MS + "ms)");

            try {
                Thread.sleep(MOTION_PLANNER_WORK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("[" + MotorController.timestamp() + "] MotionPlanner finished execution");
            motionPlannerDone.countDown();
        }, "MotionPlanner");

        safetyMonitor.setPriority(Thread.MAX_PRIORITY);
        motionPlanner.setPriority(Thread.NORM_PRIORITY);
        logger.setPriority(Thread.MIN_PRIORITY);

        logger.start();
        safetyMonitor.start();
        motionPlanner.start();

        logger.join();
        safetyMonitor.join();
        motionPlanner.join();

        System.out.println("\n Output Finished. SafetyMonitor's blocked wait time above is the key metric.");
        System.out.println("Expected wait time is roughly: 50ms buffer + remaining Logger initial work");
        System.out.println("+ MotionPlanner's " + MOTION_PLANNER_WORK_MS + "ms + Logger's final "
                + LOGGER_FINAL_WORK_MS + "ms of work.");
    }
}