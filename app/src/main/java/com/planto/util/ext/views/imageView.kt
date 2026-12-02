package com.planto.util.ext.views

import android.widget.ImageView
import com.planto.util.ext.getColorCompat
import com.planto.util.ext.errorLog

fun ImageView.setColorCompat(id: Int) = try {
    this.setColorFilter(this.context.getColorCompat(id))
} catch (_: Exception) {
    errorLog("Couldn't load the color id : $id")
}

fun ImageView.setImage(id: Int) = try {
    this.setImageResource(id)
} catch (_: Exception) {
    errorLog("Couldn't load the image id : $id")
}
