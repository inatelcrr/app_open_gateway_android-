package br.inatel.ogwandroid.ui.profile

import androidx.lifecycle.ViewModel
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.authentication.SignOutResult
import br.inatel.ogwandroid.services.deleteuser.DeleteUserManager
import br.inatel.ogwandroid.services.deleteuser.DeleteUserResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val deleteUserManager: DeleteUserManager
) : ViewModel() {

    suspend fun signOut(): SignOutResult {
        val result = withContext(Dispatchers.IO) {
            authenticationManager.signOut()
        }
        return result
    }

    suspend fun deleteUser(): DeleteUserResult {
        return withContext(Dispatchers.IO) {
            deleteUserManager.deleteUser()
        }
    }
}