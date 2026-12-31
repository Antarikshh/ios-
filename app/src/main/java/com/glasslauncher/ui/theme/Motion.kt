package com.glasslauncher.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/** One spring for the whole launcher. */
object Motion {
    const val DAMPING = 0.78f
    const val STIFFNESS = 380f

    fun <T> spec(threshold: T? = null): SpringSpec<T> = spring(DAMPING, STIFFNESS, threshold)
}
