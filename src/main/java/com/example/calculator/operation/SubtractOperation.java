package com.example.calculator.operation;

public class SubtractOperation implements Operation {

    @Override
    public double apply(double a, double b) {
        return a - b;
    }

    @Override
    public String getSymbol() {
        return "-";
    }
}
