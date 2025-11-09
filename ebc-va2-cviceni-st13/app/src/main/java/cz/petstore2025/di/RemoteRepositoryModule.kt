package cz.petstore2025.di

import cz.petstore2025.communication.IPetsRemoteRepository
import cz.petstore2025.communication.IStoreRemoteRepository // PRIDAT IMPORT
import cz.petstore2025.communication.PetsAPI
import cz.petstore2025.communication.PetsRemoteRepositoryImpl
import cz.petstore2025.communication.StoreAPI // PRIDAT IMPORT
import cz.petstore2025.communication.StoreRemoteRepositoryImpl // PRIDAT IMPORT
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RemoteRepositoryModule {

    @Provides
    @Singleton
    fun providePetsRemoteRepository(petsAPI: PetsAPI): IPetsRemoteRepository {
        return PetsRemoteRepositoryImpl(petsAPI)
    }

    // PRIDAT TUTO FUNKCIU
    @Provides
    @Singleton
    fun provideStoreRemoteRepository(storeAPI: StoreAPI): IStoreRemoteRepository {
        return StoreRemoteRepositoryImpl(storeAPI)
    }
}