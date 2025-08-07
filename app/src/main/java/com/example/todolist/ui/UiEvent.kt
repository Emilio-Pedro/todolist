package com.example.todolist.ui

interface UiEvent {
    data class ShowSnackbar(val message:String,
                            val action: String? = null) : UiEvent
    data object NavigateBack : UiEvent
    data class Navigate(val route: String) : UiEvent

}