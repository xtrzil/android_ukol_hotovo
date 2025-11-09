package cz.petstore2025.communication

import cz.petstore2025.model.Order
import javax.inject.Inject

// Implementacia Store repozitara
class StoreRemoteRepositoryImpl @Inject constructor(
    private val api: StoreAPI
) : IStoreRemoteRepository {

    override suspend fun placeOrder(order: Order): CommunicationResult<Order> {
        return processResponse {
            api.placeOrder(order)
        }
    }
}