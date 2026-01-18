package Timus;

import java.util.Scanner;

public class Task_1925 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int k = sc.nextInt();

        int sumDisplayed = 0;
        int sumEntered = 0;

        for (int i = 0; i < n; i++) {
            int displayed = sc.nextInt();
            int entered = sc.nextInt();

            sumDisplayed += displayed;
            sumEntered += entered;
        }

        int expectedTotal = (sumDisplayed + k) - 2 * (n + 1);

        int alreadyEntered = sumEntered;

        int x = expectedTotal - alreadyEntered;

        if (x >= 0) {
            System.out.println(x);
        } else {
            System.out.println("Big Bang!");
        }

        sc.close();
    }
}
