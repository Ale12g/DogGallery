package com.example.doggallery
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
data class CatalogState(
    val all: List<BreedEntity> = emptyList(),
    val visible: List<BreedEntity> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)
data class Gallery(
    val urls: List<String> = emptyList(),
    val error: String? = null
)
class DogsViewModel(private val repo: BreedRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    val search = query.asStateFlow()
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val notices = MutableSharedFlow<String>()
    val messages = notices.asSharedFlow()
    val state = combine(repo.breeds, query, loading, error) {
            rows, text, busy, problem ->
        val matches = rows.filter {
            it.name.contains(text.trim(), ignoreCase = true)
        }
        CatalogState(rows, matches, busy, problem)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CatalogState())
    init {
        refresh()
    }
    fun searchFor(text: String) {
        query.value = text
    }


    fun refresh() {
        if (loading.value) return
        loading.value = true
        error.value = null
        viewModelScope.launch {
            try {
                repo.refresh()
            } catch (e: Exception) {
                error.value = explain(e)
            } finally {
                loading.value = false
            }
        }
    }
    fun toggle(id: Int) {
        viewModelScope.launch {
            try {
                repo.toggle(id)
                notices.emit("Избранное обновлено")
            } catch (e: Exception) {
                notices.emit(explain(e))
            }
        }
    }
    suspend fun photos(id: Int): Gallery = try {
        Gallery(repo.photos(id))
    } catch (e: Exception) {
        Gallery(error = explain(e))
    }
    private fun explain(e: Exception): String = when (e) {
        is CancellationException -> throw e
        is HttpException -> when (e.code()) {
            401, 403 -> "Проверьте ключ TheDogAPI"
            429 -> "Лимит запросов. Повторите позже"
            else -> "Ошибка сервера: ${e.code()}"
        }
        is java.io.IOException -> "Проверьте соединение"
        else -> "Ошибка обработки данных"
    }
}