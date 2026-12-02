package com.planto.util.ext

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat

fun Context.getDrawableCompat(id: Int): Drawable? = ContextCompat.getDrawable(this, id)
fun Context.getColorCompat(id: Int): Int = ContextCompat.getColor(this, id)