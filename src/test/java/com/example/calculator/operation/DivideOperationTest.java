package com.example.calculator.operation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DivideOperationTest {

    private final DivideOperation divide = new DivideOperation();

    @Test
    @DisplayName("通常の除算: 10 / 3")
    void testNormalDivision() {
        assertEquals(3.333, divide.apply(10, 3), 0.001);
    }

    @Test
    @DisplayName("ゼロ除算で ArithmeticException が発生する")
    void testDivideByZero() {
        ArithmeticException ex = assertThrows(ArithmeticException.class, () -> {
            divide.apply(10, 0);
        });
        assertTrue(ex.getMessage().contains("0で割る"));
    }
}
