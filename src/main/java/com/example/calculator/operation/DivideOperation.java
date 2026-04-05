package com.example.calculator.operation;

public class DivideOperation implements Operation {

    @Override
    public double apply(double a, double b) {
        if (b == 0) {
            throw new ArithmeticException("0で割ることはできません");
        }
        return a / b;
    }

    @Override
    public String getSymbol() {
        return "/";
    }
}
