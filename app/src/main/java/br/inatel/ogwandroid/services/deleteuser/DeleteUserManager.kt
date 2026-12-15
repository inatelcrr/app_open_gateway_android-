package br.inatel.ogwandroid.services.deleteuser

import android.util.Log
import br.inatel.ogwandroid.services.network.deleteuser.DeleteUserApiService
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "DeleteUserManager"

sealed interface DeleteUserResult {
    data object UserDeletionCompleted : DeleteUserResult
    data object UserDeletionNotAllowed : DeleteUserResult
    data object UserDeletionFailed : DeleteUserResult
}

@Singleton
class DeleteUserManager @Inject constructor(
    private val deleteUserApiService: DeleteUserApiService
) {
    suspend fun deleteUser(): DeleteUserResult {
        return try {
            val response = deleteUserApiService.retrofitService.deleteUser()
            if (response.isSuccessful) return DeleteUserResult.UserDeletionCompleted
            if (response.code() in 400..499) return DeleteUserResult.UserDeletionNotAllowed
            DeleteUserResult.UserDeletionFailed
        } catch (e: Exception) {
            Log.e(TAG, "deleteUser failed", e)
            DeleteUserResult.UserDeletionFailed
        }
    }
}