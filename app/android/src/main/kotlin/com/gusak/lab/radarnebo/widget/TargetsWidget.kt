package com.gusak.lab.radarnebo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.gusak.lab.radarnebo.data.SettingsRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.minutes

/**
 * The home screen widget: the targets in the air on a map of Ukraine, and how many there were today, yesterday and
 * this month. It fetches from the server itself, so it stays fresh while the app is closed.
 */
class TargetsWidget : AppWidgetProvider(), KoinComponent {
    private val settings: SettingsRepository by inject()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) refresh(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        refresh(context)
    }

    override fun onDisabled(context: Context) {
        WidgetSchedule.stop(context)
    }

    /** Hands the fetch to [WidgetRefreshJob] and starts the next interval. */
    private fun refresh(context: Context) {
        if (widgetIds(context).isEmpty()) {
            WidgetSchedule.stop(context)
            return
        }
        // Every refresh restarts the alarm, which a reboot or an app update clears.
        WidgetSchedule.start(context, settings.settings.value.widgetRefreshMinutes.minutes)
        WidgetRefreshJob.schedule(context)
    }

    companion object {
        private const val ACTION_REFRESH = "com.gusak.lab.radarnebo.widget.REFRESH"

        internal fun refreshIntent(context: Context): Intent =
            Intent(context, TargetsWidget::class.java).setAction(ACTION_REFRESH)

        /** Refreshes every widget now; does nothing when none is on the home screen. */
        fun refreshNow(context: Context) {
            context.sendBroadcast(refreshIntent(context))
        }

        /**
         * Asks the launcher to pin the widget; false when it can't, and the user has to add it from the widget
         * picker. Also false while the app has no foreground activity.
         */
        fun requestPin(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            return try {
                manager.requestPinAppWidget(ComponentName(context, TargetsWidget::class.java), null, null)
            } catch (_: IllegalStateException) {
                // The system refuses a pin unless the app is in the foreground. An activity's onCreate can run before
                // it counts as foreground, as when it starts behind the lock screen.
                false
            }
        }

        internal fun widgetIds(context: Context): IntArray =
            AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, TargetsWidget::class.java))
    }
}
