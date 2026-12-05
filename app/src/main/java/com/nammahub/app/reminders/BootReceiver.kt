package com.nammahub.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nammahub.app.NammaHubApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Re-arms local reminders after a reboot (alarms do not survive reboots). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        val app = context.applicationContext as NammaHubApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                app.graph.db.reminders().upcoming(now).forEach {
                    ReminderScheduler.schedule(context, it.taskId, it.title, it.at)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
