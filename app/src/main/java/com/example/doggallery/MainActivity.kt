package com.example.doggallery


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable



@Serializable data object Home : NavKey

@Serializable data object Favorites : NavKey
@Serializable data class Breed(val id: Int) : NavKey


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = AppDependencies.repository(this)
        setContent {
            val vm = viewModel { DogsViewModel(repo) }
            MaterialTheme { DogApp(vm) }
        }
    }
}


@Composable
fun DogApp(vm: DogsViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val query by vm.search.collectAsStateWithLifecycle()
    val stack = rememberNavBackStack(Home)
    val open: (Int) -> Unit = { stack.add(Breed(it)) }
    val back: () -> Unit = {
        if (stack.size > 1) stack.removeLastOrNull()
    }
    val host = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.messages.collect { host.showSnackbar(it) }
    }
    Scaffold(snackbarHost = { SnackbarHost(host) }) { padding ->
        NavDisplay(
            modifier = Modifier.padding(padding).fillMaxSize(),
            backStack = stack,
            onBack = back,
            entryProvider = entryProvider {
                entry<Home> {
                    Catalog(state, query, false, vm::searchFor,
                        vm::refresh, { stack.add(Favorites) }, open)
                }
                entry<Favorites> {
                    Catalog(state, query, true, vm::searchFor,
                        vm::refresh, back, open)
                }
                entry<Breed> { key ->
                    val b = state.all.find { it.id == key.id }
                    if (b != null) Details(b, vm, back)
                    else if (state.loading) LinearProgressIndicator()
                    else TextButton(onClick = back) {
                        Text("Порода недоступна. Назад")
                    }
                }
            }
        )
    }
}
