package com.itb.postviewer.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itb.postviewer.R
import com.itb.postviewer.data.model.Post
import com.itb.postviewer.viewmodels.PostListUiState
import com.itb.postviewer.viewmodels.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostView(
    viewModel: PostViewModel,
    onPostClick: (Int) -> Unit
){
    val uiState by viewModel.uiState.collectAsState()

    Scaffold (
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.list_post)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Red,
                    titleContentColor = Color.White,
                )
            )
        }
    ) { innerPadding ->
        ContentPostView(
            uiState = uiState,
            modifier = Modifier.padding(innerPadding),
            refresh = viewModel::refresh,
            onPostClick = onPostClick
        )
    }
}

@Composable
fun ContentPostView(uiState: PostListUiState, modifier: Modifier, refresh: () -> Unit, onPostClick: (Int) -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Cyan),
        contentAlignment = Alignment.Center
    ) {
        // Comprobamos el estado de la UI
        when (val state = uiState) {
            // Si es Loading, mostramos un CircularProgressIndicator y un texto
            is PostListUiState.Loading -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(text = stringResource(R.string.carga))
                }
            }
            // Si es Success, mostramos la lista de posts
            //Si andamos sin conexion mostramos un mensaje de mostrando contenido sin conexion y
            // mostramos la lista de posts que tenemos en la base de datos
            // En caso contrario:
            // Si no hay posts, mostramos un mensaje indicando que no hay posts
            // Si hay posts, llamamos a la función ContentPostItem para cada uno
            is PostListUiState.Success -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (state.offline) {
                        Text(
                            text = stringResource(R.string.no_conexion),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Yellow)
                                .padding(4.dp),
                            textAlign = TextAlign.Center,
                            color = Color.Black
                        )
                    }

                    val posts = state.posts
                    if (posts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = stringResource(R.string.no_posts))
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(posts) { post ->
                                ContentPostItem(post = post, onPostClick = onPostClick)
                            }
                        }
                    }
                }
            }
            // Si es Error, mostramos un botón para refrescar
            is PostListUiState.Error -> {
                Button(onClick = refresh) {
                    Text(text = stringResource(R.string.retry))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentPostItem(post: Post, onPostClick: (Int) -> Unit) {
    // Por cada post que obtenemos mostramos la información en un Card mostrando su id y titulo
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        onClick = { onPostClick(post.id) },
        colors = CardDefaults.cardColors(
            containerColor = Color.Yellow
        )
    ){
        Row (
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                text = post.id.toString(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp),
                fontSize = 24.sp
            )
            Text(
                text = post.title,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
