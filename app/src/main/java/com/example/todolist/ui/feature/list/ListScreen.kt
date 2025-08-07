package com.example.todolist.ui.feature.list

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.navigation.AddEditRoute
import com.example.todolist.ui.UiEvent
import com.example.todolist.ui.components.TodoItem
import com.example.todolist.ui.feature.auth.AuthViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onNavigateToAddEdit: (String) -> Unit, // Espera uma função que recebe String
    onLogout: () -> Unit,
    listViewModel: ListViewModel = viewModel(factory = ListViewModel.ListViewModelFactory()),
    authViewModel: AuthViewModel = viewModel()
) {
    val todos = listViewModel.todos.collectAsState(initial = emptyList())
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        listViewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.Navigate -> {
                    // event.route é uma String, então a chamada aqui está correta.
                    onNavigateToAddEdit(event.route)
                }
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = event.action
                    )
                }
                else -> Unit
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Sua Lista de Tarefas") },
                actions = {
                    IconButton(onClick = { authViewModel.logout(onLogout) }) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                listViewModel.onEvent(ListEvent.AddEdit(AddEditRoute.route))
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Adicionar Tarefa")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(todos.value) { todo ->
                TodoItem(
                    todo = todo,
                    onCompletedChange = { isCompleted ->
                        listViewModel.onEvent(ListEvent.CompletedChanged(todo, isCompleted))
                    },
                    onItemClick = {
                        val route = "${AddEditRoute.route}?${AddEditRoute.TODO_ID}=${todo.id}"
                        listViewModel.onEvent(ListEvent.AddEdit(route))
                    },
                    onDeleteClick = {
                        listViewModel.onEvent(ListEvent.Delete(todo))
                    }
                )
            }
        }
    }
}
