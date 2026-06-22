package com.ecte331.roboticarm;

/**
 * Task 2: Synchronization
 *
 * Now using the SYNCHRONIZED access method on MotorController.
 * One thread fully finishes before the next one starts.
 */
public class Task2_SynchronizedDemo {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Synchronized Access with mutual exclusion \n");

        MotorController motor = new MotorController();

        RealTimeTask safetyMonitorTask = new RealTimeTask(
                "SafetyMonitor", Thread.MAX_PRIORITY, motor, true, 5);
        RealTimeTask motionPlannerTask = new RealTimeTask(
                "MotionPlanner", Thread.NORM_PRIORITY, motor, true, 5);
        RealTimeTask loggerTask = new RealTimeTask(
                "Logger", Thread.MIN_PRIORITY, motor, true, 5);

        Thread safetyMonitor = new Thread(safetyMonitorTask, "SafetyMonitor");
        Thread motionPlanner = new Thread(motionPlannerTask, "MotionPlanner");
        Thread logger = new Thread(loggerTask, "Logger");

        safetyMonitor.setPriority(safetyMonitorTask.getPriority());
        motionPlanner.setPriority(motionPlannerTask.getPriority());
        logger.setPriority(loggerTask.getPriority());

        safetyMonitor.start();
        motionPlanner.start();
        logger.start();

        safetyMonitor.join();
        motionPlanner.join();
        logger.join();

        System.out.println("\n Output finished.");
    }
}