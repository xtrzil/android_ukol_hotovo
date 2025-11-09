package cz.petstore2025.communication

import cz.petstore2025.model.Order


interface IStoreRemoteRepository : IBaseRemoteRepository {

    suspend fun placeOrder(order: Order): CommunicationResult<Order>
}