package com.employee.util;

import java.util.Scanner;

public class InputUtil {
    private static final Scanner sc = new Scanner(System.in);
    public static int nextInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) { sc.next(); System.out.print("Enter a number: "); }
        int v = sc.nextInt(); sc.nextLine(); return v;
    }
    public static double nextDouble(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextDouble()) { sc.next(); System.out.print("Enter a number: "); }
        double v = sc.nextDouble(); sc.nextLine(); return v;
    }
    public static String nextLine(String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }
}
