package com.nammahub.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.nammahub.app.data.AppGraph
import com.nammahub.app.data.db.AppDatabase
import com.nammahub.app.data.prefs.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NammaHubApp : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        graph = AppGraph(
            context = this,
            db = AppDatabase.get(this),
            settings = SettingsStore(this)
        )
        createNotificationChannels()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            graph.seed.ensureSeeded()
            graph.tasks.rescheduleAll()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_REMINDERS, "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }

    companion object {
        const val CHANNEL_REMINDERS = "reminders"
        lateinit var instance: NammaHubApp
            private set
    }
}
