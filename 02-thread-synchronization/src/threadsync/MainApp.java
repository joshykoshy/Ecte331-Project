package threadsync;
// MainApp.java - main class to run and test the synchronised threads
// runs the two threads for many iterations to verify correctness
public class MainApp {
    
    public static void main(String[] args) {
        
        // number of iterations to test - using a high number to verify correctness
        int numIterations = 1000;
        int passCount = 0;
        int failCount = 0;
        
        // expected values calculated mathematically
        // A1 = 500*501/2 = 125250
        // B1 = 250*251/2 = 31375
        // B2 = A1 + 200*201/2 = 125250 + 20100 = 145350
        // A2 = B2 + 300*301/2 = 145350 + 45150 = 190500
        // B3 = A2 + 400*401/2 = 190500 + 80200 = 270700
        // A3 = B3 + 400*401/2 = 270700 + 80200 = 350900
        int expectedA1 = 125250;
        int expectedA2 = 190500;
        int expectedA3 = 350900;
        int expectedB1 = 31375;
        int expectedB2 = 145350;
        int expectedB3 = 270700;
        
        System.out.println("Starting thread synchronisation test...");
        System.out.println("Running " + numIterations + " iterations.\n");
        
        for (int iter = 1; iter <= numIterations; iter++) {
            
            // create fresh shared data for each iteration
            // semaphores get reset this way too
            SharedData sharedData = new SharedData();
            
            // create the two threads
            ThreadA threadA = new ThreadA(sharedData);
            ThreadB threadB = new ThreadB(sharedData);
            
            // start both threads
            threadA.start();
            threadB.start();
            
            // wait for both threads to finish
            try {
                threadA.join();
                threadB.join();
            } catch (InterruptedException e) {
                System.out.println("Main thread interrupted: " + e.getMessage());
            }
            
            // check if all values are correct
            boolean correct = (sharedData.A1 == expectedA1) &&
                              (sharedData.A2 == expectedA2) &&
                              (sharedData.A3 == expectedA3) &&
                              (sharedData.B1 == expectedB1) &&
                              (sharedData.B2 == expectedB2) &&
                              (sharedData.B3 == expectedB3);
            
            if (correct) {
                passCount++;
            } else {
                failCount++;
                // print details for failed iteration
                System.out.println("FAIL at iteration " + iter + ":");
                System.out.println("  A1=" + sharedData.A1 + " (expected " + expectedA1 + ")");
                System.out.println("  A2=" + sharedData.A2 + " (expected " + expectedA2 + ")");
                System.out.println("  A3=" + sharedData.A3 + " (expected " + expectedA3 + ")");
                System.out.println("  B1=" + sharedData.B1 + " (expected " + expectedB1 + ")");
                System.out.println("  B2=" + sharedData.B2 + " (expected " + expectedB2 + ")");
                System.out.println("  B3=" + sharedData.B3 + " (expected " + expectedB3 + ")");
            }
        }
        
        // print final results
        System.out.println("\n--- Test Results ---");
        System.out.println("Total iterations: " + numIterations);
        System.out.println("Passed: " + passCount);
        System.out.println("Failed: " + failCount);
        
        if (failCount == 0) {
            System.out.println("All iterations produced correct results!");
            System.out.println("\nFinal values from last run:");
            System.out.println("  A1 = 125250");
            System.out.println("  A2 = 190500");
            System.out.println("  A3 = 350900");
            System.out.println("  B1 = 31375");
            System.out.println("  B2 = 145350");
            System.out.println("  B3 = 270700");
        } else {
            System.out.println("Some iterations failed - synchronisation issue detected!");
        }
    }
}