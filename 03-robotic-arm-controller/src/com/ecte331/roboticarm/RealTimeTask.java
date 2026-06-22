package com.ecte331.roboticarm;

/**
 * RealTimeTask represents one of the three real-time threads described in
 * the spec (Safety Monitor, Motion Planner, Logger). Rather than writing
 * three near-identical classes, one class is reused with different
 * constructor arguments - keeps things easier to maintain and matches what
 * we covered on thread design in lectures.
 */
public class RealTimeTask implements Runnable {

    private final String name;
    private final int priority;
    private final MotorController controller;
    private final boolean useSynchronization;
    private final int iterations;

    public RealTimeTask(String name, int priority, MotorController controller,
                         boolean useSynchronization, int iterations) {
        this.name = name;
        this.priority = priority;
        this.controller = controller;
        this.useSynchronization = useSynchronization;
        this.iterations = iterations;
    }

    public String getTaskName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public void run() {
        System.out.println("[" + MotorController.timestamp() + "] " + name
                + " thread started (priority=" + priority + ")");

        for (int i = 1; i <= iterations; i++) {
            try {
                if (useSynchronization) {
                    controller.synchronizedAccess(name);
                } else {
                    controller.unsynchronizedAccess(name);
                }

                // small gap so threads don't just hammer the resource back
                // to back - simulates the idea of a task doing other work
                // in between real-time cycles
                Thread.sleep(10);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(name + " was interrupted, stopping.");
                return;
            }
        }

        System.out.println("[" + MotorController.timestamp() + "] " + name
                + " thread finished (" + iterations + " cycles complete)");
    }
}