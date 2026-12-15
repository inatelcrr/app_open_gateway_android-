package br.inatel.ogwandroid.services.authentication

data class UserAuthenticationInfo(
    val isLoggedIn: Boolean = false,
    val phoneNumber: String? = null,
    val userName: String? = null,
)
