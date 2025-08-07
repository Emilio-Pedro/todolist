package com.example.todolist.ui.feature.addedit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.todolist.data.TodoDataBaseProvider
import com.example.todolist.data.TodoRepository
import com.example.todolist.data.TodoRepositoryImpl
import com.example.todolist.domain.Todo
import com.example.todolist.navigation.AddEditRoute
import com.example.todolist.ui.UiEvent
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AddEditViewModel(
    private val todoRepository: TodoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var title by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var currentTodoId: Int? = null
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    init {
        val todoId = savedStateHandle.get<Int>(AddEditRoute.TODO_ID)
        if (todoId != -1 && todoId != null && userId != null) {
            viewModelScope.launch {
                todoRepository.getBy(todoId, userId)?.let { todo ->
                    title = todo.title
                    description = todo.description?:""
                    currentTodoId = todo.id
                }
            }
        }
    }

    fun onEvent(event: AddEditEvent) {
        when (event) {
            is AddEditEvent.DescriptionChanged -> description = event.description
            is AddEditEvent.TitleChanged -> title = event.title
            AddEditEvent.Save -> saveTodo()
        }
    }

    private fun saveTodo() {
        viewModelScope.launch {
            if (title.isBlank() || userId == null) {
                sendUiEvent(
                    UiEvent.ShowSnackbar(
                        message = if (title.isBlank()) "O título não pode estar vazio" else "Erro de autenticação"
                    )
                )
                return@launch
            }
            todoRepository.insert(
                Todo(
                    id = currentTodoId ?: 0,
                    userId = userId, // <- Salva o userId
                    title = title,
                    description = description,
                    isCompleted = false
                )
            )
            sendUiEvent(UiEvent.NavigateBack)
        }
    }

    private fun sendUiEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEvent.send(event)
        }
    }
    class AddEditViewModelFactory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            if (modelClass.isAssignableFrom(AddEditViewModel::class.java)) {
                // Pega o contexto da aplicação e o savedStateHandle dos "extras"
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val savedStateHandle = extras.createSavedStateHandle()
                // A Factory agora cria o repositório
                val repository = TodoRepositoryImpl(TodoDataBaseProvider.provide(application).todoDao)

                @Suppress("UNCHECKED_CAST")
                return AddEditViewModel(repository, savedStateHandle) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}