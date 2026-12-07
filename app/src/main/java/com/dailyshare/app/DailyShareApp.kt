package com.dailyshare.app

import android.app.Application
import com.dailyshare.app.core.hardware.notifications.data.ReminderNotifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DailyShareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.createChannels(this)
    }
}
