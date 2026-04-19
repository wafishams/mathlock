package com.mathlock.kids

import android.app.Application

class MathLockApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppPrefs.init(this)
    }
}
