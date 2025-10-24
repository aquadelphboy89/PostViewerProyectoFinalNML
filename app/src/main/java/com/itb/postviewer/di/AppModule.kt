package com.itb.postviewer.di

import com.itb.postviewer.viewmodels.DetailPostViewModel
import com.itb.postviewer.viewmodels.PostViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


 //Módulo de Koin para la capa de Presentación (UI).
 //Provee las instancias de los ViewModels.

val appModule = module {
    // ViewModel para la lista de posts.
    // Koin inyectará los UseCases que este ViewModel necesita.
    viewModel { PostViewModel(get(), get()) }

    // ViewModel para el detalle, que necesita un ID de post.
    viewModel { (postId: Int) -> DetailPostViewModel(postId, get(), get()) }
}
