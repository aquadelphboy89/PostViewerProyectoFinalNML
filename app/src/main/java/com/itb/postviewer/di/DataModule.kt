package com.itb.postviewer.di

import com.itb.postviewer.data.model.PostDatabase
import com.itb.postviewer.network.PostAPIService
import com.itb.postviewer.repository.PostRepository
import com.itb.postviewer.repository.PostRepositoryImpl
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val dataModule = module {
    // Provee la instancia de la base de datos y el DAO
    single { PostDatabase.getInstance(androidApplication()).postDao() }

    // Provee la instancia del servicio de la API
    single { PostAPIService.create() }

    // Provee la implementación del Repositorio. Koin inyectará el DAO y la API automáticamente.
    single<PostRepository> { PostRepositoryImpl(get(), get()) }
}
