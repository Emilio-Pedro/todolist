package com.example.todolist.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

object ListRoute {
    const val route = "list_screen"
}

object AddEditRoute {
    const val TODO_ID = "todoId"
    const val route = "add_edit_screen"
    // Rota com argumento opcional. ex: "add_edit_screen?todoId={todoId}"
    val routeWithArgs = "$route?$TODO_ID={$TODO_ID}"
    val arguments = listOf(
        navArgument(name = TODO_ID) {
            type = NavType.IntType
            defaultValue = -1 // Valor padrão se nenhum ID for passado (caso de adicionar nova tarefa)
        }
    )
}