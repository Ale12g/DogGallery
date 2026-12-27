package com.example.doggallery
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage


@Composable
fun DogPhoto(url: String, name: String, modifier: Modifier) {
    var busy by remember(url) { mutableStateOf(url.isNotBlank()) }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center) {
        AsyncImage(
            model = url.ifBlank { null },
            contentDescription = name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            placeholder = androidx.compose.ui.graphics.painter.ColorPainter(
                MaterialTheme.colorScheme.surfaceVariant
            ),
            error = androidx.compose.ui.res.painterResource(
                android.R.drawable.ic_menu_gallery
            ),
            onLoading = { busy = true },
            onSuccess = { busy = false },

            onError = { busy = false }
        )
        if (busy) CircularProgressIndicator(Modifier.size(24.dp))
    }
}


@Composable
fun BreedCard(b: BreedEntity, open: (Int) -> Unit) {
    Card(onClick = { open(b.id) }, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DogPhoto(b.imageUrl, b.name, Modifier.size(104.dp))
            Column(Modifier.padding(12.dp)) {
                Text(b.name, style = MaterialTheme.typography.titleMedium)
                Text(b.description ?: b.temperament.ifBlank { "Нет описания" },
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                if (b.isFavorite) Text("В избранном",
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}