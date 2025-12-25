package com.svyakus.todo.screen_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.svyakus.todo.data.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface TodoListIntent {
    object Load : TodoListIntent
    object Refresh : TodoListIntent
    data class Delete(val uid: String) : TodoListIntent
}

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val repo: TodoRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(TodoListUiState(loading = true))
    val state: StateFlow<TodoListUiState> = _ui

    init {

        viewModelScope.launch {
            repo.items
                .catch { e ->
                    _ui.value = _ui.value.copy(error = e.localizedMessage, loading = false)
                }
                .collect { items ->
                    _ui.value = _ui.value.copy(items = items, loading = false, error = null)
                }
        }


        dispatch(TodoListIntent.Load)
    }

    fun dispatch(intent: TodoListIntent) {
        when (intent) {
            is TodoListIntent.Load, is TodoListIntent.Refresh -> {
                _ui.value = _ui.value.copy(loading = true)
                viewModelScope.launch {

                    repo.fetchFromNetwork()
                    _ui.value = _ui.value.copy(loading = false)
                }
            }
            is TodoListIntent.Delete -> {
                viewModelScope.launch {
                    repo.delete(intent.uid)

                }
            }
        }
    }
}