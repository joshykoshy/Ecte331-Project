package threadsync;
// SumHelper.java - utility class for computing sum of integers
// this class provides a static method to calculate sum from 0 to n
public class SumHelper {
    
    // method to calculate sum of integers from 0 to n using a loop
    public static int computeSum(int n) {
        int total = 0;
        for (int i = 0; i <= n; i++) {
            total += i;
        }
        return total;
    }
}
