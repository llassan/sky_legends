package com.skylegends.game.utils

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter

/** Shared colour helpers for re-tinting art on repeat passes through the campaign. */
object ColorFx {
    /** Luminance-preserving hue rotation (standard RGB hue-rotate matrix). */
    fun hueRotation(degrees: Float): ColorMatrix {
        val r = Math.toRadians(degrees.toDouble())
        val c = kotlin.math.cos(r).toFloat(); val s = kotlin.math.sin(r).toFloat()
        val lr = 0.213f; val lg = 0.715f; val lb = 0.072f
        return ColorMatrix(floatArrayOf(
            lr + c * (1 - lr) + s * -lr, lg + c * -lg + s * -lg, lb + c * -lb + s * (1 - lb), 0f, 0f,
            lr + c * -lr + s * 0.143f, lg + c * (1 - lg) + s * 0.140f, lb + c * -lb + s * -0.283f, 0f, 0f,
            lr + c * -lr + s * -(1 - lr), lg + c * -lg + s * lg, lb + c * (1 - lb) + s * lb, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
    }

    fun hueFilter(degrees: Float): ColorMatrixColorFilter? =
        if (degrees % 360f == 0f) null else ColorMatrixColorFilter(hueRotation(degrees))
}
