package com.aragabz.androidtemplate.core.sync.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aragabz.androidtemplate.core.common.error.runSuspendCatching
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * Worker for background synchronization. It has no work yet and is not scheduled (see
 * [Sync][com.aragabz.androidtemplate.core.sync.Sync]): inject the repositories to refresh, call them in
 * [doWork], then schedule it.
 *
 * Periodic sync runs only on unmetered networks with battery and storage not low; user-initiated sync
 * also allows mobile data (see SyncConstraints).
 */
@HiltWorker
class SyncWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result =
            runSuspendCatching {
                // Refresh each feature's data here, e.g. articlesRepository.sync().
            }.fold(
                onSuccess = { Result.success() },
                onFailure = { e ->
                    Timber.e(e, "SyncWorker: synchronization failed")
                    Result.retry()
                },
            )

        companion object {
            const val WORK_NAME = "SyncWorker"
        }
    }
