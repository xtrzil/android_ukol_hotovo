package cz.petstore2025.model

import java.io.Serializable

// Model pre objednavku podla Swagger API
data class Order(
    val id: Long? = null,
    val petId: Long? = null,
    val quantity: Int? = null,
    val shipDate: String? = null, // Format: "2025-11-07T18:30:00.000Z"
    val status: String? = null, // "placed", "approved", "delivered"
    val complete: Boolean? = null
) : Serializable