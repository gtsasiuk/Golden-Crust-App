package com.goldencrust.app.presentation.menu

import kotlin.math.roundToLong

fun formatPrice(price: Double): String {
    val cents = (price * 100).roundToLong()
    val frac = (cents % 100).toString().padStart(2, '0')
    return "${cents / 100}.$frac ₴"
}