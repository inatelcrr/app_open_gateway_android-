package br.inatel.ogwandroid.services.network.kycmatch.dto

import kotlinx.serialization.Serializable

@Serializable
data class KycMatchDataValidationApiResponse(
    val content: String,
    val match: Boolean,
    val matchScore: Int,
    val isApproved: Boolean,
    val isChecked: Boolean,
    val isAvailable: Boolean
)

@Serializable
data class KycMatchApiResponse(
    val validatedAt: Long,
    val idDocument: KycMatchDataValidationApiResponse? = null,
    val name: KycMatchDataValidationApiResponse? = null,
    val givenName: KycMatchDataValidationApiResponse? = null,
    val address: KycMatchDataValidationApiResponse? = null,
    val streetName: KycMatchDataValidationApiResponse? = null,
    val streetNumber: KycMatchDataValidationApiResponse? = null,
    val postalCode: KycMatchDataValidationApiResponse? = null,
    val region: KycMatchDataValidationApiResponse? = null,
    val locality: KycMatchDataValidationApiResponse? = null,
    val country: KycMatchDataValidationApiResponse? = null,
    val email: KycMatchDataValidationApiResponse? = null,
    val birthdate: KycMatchDataValidationApiResponse? = null,
    val gender: KycMatchDataValidationApiResponse? = null,
    val houseNumberExtension: KycMatchDataValidationApiResponse? = null,
    val familyName: KycMatchDataValidationApiResponse? = null,
    val nameKanaHankaku: KycMatchDataValidationApiResponse? = null,
    val nameKanaZenkaku: KycMatchDataValidationApiResponse? = null,
    val middleNames: KycMatchDataValidationApiResponse? = null,
    val familyNameAtBirth: KycMatchDataValidationApiResponse? = null
)