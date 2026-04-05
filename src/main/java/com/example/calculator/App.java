package com.example.calculator;

public class App {

    public static void main(String[] args) {
        Calculator calc = new Calculator();

        System.out.println("=== Calculator ===");

        double[][] examples = {
            {10, 3},
            {7, 2.5},
            {100, 0.5},
        };

        String[] operators = {"+", "-", "*", "/"};

        for (double[] pair : examples) {
            double a = pair[0];
            double b = pair[1];
            for (String op : operators) {
                double result = calc.calculate(a, op, b);
                System.out.printf("  %.1f %s %.1f = %.2f%n", a, op, b, result);
            }
            System.out.println();
        }

        System.out.println("--- ゼロ除算のテスト ---");
        try {
            calc.calculate(10, "/", 0);
        } catch (ArithmeticException e) {
            System.out.println("  例外: " + e.getMessage());
        }
    }
}
