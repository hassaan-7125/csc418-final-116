package pk.edu.comsats.csc418;

public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    /** Personal formula for N = 116: score(x) = x * K + C. */
    public long score(int x) {
        final int k = 10; // (116 mod 9) + 2
        final int c = 12; // 116 mod 13
        return (long) x * k + c; // long, so large x cannot overflow
    }
}
