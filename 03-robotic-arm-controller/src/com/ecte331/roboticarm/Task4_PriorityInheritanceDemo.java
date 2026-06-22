package com.ecte331.roboticarm;

import java.util.concurrent.CountDownLatch;

/**
 * Task 4: Priority Inheritance Protocol
 *
 * Same three-thread scenario as Task 3 but now using PriorityInheritanceResource
 * In Task 3, Logger was explicitly made to wait for MotionPlanner to finish
 * before releasing the resource - this was a controlled simulation of the
 * effect that an unmanaged medium-priority thread would have on an
 * unboosted low-priority holder. In this task, that artificial wait has
 * been REMOVED, because with priority inheritance now applied, Logger is
 * no longer the lowest-priority thread while SafetyMonitor is waiting on
 * it - it has (at least conceptually, and via a real setPriority() call)
 * inherited SafetyMonitor's priority, and should not be starved by
 * MotionPlanner in the first place.
 *
 * The measurable result: SafetyMonitor's blocked wait time in this run
 * should be roughly Logger's own critical section time only (~800ms),
 * rather than Task 3's inflated wait time (~2650ms), demonstrating that
 * priority inheritance removes the unbounded delay caused by the
 * medium-priority thread.
 */
public class Task4_PriorityInheritanceDemo {

    private static final int LOGGER_INITIAL_WORK_MS = 500;
    private static final int LOGGER_FINAL_WORK_MS = 300;
    private static final int MOTION_PLANNER_WORK_MS = 2000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println(" Priority Inheritance Protocol\n");
        System.out.println("Same scenario as Task 3: Logger (LOW) holds the resource, SafetyMonitor");
        System.out.println("(HIGH) blocks trying to acquire it, MotionPlanner (MEDIUM) runs alongside.");
        System.out.println("This time Logger inherits SafetyMonitor's priority while blocking is");
        System.out.println("occurring, and no longer artificially waits on MotionPlanner.\n");

        PriorityInheritanceResource resource = new PriorityInheritanceResource();
        CountDownLatch loggerHasLock = new CountDownLatch(1);

        Thread logger = new Thread(() -> {
            resource.acquire("Logger", Thread.MIN_PRIORITY);
            loggerHasLock.countDown();

            try {
                System.out.println("[" + MotorController.timestamp()
                        + "] Logger doing initial work (" + LOGGER_INITIAL_WORK_MS + "ms)...");
                Thread.sleep(LOGGER_INITIAL_WORK_MS);

                System.out.println("[" + MotorController.timestamp()
                        + "] Logger doing final work (" + LOGGER_FINAL_WORK_MS + "ms)... "
                        + "no artificial wait for MotionPlanner this time");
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
            resource.acquire("SafetyMonitor", Thread.MAX_PRIORITY);
            long waitTime = System.currentTimeMillis() - waitStart;

            System.out.println(">>> SafetyMonitor was BLOCKED for " + waitTime
                    + " ms before acquiring the resource <<<");
            System.out.println(">>> Compare against Task 3's wait time (~2650ms) - this should be substantially lower. <<<");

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

        System.out.println("\n Output finished.");
    }
}