package cz.petstore2025.communication

import cz.petstore2025.model.Pet
import retrofit2.Response
import retrofit2.http.Path
import retrofit2.http.Query

interface IPetsRemoteRepository : IBaseRemoteRepository {

    suspend fun findByStatus(status: String): CommunicationResult<List<Pet>>
    suspend fun findPetById(petId: Long): CommunicationResult<Pet>

    suspend fun loginUser(username: String, password: String): CommunicationResult<String>

    suspend fun deletePet(petId: Long): CommunicationResult<Unit>

    suspend fun addPet(pet: Pet): CommunicationResult<Pet>
}