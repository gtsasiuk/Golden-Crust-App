package com.goldencrust.app.presentation.navigation

import androidx.navigation3.runtime.NavKey

fun MutableList<NavKey>.replaceAllWith(route: NavKey) {
    add(route)
    while (size > 1) removeAt(0)
}