package com.retain.word

import android.app.Application

class RetainWordApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        container.shutdown()
        super.onTerminate()
    }
}
