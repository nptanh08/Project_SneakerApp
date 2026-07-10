package com.devpro.sneakerapp.core.utils

import android.content.Context
import android.content.Intent
import com.devpro.sneakerapp.feature.main.ui.MainActivity

object AppRouter {
    fun getMainActivityIntent(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }
}
