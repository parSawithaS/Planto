package ir.androidir.todoapp.utils.ext.views

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun Toolbar.setHomeButton(block: () -> Unit) {
    navigationIcon = ContextCompat.getDrawable(
        context, androidx.appcompat.R.drawable.abc_ic_ab_back_material
    )
    this.setNavigationOnClickListener { block() }
}

fun Toolbar.applySystemBarsMargin(
    overrideTop: Int? = null,
    overrideBottom: Int? = null,
    overrideLeft: Int? = null,
    overrideRight: Int? = null,
) = ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
    v.setPadding(
        overrideLeft ?: systemBars.left,
        overrideTop ?: systemBars.top,
        overrideRight ?: systemBars.right,
        overrideBottom ?: systemBars.bottom
    )
    insets
}