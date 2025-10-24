package com.itb.postviewer.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itb.postviewer.R
import com.itb.postviewer.data.model.Post
import com.itb.postviewer.viewmodels.DetailPostUiState
import com.itb.postviewer.viewmodels.DetailPostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPostView(
    viewModel: DetailPostViewModel,
    navController: NavController,
    modifier: Modifier = Modifier
){
    val uiState by viewModel.uiState.collectAsState()

    Box (
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        when (val state = uiState) {
            is DetailPostUiState.Loading -> {
                CircularProgressIndicator()
                Text(text = stringResource(R.string.carga))
            }
            is DetailPostUiState.Success -> {
                val post = state.post
                Scaffold (
                    topBar = {
                        TopAppBar(
                            title = {
                                // Usamos nuestro Composable personalizado
                                TruncatedTitle(text = stringResource(R.string.detail_title) + post.title)
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Green,
                                titleContentColor = Color.Magenta,
                            ),
                            navigationIcon = {
                                IconButton(onClick = { navController.navigateUp() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.returntoList)
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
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
                        ContentDetailPostView(post, modifier = Modifier.weight(1f))
                    }
                }
            }
            is DetailPostUiState.Error -> {
                Button(onClick = { viewModel.refreshbyId() }) {
                    Text(text = stringResource(R.string.retry))
                }
            }
        }
    }
}

// Trunca el texto a un máximo de 2 líneas, pero asegurándose de cortar por palabras en lugar de por caracteres.
@Composable
fun TruncatedTitle(text: String, modifier: Modifier = Modifier) {
    // El texto que se mostrará. Inicialmente es el texto completo.
    var displayedText by remember(text) { mutableStateOf(text) }
    val maxLines = 2

    Text(
        text = displayedText,
        maxLines = maxLines,
        overflow = TextOverflow.Clip,
        modifier = modifier,
        onTextLayout = { textLayoutResult ->
            // Comprobamos si el texto se desborda y si aún no lo hemos truncado.
            if (textLayoutResult.hasVisualOverflow && displayedText == text) {
                // Obtenemos el índice del último carácter visible en la última línea.
                val lastVisibleIndex = textLayoutResult.getLineEnd(maxLines - 1, visibleEnd = true)

                // Buscamos hacia atrás el último espacio antes de ese punto.
                val lastWordBoundary = text.lastIndexOf(' ', startIndex = lastVisibleIndex)

                // Si encontramos un espacio, cortamos por ahí.
                if (lastWordBoundary > 0) {
                    displayedText = text.substring(0, lastWordBoundary).trim() + "..."
                }
            }
        }
    )
}

@Composable
fun ContentDetailPostView(post: Post, modifier: Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Cyan)
            .padding(20.dp),
    ) {
        // Añadimos los elementos de la tarjeta
        // Usamos item para cada elemento, sino no podriamos usar LazyColumn
        // Mostramos el id, el título y la descripción (body)
        item {
            Text(
                text = post.title,
                modifier = Modifier.padding(10.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.Blue
            )
        }
        item {
            Spacer(modifier = Modifier.padding(8.dp))
        }
        item {
            Text(
                text = stringResource(R.string.userid) + " ${post.userId}",
                fontSize = 13.sp
            )
        }
        item { Spacer(modifier = Modifier.padding(8.dp)) }
        item {
            Text(
                text = stringResource(R.string.descripcion) + " ${post.body}",
                fontSize = 13.sp
            )
        }
    }
}
