package com.tooearly.alarm

import android.app.Application

class TooEarlyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: TooEarlyApp
            private set
    }
}
