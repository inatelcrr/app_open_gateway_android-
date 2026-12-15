package br.inatel.ogwandroid.services.network.kycmatch.dto

import kotlinx.serialization.Serializable

@Serializable
data class KycMatchApiRequest(
    val transactionId: String,
    val name: String? = null,
    val givenName: String? = null,
    val birthdate: String? = null,
    val idDocument: String? = null,
    val email: String? = null,
    val gender: String? = null,
    val country: String? = null,
    val region: String? = null,
    val locality: String? = null,
    val postalCode: String? = null,
    val streetName: String? = null,
    val streetNumber: String? = null,
    val houseNumberExtension: String? = null,
    val address: String? = null,
    val familyNameAtBirth: String? = null,
    val familyName: String? = null,
    val middleNames: String? = null,
    val nameKanaZenkaku: String? = null,
    val nameKanaHankaku: String? = null
)