package com.itb.postviewer.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.itb.postviewer.viewmodels.DetailPostViewModel
import com.itb.postviewer.viewmodels.PostViewModel
import com.itb.postviewer.views.DetailPostView
import com.itb.postviewer.views.PostView
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

sealed class AppDestination(val route: String){
    object PostList: AppDestination("postlist")

    object PostDetail: AppDestination("postDetail/{postId}"){
        fun createRoute(postId: Int) = "postDetail/$postId"
    }
}

@Composable
fun AppNavHost(
    postViewModel: PostViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier
){
    NavHost(
        navController = navController,
        startDestination = AppDestination.PostList.route,
        modifier = modifier
    ){
        composable(AppDestination.PostList.route){
            PostView(
                viewModel = postViewModel,
                onPostClick = { postId ->
                    navController.navigate(AppDestination.PostDetail.createRoute(postId))
                }
            )
        }

        composable(
            route = AppDestination.PostDetail.route,
            arguments = listOf(navArgument("postId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Obtenemos el postId de la ruta de navegación
            val postId = backStackEntry.arguments?.getInt("postId")

            if (postId != null) {
                val detailViewModel: DetailPostViewModel = koinViewModel(parameters = { parametersOf(postId) })

                DetailPostView(
                    viewModel = detailViewModel,
                    navController = navController
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ){
                    Text(text = "Error: Post ID no encontrado.")
                }
            }
        }
    }
}