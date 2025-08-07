package com.example.todolist.ui.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.TodoDataBaseProvider
import com.example.todolist.data.TodoRepository
import com.example.todolist.data.TodoRepositoryImpl
import com.example.todolist.domain.Todo
import com.example.todolist.ui.UiEvent
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.CreationExtras


class ListViewModel(
    private val todoRepository: TodoRepository
) : ViewModel() {

    private val userId = FirebaseAuth.getInstance().currentUser?.uid
    val todos: Flow<List<Todo>> = if (userId != null) {
        todoRepository.getAll(userId)
    } else {
        flowOf(emptyList())
    }

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: ListEvent) {
        when (event) {
            is ListEvent.AddEdit -> {
                sendUiEvent(UiEvent.Navigate(event.route))
            }
            is ListEvent.CompletedChanged -> completedChange(event.todo, event.isCompleted)
            is ListEvent.Delete -> delete(event.todo)
        }
    }

    private fun completedChange(todo: Todo, isCompleted: Boolean) {
        viewModelScope.launch {
            todoRepository.update(todo.copy(isCompleted = isCompleted))
        }
    }

    private fun delete(todo: Todo) {
        viewModelScope.launch {
            todoRepository.delete(todo)
        }
    }

    private fun sendUiEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEvent.send(event)
        }
    }
    class ListViewModelFactory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            if (modelClass.isAssignableFrom(ListViewModel::class.java)) {
                //pegar contexto
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])

                val repository = TodoRepositoryImpl(TodoDataBaseProvider.provide(application).todoDao)

                @Suppress("UNCHECKED_CAST")
                return ListViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}