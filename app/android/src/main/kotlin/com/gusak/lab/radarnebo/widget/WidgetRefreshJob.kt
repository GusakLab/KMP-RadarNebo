package com.gusak.lab.radarnebo.widget

import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.SizeF
import android.widget.RemoteViews
import com.gusak.lab.radarnebo.MainActivity
import com.gusak.lab.radarnebo.R
import com.gusak.lab.radarnebo.domain.usecase.LoadTargetsSummaryUseCase
import com.gusak.lab.radarnebo.domain.usecase.TargetsSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Fetches the widget's data and shows it. The fetch runs in a job rather than in [TargetsWidget]'s broadcast: a
 * broadcast held open with `goAsync` for a network call ran into ANRs, and some phones (vivo) finish such a broadcast
 * themselves, so finishing it again crashed the app.
 */
class WidgetRefreshJob : JobService(), KoinComponent {
    private val loadSummary: LoadTargetsSummaryUseCase by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** A failed fetch leaves the widget as it was. */
    override fun onStartJob(params: JobParameters): Boolean {
        scope.launch {
            loadSummary()?.let { show(this@WidgetRefreshJob, it) }
            jobFinished(params, false)
        }
        return true
    }

    /** No retry: the next alarm refreshes again. */
    override fun onStopJob(params: JobParameters): Boolean {
        scope.coroutineContext.cancelChildren()
        return false
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    /** Shows [summary] in both layouts; the launcher picks one for each widget's size, and again on a resize. */
    private fun show(context: Context, summary: TargetsSummary) {
        val map = WidgetMap.draw(summary.targets, summary.alertedOblasts)
        val sized = mapOf(
            COMPACT_SIZE to filled(context, R.layout.widget_targets_compact, summary, map),
            FULL_SIZE to filled(context, R.layout.widget_targets, summary, map),
        )
        AppWidgetManager.getInstance(context).updateAppWidget(TargetsWidget.widgetIds(context), RemoteViews(sized))
    }

    /** [layout] with [summary]'s data; both layouts use the same view ids. */
    private fun filled(context: Context, layout: Int, summary: TargetsSummary, map: Bitmap): RemoteViews {
        val views = RemoteViews(context.packageName, layout)
        views.setImageViewBitmap(R.id.widget_map, map)
        views.setTextViewText(R.id.widget_active, summary.targets.size.toString())
        val noValue = context.getString(R.string.widget_no_value)
        views.setTextViewText(R.id.widget_today, summary.stats?.today?.toString() ?: noValue)
        views.setTextViewText(R.id.widget_yesterday, summary.stats?.yesterday?.toString() ?: noValue)
        views.setTextViewText(R.id.widget_month, summary.stats?.thisMonth?.toString() ?: noValue)
        // The chronometer counts up from now by itself, so the age stays right between refreshes.
        views.setChronometer(
            R.id.widget_updated,
            SystemClock.elapsedRealtime(),
            context.getString(R.string.widget_updated),
            true,
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_root, openApp)
        return views
    }

    companion object {
        // Any id no other job of the app uses.
        internal const val JOB_ID = 0x52_4E_57_31

        // In dp. The full layout needs room for its header and row of stats under the map; smaller, the stats move
        // over the map's top left corner.
        private val COMPACT_SIZE = SizeF(110f, 80f)
        private val FULL_SIZE = SizeF(250f, 180f)

        /** Refreshes the widget once the network is up; replaces a refresh still waiting or running. */
        internal fun schedule(context: Context) {
            val job = JobInfo.Builder(JOB_ID, ComponentName(context, WidgetRefreshJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .build()
            context.getSystemService(JobScheduler::class.java).schedule(job)
        }
    }
}
