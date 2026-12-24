package com.labs.pokedex_cmp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.labs.pokedex_cmp.presentation.auth.login.LoginScreen
import com.labs.pokedex_cmp.presentation.auth.register.RegisterScreen
import com.labs.pokedex_cmp.presentation.main.detail.DetailScreen
import com.labs.pokedex_cmp.presentation.main.home.HomeScreen
import com.labs.pokedex_cmp.presentation.main.profil.ProfileScreen
import com.labs.pokedex_cmp.presentation.navigation.Route
import com.labs.pokedex_cmp.presentation.theme.PokedexTheme
import com.labs.pokedex_cmp.presentation.theme.RedPrimary
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App() {
    PokedexTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val viewModel: AppViewModel = koinViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()

            when (state) {
                AppState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RedPrimary)
                    }
                }

                AppState.LogOut,
                is AppState.Login -> {
                    val navController = rememberNavController()
                    val startDestination: Route =
                        if (state is AppState.Login) Route.Main else Route.Auth

                    LaunchedEffect(state) {
                        val target = if (state is AppState.Login) Route.Main else Route.Auth
                        navController.navigate(target) {
                            popUpTo(0) { inclusive = true }
                        }
                    }

                    val currentEntry by navController.currentBackStackEntryAsState()
                    val showBottomBar = currentEntry?.destination?.let {
                        it.hasRoute<Route.Home>() || it.hasRoute<Route.Profile>()
                    } == true
                    val isHome = currentEntry?.destination?.hasRoute<Route.Home>() == true

                    Scaffold(
                        contentWindowInsets = WindowInsets(0),
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar(containerColor = Color.White) {
                                    NavigationBarItem(
                                        selected = isHome,
                                        onClick = {
                                            navController.navigate(Route.Home) {
                                                popUpTo<Route.Home> { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                Icons.Default.Home,
                                                contentDescription = "Home"
                                            )
                                        },
                                        label = { Text("Home") }
                                    )
                                    NavigationBarItem(
                                        selected = !isHome,
                                        onClick = {
                                            navController.navigate(Route.Profile) {
                                                popUpTo<Route.Home> { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = "Profile"
                                            )
                                        },
                                        label = { Text("Profile") }
                                    )
                                }
                            }
                        }
                    ) { paddingValues ->
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.padding(paddingValues)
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

                            navigation<Route.Main>(startDestination = Route.Home) {
                                composable<Route.Home> {
                                    HomeScreen(
                                        onClickItem = { name ->
                                            navController.navigate(Route.PokemonDetail(name))
                                        }
                                    )
                                }

                                composable<Route.Profile> {
                                    ProfileScreen()
                                }
                            }

                            composable<Route.PokemonDetail> { backStackEntry ->
                                val detail = backStackEntry.toRoute<Route.PokemonDetail>()
                                DetailScreen(
                                    pokemonName = detail.name,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
