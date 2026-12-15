package br.inatel.ogwandroid.services.network.ridesharing.dto

import kotlinx.serialization.Serializable

@Serializable
data class RideSharingApiDto(
    val id: String,
    val destination: String,
    val origin: String,
    val car: String,
    val driver: String
)
