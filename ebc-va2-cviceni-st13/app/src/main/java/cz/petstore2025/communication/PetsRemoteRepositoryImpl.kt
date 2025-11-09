package cz.petstore2025.communication

import cz.petstore2025.model.Pet
import retrofit2.Response
import java.net.UnknownHostException
import javax.inject.Inject
import java.io.InterruptedIOException // PRIDAT IMPORT
import java.net.SocketTimeoutException // PRIDAT IMPORT

class PetsRemoteRepositoryImpl @Inject constructor(
    private val api: PetsAPI): IPetsRemoteRepository {


        override suspend fun findByStatus(status: String): CommunicationResult<List<Pet>> {
            return processResponse {
                api.findByStatus(status)
            }
        }

        override suspend fun findPetById(petId: Long): CommunicationResult<Pet> {
            return processResponse {
                api.findPetById(petId = petId)
            }
        }
    // ZMENA TADY: Prepíšeme `loginUser` aby správně parsoval String
    override suspend fun loginUser(username: String, password: String): CommunicationResult<String> {
        // Manuálně implementujeme logiku z processResponse, protoze potrebujeme
        // specialni zachazeni s ResponseBody -> String
        try {
            val call = api.loginUser(username, password)
            if (call.isSuccessful) {
                // Telo muze byt null, i kdyz je 200 OK
                val responseBody = call.body()
                if (responseBody != null) {
                    // Prevedeme telo na String
                    return CommunicationResult.Success(responseBody.string())
                } else {
                    // Server vratil 200 OK, ale bez tela.
                    // Pro login to muzeme povazovat za uspech s prazdnym stringem.
                    return CommunicationResult.Success("")
                }
            } else {
                // Server vratil chybu (404, 500, atd.)
                return CommunicationResult.Error(
                    CommunicationError(
                        code = call.code(),
                        message = call.errorBody()?.string() ?: "Unknown error"
                    )
                )
            }
        } catch (unknownHostException: UnknownHostException) {
            return CommunicationResult.ConnectionError()
        } catch (socketEx: SocketTimeoutException) {
            return CommunicationResult.ConnectionError()
        } catch (interruptedEx: InterruptedIOException) {
            return CommunicationResult.ConnectionError()
        } catch (exception: Exception) {
            // Ta puvodni chyba (Moshi exception) by skoncila tady.
            // Ted by se to uz diat nemelo, ale nechavame pro jistotu.
            return CommunicationResult.Exception(exception)
        }
    }
    // PRIDAT TUTO METODU
    override suspend fun deletePet(petId: Long): CommunicationResult<Unit> {
        return processResponse {
            api.deletePet(petId = petId)
        }
    }
    // PRIDAT TUTO METODU
    override suspend fun addPet(pet: Pet): CommunicationResult<Pet> {
        return processResponse {
            api.addPet(pet)
        }
    }


}