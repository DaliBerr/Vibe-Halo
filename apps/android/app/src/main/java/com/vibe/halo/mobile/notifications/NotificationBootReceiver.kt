package com.vibe.halo.mobile.notifications

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import java.util.concurrent.Executor

class NotificationBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED || !isEnabled(context)) return

        val queued = TokenMaintenance.enqueueAfterBoot(context).result
        val pending = goAsync()
        queued.addListener({ pending.finish() }, Executor { it.run() })
    }

    companion object {
        private fun component(context: Context) = ComponentName(context, NotificationBootReceiver::class.java)

        fun isEnabled(context: Context): Boolean =
            context.packageManager.getComponentEnabledSetting(component(context)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED

        fun setEnabled(context: Context, enabled: Boolean) {
            context.packageManager.setComponentEnabledSetting(
                component(context),
                if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                PackageManager.DONT_KILL_APP
            )
            if (!enabled) TokenMaintenance.cancelAfterBoot(context)
        }
    }
}
