
import java.util.Scanner;

class Solution {

    public boolean isPowerOfTwo(int n) {

        if (n < 1) {
            return false;
        }
        else if (n == 1) {
            return true;
        }
        else {
            while (n % 2 == 0) {
                n = n / 2;
            }

            if (n == 1) {
                return true;
            }
            else {
                return false;
            }
        }
    }
}

public class PowerOfTwo {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Take input from user
        System.out.print("Enter a number: ");
        int n = sc.nextInt();

        // Create object of Solution class
        Solution obj = new Solution();

        // Check power of two
        if (obj.isPowerOfTwo(n)) {
            System.out.println(n + " is a power of 2.");
        }
        else {
            System.out.println(n + " is not a power of 2.");
        }

        sc.close();
    }
}
