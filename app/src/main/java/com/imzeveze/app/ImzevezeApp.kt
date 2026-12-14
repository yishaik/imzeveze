package com.imzeveze.app

import android.app.Application
import com.imzeveze.app.engine.NotificationHelper
import com.imzeveze.app.engine.TriggerManagers

class ImzevezeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        TriggerManagers.scheduleWeatherWorker(this)
        TriggerManagers.registerDrivingUpdates(this)
    }
}
