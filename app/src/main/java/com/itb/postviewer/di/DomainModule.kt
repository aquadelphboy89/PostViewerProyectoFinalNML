package com.itb.postviewer.di

import com.itb.postviewer.domain.usecase.GetPostByIdUseCase
import com.itb.postviewer.domain.usecase.GetPostsUseCase
import com.itb.postviewer.domain.usecase.RefreshPostByIdUseCase
import com.itb.postviewer.domain.usecase.RefreshPostsUseCase
import org.koin.dsl.module


//Módulo de Koin para la capa de Dominio.
//Provee las instancias de los Casos de Uso (Use Cases).

val domainModule = module {
    // Usamos factory porque los casos de uso no tienen estado y pueden ser recreados cada vez que se necesitan.
    factory { GetPostsUseCase(get()) }
    factory { RefreshPostsUseCase(get()) }
    factory { GetPostByIdUseCase(get()) }
    factory { RefreshPostByIdUseCase(get()) }
}
