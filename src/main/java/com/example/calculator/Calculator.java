package com.example.calculator;

import com.example.calculator.operation.*;

import java.util.HashMap;
import java.util.Map;

public class Calculator {

    private final Map<String, Operation> operations = new HashMap<>();

    public Calculator() {
        register(new AddOperation());
        register(new SubtractOperation());
        register(new MultiplyOperation());
        register(new DivideOperation());
    }

    private void register(Operation operation) {
        operations.put(operation.getSymbol(), operation);
    }

    public double calculate(double a, String operator, double b) {
        Operation operation = operations.get(operator);
        if (operation == null) {
            throw new IllegalArgumentException("未対応の演算子: " + operator);
        }
        return operation.apply(a, b);
    }
}
