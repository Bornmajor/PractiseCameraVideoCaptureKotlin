package com.majasociet.practisecameravideocapturekotlin.ui.utils

import android.content.Context
import android.widget.Toast

// Step 1: Small helper to centralize Toast behavior across screens.
object ToastUtils {
    fun show(context: Context, message: String, isLong: Boolean = false) {
        Toast.makeText(
            context,
            message,
            if (isLong) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        ).show()
    }
}

// Usage in Compose:
// val context = LocalContext.current
// ToastUtils.show(context, "Login Successful!")