package br.inatel.ogwandroid.services.network.core.dto

import kotlinx.serialization.Serializable

enum class BlockageType {
    ERROR, NONE, TEMPORARILY, PERMANENT
}

@Serializable
data class ThrottlingApiResponse(
    val message: String,
    val blockageType: BlockageType?
)