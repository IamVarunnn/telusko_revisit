package com.testing.SpringUnitTesting1.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PriceCalculatorTest {

    private PriceCalculator priceCalculator;

    @BeforeEach
    void setup(){
        priceCalculator = new PriceCalculator();
    }



    @Test
    void shouldApplyDiscountToPrice(){

        // arrange -> Initial Input

        double price = 1000;
        double discount = 20;

        // action -> Action performed

        double actualPrice = priceCalculator.calculatePrice(price, discount);

        // assertion -> Expected output
        assertEquals(800, actualPrice);
//        assertTrue();
//        assertFalse();
//        assertNull();
//        assertThrows()
    }

    @Test
    void shouldRejectDiscountAboveHundred(){

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> priceCalculator.calculatePrice(
                                1000, 120));


        assertEquals("Discount should be withing 0 to 100",
                exception.getMessage());
    }
}
