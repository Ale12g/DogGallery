package com.example.doggallery




import androidx.compose.animation.Crossfade

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp



@Composable
fun Details(b: BreedEntity, vm: DogsViewModel, back: () -> Unit) {

    var attempt by remember(b.id) { mutableIntStateOf(0) }
    var gallery by remember(b.id, attempt) { mutableStateOf<Gallery?>(null) }

    LaunchedEffect(b.id, attempt) { gallery = vm.photos(b.id) }

    val urls = gallery?.urls.orEmpty().ifEmpty { listOf(b.imageUrl) }
    val pager = rememberPagerState { urls.size }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        TextButton(onClick = back) { Text("Назад") }
        Text(b.name, style = MaterialTheme.typography.headlineMedium)
        HorizontalPager(pager, Modifier.fillMaxWidth().height(260.dp)) { page ->
            DogPhoto(urls[page], b.name, Modifier.fillMaxSize())
        }

        if (gallery == null) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("${pager.currentPage + 1} / ${urls.size}")
        gallery?.error?.let {
            Text(it)
            TextButton(onClick = { attempt++ }) { Text("Повторить загрузку") }
        }

        Button(onClick = { vm.toggle(b.id) }) {
            Crossfade(b.isFavorite, label = "favorite") { saved ->
                Text(if (saved) "Убрать из избранного" else "В избранное")
            }
        }



        Text(b.description ?: "Описание не предоставлено")
        Text("Темперамент: " + b.temperament.ifBlank { "нет данных" })
        Text("Происхождение: " + b.origin.orEmpty().ifBlank { "нет данных" })
        Text("Срок жизни: " + b.lifeSpan.ifBlank { "нет данных" })
        Spacer(Modifier.height(16.dp))
    }
}