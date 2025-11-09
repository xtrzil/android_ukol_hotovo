package cz.petstore2025.communication

import cz.petstore2025.model.Pet
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE // PRIDAT IMPORT
import retrofit2.http.GET
import retrofit2.http.Header // PRIDAT IMPORT
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import okhttp3.ResponseBody //PRIDAT IMPORT

interface PetsAPI {

    @Headers("Content-Type: application/json")
    @GET("pet/findByStatus")
    suspend fun findByStatus(
        @Query("status") status: String
    ): Response<List<Pet>>

    @Headers("Content-Type: application/json")
    @GET("pet/{petId}")
    suspend fun findPetById(
        @Path("petId") petId: Long
    ): Response<Pet>

    // ZMENA TADY: Upravime navratovy typ
    @Headers("Content-Type: application/json")
    @GET("user/login")
    suspend fun loginUser(
        @Query("username") username: String,
        @Query("password") password: String
    ): Response<ResponseBody> // <- Z Response<String> na Response<ResponseBody>

    // PRIDAT TUTO METODU
    @Headers("Content-Type: application/json")
    @DELETE("pet/{petId}")
    suspend fun deletePet(
        @Path("petId") petId: Long,
        // Mazani casto vyzaduje api_key, i kdyz ho swagger primo neukazuje jako povinny
        @Header("api_key") apiKey: String = "special-key"
    ): Response<Unit> // Pri smazani nepotrebujeme telo odpovedi

    // PRIDAT TUTO METODU
    @Headers("Content-Type: application/json")
    @POST("pet")
    suspend fun addPet(
        @Body pet: Pet
    ): Response<Pet> // API vraci pridaneho mazlicka
}