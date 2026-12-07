package com.gusak.lab.radarnebo.widget

import android.app.job.JobScheduler
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.ParcelFileDescriptor
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TargetsWidgetTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val host = AppWidgetHost(context, HOST_ID)
    private val jobs = context.getSystemService(JobScheduler::class.java)

    @Before
    fun putAWidgetOnTheHomeScreen() {
        shell("appwidget grantbind --package ${context.packageName}")
        val provider = ComponentName(context, TargetsWidget::class.java)
        val bound = AppWidgetManager.getInstance(context).bindAppWidgetIdIfAllowed(host.allocateAppWidgetId(), provider)
        assertTrue("The widget should bind", bound)
    }

    @After
    fun removeIt() {
        host.deleteHost()
        jobs.cancel(WidgetRefreshJob.JOB_ID)
        shell("appwidget revokebind --package ${context.packageName}")
    }

    @Test
    fun aRefreshHandsTheFetchToAJob() {
        jobs.cancel(WidgetRefreshJob.JOB_ID)
        // Called directly, there is no broadcast to hold open: the receiver must leave the fetch to the job.
        TargetsWidget().onReceive(context, TargetsWidget.refreshIntent(context))
        assertNotNull("A refresh job should be scheduled", jobs.getPendingJob(WidgetRefreshJob.JOB_ID))
    }

    private fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    private companion object {
        const val HOST_ID = 0x52_4E_54
    }
}
