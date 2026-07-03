package threadsync;
// ThreadB.java - implements the second cooperating thread
// executes FuncB1, FuncB2, FuncB3 in order with proper synchronisation
public class ThreadB extends Thread {
    
    private SharedData data;
    
    // constructor takes the shared data object
    public ThreadB(SharedData data) {
        this.data = data;
    }
    
    @Override
    public void run() {
        try {
            // --- FuncB1 ---
            // B1 = sum of i from 0 to 250
            data.B1 = SumHelper.computeSum(250);
            
            // --- FuncB2 ---
            // need A1 to be finished before we can compute B2
            data.semA1Done.acquire();
            // B2 = A1 + sum of i from 0 to 200
            data.B2 = data.A1 + SumHelper.computeSum(200);
            // signal that B2 is done so threadA can do FuncA2
            data.semB2Done.release();
            
            // --- FuncB3 ---
            // need A2 to be finished before we can compute B3
            data.semA2Done.acquire();
            // B3 = A2 + sum of i from 0 to 400
            data.B3 = data.A2 + SumHelper.computeSum(400);
            // signal that B3 is done so threadA can do FuncA3
            data.semB3Done.release();
            
        } catch (InterruptedException e) {
            System.out.println("ThreadB was interrupted: " + e.getMessage());
        }
    }
}
