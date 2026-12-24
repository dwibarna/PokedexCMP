package com.labs.pokedex_cmp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.labs.pokedex_cmp.presentation.auth.login.LoginScreen
import com.labs.pokedex_cmp.presentation.auth.register.RegisterScreen
import com.labs.pokedex_cmp.presentation.navigation.Route
import com.labs.pokedex_cmp.presentation.theme.PokedexTheme
import com.labs.pokedex_cmp.presentation.theme.RedPrimary
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App() {
    PokedexTheme {
        val viewModel: AppViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        when (state) {
            AppState.Loading ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RedPrimary)
                }

            is AppState.Login -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text("Login sukses") }
            }

            AppState.LogOut -> {
                val navController = rememberNavController()
                val startDestination: Route = Route.Auth

                LaunchedEffect(state) {
                    val target = Route.Auth
                    navController.navigate(target) {
                        popUpTo(0) { inclusive = true }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    navigation<Route.Auth>(startDestination = Route.Login) {
                        composable<Route.Login> { backStackEntry ->
                            val registered = backStackEntry.savedStateHandle
                                .get<Boolean>("registered") ?: false
                            LoginScreen(
                                registrationSuccess = registered,
                                onNavigateToRegister = {
                                    navController.navigate(Route.Register)
                                }
                            )
                        }

                        composable<Route.Register> {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    navController.previousBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("registered", true)
                                    navController.popBackStack()
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
