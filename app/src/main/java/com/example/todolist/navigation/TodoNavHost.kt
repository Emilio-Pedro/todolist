// app/src/main/java/com/example/todolist/navigation/TodoNavHost.kt
package com.example.todolist.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todolist.ui.feature.addedit.AddEditScreen
import com.example.todolist.ui.feature.auth.LoginScreen
import com.example.todolist.ui.feature.auth.RegisterScreen
import com.example.todolist.ui.feature.list.ListScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun TodoNavHost() {
    val navController = rememberNavController()
    val firebaseAuth = FirebaseAuth.getInstance()

    val startDestination = if (firebaseAuth.currentUser != null) {
        ListRoute.route
    } else {
        "login_screen"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login_screen") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(ListRoute.route) {
                        popUpTo("login_screen") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register_screen")
                }
            )
        }
        composable("register_screen") {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(ListRoute.route) {
                        popUpTo("login_screen") { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(ListRoute.route) {
            ListScreen(

                onNavigateToAddEdit = { route ->
                    navController.navigate(route)
                },
                onLogout = {
                    navController.navigate("login_screen") {
                        popUpTo(ListRoute.route) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = AddEditRoute.routeWithArgs,
            arguments = AddEditRoute.arguments
        ) {
            AddEditScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}