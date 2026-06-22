package com.ecte331.roboticarm;

/**
 * Task 1: Basic Multi-threaded Implementation
 *
 * In order to test the no synchronized method, we can set it to create the three real-time threads (Safety Monitor = high priority,
 * Motion Planner = medium priority, Logger = low priority) and have them
 * repeatedly access the shared MotorController.
 *
 * Deliberately uses the UNSYNCHRONIZED access method here so the race
 * condition warning in MotorController can actually fire.
 */
public class Task1_BasicDemo {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Basic multi-threaded implementation with no synchronization \n");

        MotorController motor = new MotorController();

        RealTimeTask safetyMonitorTask = new RealTimeTask(
                "SafetyMonitor", Thread.MAX_PRIORITY, motor, false, 5);
        RealTimeTask motionPlannerTask = new RealTimeTask(
                "MotionPlanner", Thread.NORM_PRIORITY, motor, false, 5);
        RealTimeTask loggerTask = new RealTimeTask(
                "Logger", Thread.MIN_PRIORITY, motor, false, 5);

        Thread safetyMonitor = new Thread(safetyMonitorTask, "SafetyMonitor");
        Thread motionPlanner = new Thread(motionPlannerTask, "MotionPlanner");
        Thread logger = new Thread(loggerTask, "Logger");

        // Note: Because I am using a standard JVM rather than JamaicaVM, setPriority() 
        // acts only as a scheduling hint to the host OS. I have included it here 
        // to strictly follow the assignment requirements, while recognizing that 
        // it does not provide the hard real-time guarantees of a dedicated 
        // RTOS/JVM environment.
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