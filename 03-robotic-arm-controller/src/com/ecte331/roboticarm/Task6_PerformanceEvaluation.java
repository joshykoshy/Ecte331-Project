package com.ecte331.roboticarm;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * Task 6: Performance Evaluation
 *
 * Runs the three scenarios covered in Tasks 3-5 (baseline / no priority
 * management, priority inheritance, priority ceiling) multiple times each,
 * measures SafetyMonitor's waiting time and overall response time on every
 * trial, averages the results, and produces both a numeric summary table
 * (console) and bar chart PNGs (via ChartUtil).
 *
 * Metrics measured, per the spec:
 *   - Waiting time: time from when SafetyMonitor first attempts to acquire
 *     the resource until it actually acquires it.
 *   - Response time: waiting time PLUS the time SafetyMonitor takes to
 *     complete its own critical operation once it has the resource
 *     (a fixed simulated duration, SAFETY_MONITOR_WORK_MS).
 *
 * This class deliberately reuses PriorityManagedResource (Task 3),
 * PriorityInheritanceResource (Task 4), and PriorityCeilingResource
 * (Task 5) rather than reimplementing their logic again, so the same
 * tested protocol behaviour is what gets measured here.
 */
public class Task6_PerformanceEvaluation {

    private static final int TRIALS_PER_SCENARIO = 5;

    private static final int LOGGER_INITIAL_WORK_MS = 500;
    private static final int LOGGER_FINAL_WORK_MS = 300;
    private static final int MOTION_PLANNER_WORK_MS = 2000;
    private static final int SAFETY_MONITOR_WORK_MS = 100;

    /** Simple holder for one trial's measured timings. */
    static class TrialResult {
        final double waitTimeMs;
        final double responseTimeMs;

        TrialResult(double waitTimeMs, double responseTimeMs) {
            this.waitTimeMs = waitTimeMs;
            this.responseTimeMs = responseTimeMs;
        }
    }

    public static void main(String[] args) throws Exception {

        System.out.println("=== TASK 6: Performance Evaluation ===\n");
        System.out.println("Running " + TRIALS_PER_SCENARIO + " trials per scenario. This takes a little while - please wait.\n");

        double[] baselineWait = new double[TRIALS_PER_SCENARIO];
        double[] baselineResponse = new double[TRIALS_PER_SCENARIO];
        double[] inheritanceWait = new double[TRIALS_PER_SCENARIO];
        double[] inheritanceResponse = new double[TRIALS_PER_SCENARIO];
        double[] ceilingWait = new double[TRIALS_PER_SCENARIO];
        double[] ceilingResponse = new double[TRIALS_PER_SCENARIO];

        System.out.println("--- Baseline (no priority management) ---");
        for (int i = 0; i < TRIALS_PER_SCENARIO; i++) {
            TrialResult r = runBaselineTrial();
            baselineWait[i] = r.waitTimeMs;
            baselineResponse[i] = r.responseTimeMs;
            System.out.println(">> Trial " + (i + 1) + " result: wait=" + r.waitTimeMs
                    + "ms, response=" + r.responseTimeMs + "ms\n");
        }

        System.out.println("--- Priority Inheritance ---");
        for (int i = 0; i < TRIALS_PER_SCENARIO; i++) {
            TrialResult r = runInheritanceTrial();
            inheritanceWait[i] = r.waitTimeMs;
            inheritanceResponse[i] = r.responseTimeMs;
            System.out.println(">> Trial " + (i + 1) + " result: wait=" + r.waitTimeMs
                    + "ms, response=" + r.responseTimeMs + "ms\n");
        }

        System.out.println("--- Priority Ceiling ---");
        for (int i = 0; i < TRIALS_PER_SCENARIO; i++) {
            TrialResult r = runCeilingTrial();
            ceilingWait[i] = r.waitTimeMs;
            ceilingResponse[i] = r.responseTimeMs;
            System.out.println(">> Trial " + (i + 1) + " result: wait=" + r.waitTimeMs
                    + "ms, response=" + r.responseTimeMs + "ms\n");
        }

        double avgBaselineWait = average(baselineWait);
        double avgBaselineResponse = average(baselineResponse);
        double avgInheritanceWait = average(inheritanceWait);
        double avgInheritanceResponse = average(inheritanceResponse);
        double avgCeilingWait = average(ceilingWait);
        double avgCeilingResponse = average(ceilingResponse);

        System.out.println("=== SUMMARY (averaged over " + TRIALS_PER_SCENARIO + " trials) ===");
        System.out.printf("%-14s %18s %22s%n", "Scenario", "Avg Wait (ms)", "Avg Response (ms)");
        System.out.printf("%-14s %18.1f %22.1f%n", "Baseline", avgBaselineWait, avgBaselineResponse);
        System.out.printf("%-14s %18.1f %22.1f%n", "Inheritance", avgInheritanceWait, avgInheritanceResponse);
        System.out.printf("%-14s %18.1f %22.1f%n", "Ceiling", avgCeilingWait, avgCeilingResponse);

        Map<String, Double> waitData = new LinkedHashMap<>();
        waitData.put("Baseline", avgBaselineWait);
        waitData.put("Inheritance", avgInheritanceWait);
        waitData.put("Ceiling", avgCeilingWait);

        Map<String, Double> responseData = new LinkedHashMap<>();
        responseData.put("Baseline", avgBaselineResponse);
        responseData.put("Inheritance", avgInheritanceResponse);
        responseData.put("Ceiling", avgCeilingResponse);

        ChartUtil.generateBarChart("Average SafetyMonitor Wait Time", "ms", waitData, "charts/wait_time_chart.png");
        ChartUtil.generateBarChart("Average SafetyMonitor Response Time", "ms", responseData, "charts/response_time_chart.png");

        System.out.println("\n=== TASK 6 complete. Charts saved in the 'charts' folder inside the project directory. ===");
    }

    private static double average(double[] values) {
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.length;
    }

    // ---------- BASELINE (no priority management) - reuses Task 3's class ----------
    private static TrialResult runBaselineTrial() throws InterruptedException {
        PriorityManagedResource resource = new PriorityManagedResource();
        CountDownLatch loggerHasLock = new CountDownLatch(1);
        CountDownLatch motionPlannerDone = new CountDownLatch(1);
        long[] waitStart = new long[1];
        long[] waitEnd = new long[1];
        long[] responseEnd = new long[1];

        Thread logger = new Thread(() -> {
            resource.acquire("Logger", Thread.MIN_PRIORITY);
            loggerHasLock.countDown();
            try {
                Thread.sleep(LOGGER_INITIAL_WORK_MS);
                motionPlannerDone.await(); // simulates being preempted by MotionPlanner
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
                waitStart[0] = System.currentTimeMillis();
                resource.acquire("SafetyMonitor", Thread.MAX_PRIORITY);
                waitEnd[0] = System.currentTimeMillis();
                Thread.sleep(SAFETY_MONITOR_WORK_MS);
                responseEnd[0] = System.currentTimeMillis();
                resource.release("SafetyMonitor");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "SafetyMonitor");

        Thread motionPlanner = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(150);
                Thread.sleep(MOTION_PLANNER_WORK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            motionPlannerDone.countDown();
        }, "MotionPlanner");

        startAll(logger, safetyMonitor, motionPlanner);
        joinAll(logger, safetyMonitor, motionPlanner);

        return new TrialResult(waitEnd[0] - waitStart[0], responseEnd[0] - waitStart[0]);
    }

    // ---------- PRIORITY INHERITANCE - reuses Task 4's class ----------
    private static TrialResult runInheritanceTrial() throws InterruptedException {
        PriorityInheritanceResource resource = new PriorityInheritanceResource();
        CountDownLatch loggerHasLock = new CountDownLatch(1);
        long[] waitStart = new long[1];
        long[] waitEnd = new long[1];
        long[] responseEnd = new long[1];

        Thread logger = new Thread(() -> {
            resource.acquire("Logger", Thread.MIN_PRIORITY);
            loggerHasLock.countDown();
            try {
                Thread.sleep(LOGGER_INITIAL_WORK_MS);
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
                waitStart[0] = System.currentTimeMillis();
                resource.acquire("SafetyMonitor", Thread.MAX_PRIORITY);
                waitEnd[0] = System.currentTimeMillis();
                Thread.sleep(SAFETY_MONITOR_WORK_MS);
                responseEnd[0] = System.currentTimeMillis();
                resource.release("SafetyMonitor");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "SafetyMonitor");

        Thread motionPlanner = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(150);
                Thread.sleep(MOTION_PLANNER_WORK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "MotionPlanner");

        startAll(logger, safetyMonitor, motionPlanner);
        joinAll(logger, safetyMonitor, motionPlanner);

        return new TrialResult(waitEnd[0] - waitStart[0], responseEnd[0] - waitStart[0]);
    }

    // ---------- PRIORITY CEILING - reuses Task 5's class ----------
    private static TrialResult runCeilingTrial() throws InterruptedException {
        PriorityCeilingResource resource = new PriorityCeilingResource(Thread.MAX_PRIORITY);
        CountDownLatch loggerHasLock = new CountDownLatch(1);
        long[] waitStart = new long[1];
        long[] waitEnd = new long[1];
        long[] responseEnd = new long[1];

        Thread logger = new Thread(() -> {
            resource.acquire("Logger");
            loggerHasLock.countDown();
            try {
                Thread.sleep(LOGGER_INITIAL_WORK_MS);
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
                waitStart[0] = System.currentTimeMillis();
                resource.acquire("SafetyMonitor");
                waitEnd[0] = System.currentTimeMillis();
                Thread.sleep(SAFETY_MONITOR_WORK_MS);
                responseEnd[0] = System.currentTimeMillis();
                resource.release("SafetyMonitor");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "SafetyMonitor");

        Thread motionPlanner = new Thread(() -> {
            try {
                loggerHasLock.await();
                Thread.sleep(150);
                Thread.sleep(MOTION_PLANNER_WORK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "MotionPlanner");

        startAll(logger, safetyMonitor, motionPlanner);
        joinAll(logger, safetyMonitor, motionPlanner);

        return new TrialResult(waitEnd[0] - waitStart[0], responseEnd[0] - waitStart[0]);
    }

    private static void startAll(Thread logger, Thread safetyMonitor, Thread motionPlanner) {
        safetyMonitor.setPriority(Thread.MAX_PRIORITY);
        motionPlanner.setPriority(Thread.NORM_PRIORITY);
        logger.setPriority(Thread.MIN_PRIORITY);

        logger.start();
        safetyMonitor.start();
        motionPlanner.start();
    }

    private static void joinAll(Thread logger, Thread safetyMonitor, Thread motionPlanner) throws InterruptedException {
        logger.join();
        safetyMonitor.join();
        motionPlanner.join();
    }
}