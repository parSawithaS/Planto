package ir.androidir.todoapp.utils.ext.views

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.planto.util.ext.getColorCompat

fun TextView.setTextColorCompat(color: Int) =
    this.setTextColor(this.context.getColorCompat(color))
