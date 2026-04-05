package com.example.calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private Calculator calc;

    @BeforeEach
    void setUp() {
        calc = new Calculator();
    }

    @Test
    @DisplayName("足し算: 2 + 3 = 5")
    void testAdd() {
        assertEquals(5.0, calc.calculate(2, "+", 3), 0.001);
    }

    @Test
    @DisplayName("引き算: 10 - 4 = 6")
    void testSubtract() {
        assertEquals(6.0, calc.calculate(10, "-", 4), 0.001);
    }

    @Test
    @DisplayName("掛け算: 3 * 7 = 21")
    void testMultiply() {
        assertEquals(21.0, calc.calculate(3, "*", 7), 0.001);
    }

    @Test
    @DisplayName("割り算: 10 / 4 = 2.5")
    void testDivide() {
        assertEquals(2.5, calc.calculate(10, "/", 4), 0.001);
    }

    @Test
    @DisplayName("未対応の演算子で例外が発生する")
    void testUnsupportedOperator() {
        assertThrows(IllegalArgumentException.class, () -> {
            calc.calculate(1, "%", 2);
        });
    }
}
