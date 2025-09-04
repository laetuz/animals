package id.neotica.model

import kotlinx.serialization.Serializable

@Serializable
data class Animals(
    val id: String,
    val name: String
)
