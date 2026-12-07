package com.goldencrust.app.presentation.menu

import kotlin.test.Test
import kotlin.test.assertEquals

class PriceFormatTest {
    @Test
    fun wholePriceGetsTwoDecimals() {
        assertEquals("199.00 ₴", formatPrice(199.0))
    }

    @Test
    fun singleDecimalIsPaddedToTwo() {
        assertEquals("0.50 ₴", formatPrice(0.5))
        assertEquals("49.90 ₴", formatPrice(49.9))
    }

    @Test
    fun smallCentsKeepLeadingZero() {
        assertEquals("0.05 ₴", formatPrice(0.05))
    }

    @Test
    fun zeroPrice() {
        assertEquals("0.00 ₴", formatPrice(0.0))
    }

    @Test
    fun roundsToNearestCent() {
        assertEquals("20.00 ₴", formatPrice(19.999))
    }

    @Test
    fun noThousandsSeparator() {
        assertEquals("1234.50 ₴", formatPrice(1234.5))
    }
}