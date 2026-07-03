package threadsync;
//ThreadA.java - implements the first cooperating thread
//executes FuncA1, FuncA2, FuncA3 in order with proper synchronisation
public class ThreadA extends Thread {
 
 private SharedData data;
 
 // constructor takes the shared data object
 public ThreadA(SharedData data) {
     this.data = data;
 }
 
 @Override
 public void run() {
     try {
         // --- FuncA1 ---
         // A1 = sum of i from 0 to 500
         data.A1 = SumHelper.computeSum(500);
         // signal that A1 is done so threadB can proceed with FuncB2
         data.semA1Done.release();
         
         // --- FuncA2 ---
         // need to wait for B2 to be computed first
         data.semB2Done.acquire();
         // A2 = B2 + sum of i from 0 to 300
         data.A2 = data.B2 + SumHelper.computeSum(300);
         // signal that A2 is done so threadB can do FuncB3
         data.semA2Done.release();
         
         // --- FuncA3 ---
         // need to wait for B3 to be ready
         data.semB3Done.acquire();
         // A3 = B3 + sum of i from 0 to 400
         data.A3 = data.B3 + SumHelper.computeSum(400);
         
     } catch (InterruptedException e) {
         System.out.println("ThreadA was interrupted: " + e.getMessage());
     }
 }
}
