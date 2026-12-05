package com.cloudtune.app.utils

import android.app.Application
import com.cloudtune.app.network.ApiClient

class CloudTuneApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)
    }
}
