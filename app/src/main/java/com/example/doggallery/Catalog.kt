package com.example.doggallery





import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)



@Composable
fun Catalog(
    state: CatalogState, query: String, favorites: Boolean,
    search: (String) -> Unit, refresh: () -> Unit,
    change: () -> Unit, open: (Int) -> Unit
) {
    val rows = if (favorites) state.all.filter { it.isFavorite }



    else state.visible


    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween,
            androidx.compose.ui.Alignment.CenterVertically) {
            Text(if (favorites) "Избранное" else "Породы",
                style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = change) {
                Text(if (favorites) "К каталогу" else "Избранное")
            }
        }

        if (!favorites)  {
            OutlinedTextField(
                value = query, onValueChange = search, singleLine = true,
                label = { Text("Поиск по названию") },
                modifier = Modifier.fillMaxWidth()
            )
        }


        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
            if (state.all.isNotEmpty()) Text("Показаны сохранённые данные")
            TextButton(onClick = refresh) { Text("Повторить") }
        }




        PullToRefreshBox(
            isRefreshing = state.loading, onRefresh = refresh,
            modifier = Modifier.fillMaxSize()
        ) {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {

                if (rows.isEmpty()) {
                    item {
                        Text(when {
                            state.loading -> "Загружаем породы…"
                            favorites -> "Добавьте породу из её карточки"
                            state.all.isNotEmpty() -> "Ничего не найдено"
                            state.error != null -> "Сохранённых данных нет"
                            else -> "Список пород пуст"
                        }, Modifier.padding(top = 40.dp))
                    }
                }
                items(rows, key = { it.id }) { breed ->
                    BreedCard(breed, open)
                }
            }
        }
    }
}

