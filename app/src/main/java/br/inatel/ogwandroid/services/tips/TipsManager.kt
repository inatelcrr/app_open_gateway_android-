package br.inatel.ogwandroid.services.tips

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import br.inatel.ogwandroid.workers.FetchOperationsWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TipsManager @Inject constructor(
    private val applicationContext: Context,
) {
    private var _newOperations = MutableStateFlow(0)
    val newOperations: StateFlow<Int> = _newOperations.asStateFlow()

    private var _newSignIn = MutableStateFlow(false)
    val newSignIn: StateFlow<Boolean> = _newSignIn.asStateFlow()

    fun incrementNewOperations(newOperations: Int) {
        if (newOperations < 0) {
            return
        }
        _newOperations.value += newOperations
        scheduleOperationsFetch()
    }

    private fun scheduleOperationsFetch() {
        val workRequest = OneTimeWorkRequestBuilder<FetchOperationsWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "fetch_operations_task",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun clearNewOperations() {
        _newOperations.value = 0
    }

    fun setNewSignIn() {
        _newSignIn.value = true
    }

    fun clearSignIn() {
        _newSignIn.value = false
    }
}