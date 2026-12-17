package com.testing.SpringUnitTesting1.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PriceCalculatorTest {

    private PriceCalculator priceCalculator = new PriceCalculator();

    @Test
    void shouldApplyDiscountToPrice(){

        // arrange -> Initial Input

        double price = 1000;
        double discount = 20;

        // action -> Action performed

        double actualPrice = priceCalculator.calculatePrice(price, discount);

        // assertion -> Expected output
        assertEquals(700, actualPrice);
    }
}
