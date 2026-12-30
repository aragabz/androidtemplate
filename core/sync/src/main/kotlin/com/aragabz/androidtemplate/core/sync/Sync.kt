package com.aragabz.androidtemplate.core.sync

import com.aragabz.androidtemplate.core.sync.manager.SyncManager

/**
 * Entry point for initializing background synchronization. The template does not call it, since `SyncWorker`
 * has nothing to sync yet: call it from `MainApplication.onCreate` once it does, so a periodic job never wakes
 * the device for no work.
 */
object Sync {
    /**
     * Initializes the periodic synchronization task.
     */
    fun initialize(syncManager: SyncManager) {
        syncManager.schedulePeriodicSync()
    }
}
