package com.payhook.app

import android.app.Application
import com.payhook.app.data.local.PayHookDatabase

class PayHookApp : Application() {

    val database: PayHookDatabase by lazy {
        PayHookDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: PayHookApp
            private set
    }
}
