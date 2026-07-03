package threadsync;
// SharedData.java - holds the shared variables between thread A and thread B
// also contains the semaphores used for synchronisation
import java.util.concurrent.Semaphore;
public class SharedData {
    
    // shared variables that both threads read and write
    public int A1, A2, A3;
    public int B1, B2, B3;
    
    // semaphores for synchronising the execution order
    // funcB2 needs A1 to be done first, so we use a semaphore for that
    public Semaphore semA1Done = new Semaphore(0);
    
    // funcA2 needs B2 to be done first
    public Semaphore semB2Done = new Semaphore(0);
    
    // funcB3 needs A2 to be done first
    public Semaphore semA2Done = new Semaphore(0);
    
    // funcA3 needs B3 to be done first
    public Semaphore semB3Done = new Semaphore(0);
}
