package com.celzero.bravedns

import android.app.Application
import android.content.pm.ApplicationInfo
import com.celzero.bravedns.scheduler.ScheduleManager
import com.celzero.bravedns.scheduler.WorkScheduler
import com.celzero.bravedns.service.ProxyManager
import com.celzero.bravedns.util.GoReportingHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

/**
 * Entry point used by PakShield's Application to boot the embedded Rethink engine.
 * Mirrors RethinkDnsApplication.onCreate() but never touches the host app's
 * crash handler, StrictMode or WorkManager configuration.
 * Safe to call more than once.
 */
object RethinkBridge {
    @Volatile private var started = false

    @JvmStatic
    @Synchronized
    fun init(app: Application) {
        if (started) return
        started = true
        RethinkDnsApplication.DEBUG =
            app.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE ==
                ApplicationInfo.FLAG_DEBUGGABLE

        if (GlobalContext.getOrNull() == null) {
            startKoin {
                if (RethinkDnsApplication.DEBUG) androidLogger()
                androidContext(app)
                koin.loadModules(AppModules)
            }
        }
        val koin = GlobalContext.get()
        val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            GoReportingHandler.initialize(appScope, app)
        } catch (_: Throwable) {
        }
        appScope.launch {
            try {
                koin.get<WorkScheduler>().scheduleAppExitInfoCollectionJob()
                koin.get<ScheduleManager>().scheduleDatabaseRefreshJob()
                koin.get<WorkScheduler>().scheduleDataUsageJob()
                koin.get<WorkScheduler>().schedulePurgeConnectionsLog()
                koin.get<WorkScheduler>().schedulePurgeConsoleLogs()
            } catch (_: Throwable) {
            }
        }
        appScope.launch {
            try { ProxyManager.ensureLoaded() } catch (_: Throwable) {}
        }
    }
}
