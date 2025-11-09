package cz.petstore2025.communication

import cz.petstore2025.model.Order
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface StoreAPI {

    // POST /store/order
    @Headers("Content-Type: application/json")
    @POST("store/order")
    suspend fun placeOrder(
        @Body order: Order
    ): Response<Order> // API vracia vytvorenu objednavku
}