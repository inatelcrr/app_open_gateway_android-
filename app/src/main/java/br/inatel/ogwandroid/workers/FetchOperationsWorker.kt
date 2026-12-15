package br.inatel.ogwandroid.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.inatel.ogwandroid.services.operations.OperationsManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class FetchOperationsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val operationsManager: OperationsManager
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val latestOperation = operationsManager.getLatestOpenGatewayOperation()
            val from = (latestOperation?.createdAt ?: 0L) + 1
            operationsManager.fetchOperationsWithLogsAndSave(from)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
