package com.ecte331.roboticarm;

import java.util.concurrent.CountDownLatch;

/**
 * Task 5: Priority Ceiling Protocol
 *
 * Same three-thread scenario as Tasks 3 and 4, but now using
 * PriorityCeilingResource with its ceiling set to Thread.MAX_PRIORITY (the
 * priority of SafetyMonitor, the highest-priority thread that ever needs
 * this resource).
 *
 * In Task 4, Logger only inherited a boosted priority reactively, at the
 * moment SafetyMonitor actually started blocking on the resource. Here,
 * Logger is boosted to the ceiling priority the instant it acquires the
 * resource - before SafetyMonitor has even attempted to access it. This is
 * a proactive rather than reactive protection: it does not depend on
 * detecting a specific blocking event, which makes it simpler to reason
 * about, at the cost of the holder running at an elevated priority for its
 * entire critical section every time, even on runs where no other thread
 * ends up contending for the resource at all.
 */
public class Task5_PriorityCeilingDemo {

    private static final int LOGGER_INITIAL_WORK_MS = 500;
    private static final int LOGGER_FINAL_WORK_MS = 300;
    private static final int MOTION_PLANNER_WORK_MS = 2000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println(" Priority Ceiling Protocol \n");
        System.out.println("Same scenario as Tasks 3/4, but the resource itself carries a fixed");
        System.out.println("ceiling priority (" + Thread.MAX_PRIORITY + "). Logger is raised to this ceiling");
        System.out.println("the instant it acquires the resource, before SafetyMonitor even attempts");
        System.out.println("to access it.\n");

        PriorityCeilingResource resource = new PriorityCeilingResource(Thread.MAX_PRIORITY);
        CountDownLatch loggerHasLock = new CountDownLatch(1);

        Thread logger = new Thread(() -> {
            resource.acquire("Logger");
            loggerHasLock.countDown();

            try {
                System.out.println("[" + MotorController.timestamp()
                        + "] Logger doing initial work (" + LOGGER_INITIAL_WORK_MS + "ms)...");
                Thread.sleep(LOGGER_INITIAL_WORK_MS);

                System.out.println("[" + MotorController.timestamp()
                        + "] Logger doing final work (" + LOGGER_FINAL_WORK_MS + "ms)...");
                Thread.sleep(LOGGER_FINAL_WORK_MS);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            resource.release("Logger");
        }, "Logger");

        Thread safetyMonitor = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("[" + MotorController.timestamp()
                    + "] SafetyMonitor attempting to acquire resource (currently held by "
                    + resource.getCurrentHolder() + ")");

            long waitStart = System.currentTimeMillis();
            resource.acquire("SafetyMonitor");
            long waitTime = System.currentTimeMillis() - waitStart;

            System.out.println(">>> SafetyMonitor was BLOCKED for " + waitTime
                    + " ms before acquiring the resource <<<");
            resource.release("SafetyMonitor");
        }, "SafetyMonitor");

        Thread motionPlanner = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(150);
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

        System.out.println("\n Output finished");
    }
}