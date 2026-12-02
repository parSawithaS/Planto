package com.planto.util.ect

import android.widget.ImageView
import com.planto.R
import com.planto.util.ext.getDrawableCompat

fun setStarStatus(checked: Boolean,imgStar: ImageView) {
    val context = imgStar.context
    imgStar.setImageDrawable(
        if (checked)
            context.getDrawableCompat(R.drawable.ic_filled_star)
        else
            context.getDrawableCompat(R.drawable.ic_empty_star)
    )
}