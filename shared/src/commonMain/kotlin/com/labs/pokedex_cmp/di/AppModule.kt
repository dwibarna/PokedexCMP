package com.labs.pokedex_cmp.di

import com.labs.pokedex_cmp.AppViewModel
import com.labs.pokedex_cmp.data.local.database.AppDatabase
import com.labs.pokedex_cmp.data.remote.network.PokemonService
import com.labs.pokedex_cmp.data.remote.network.PokemonServiceImpl
import com.labs.pokedex_cmp.data.repository.AuthRepositoryImpl
import com.labs.pokedex_cmp.data.repository.PokemonRepositoryImpl
import com.labs.pokedex_cmp.domain.repository.AuthRepository
import com.labs.pokedex_cmp.domain.repository.PokemonRepository
import com.labs.pokedex_cmp.domain.security.PasswordHasher
import com.labs.pokedex_cmp.domain.security.PasswordHasherImpl
import com.labs.pokedex_cmp.domain.usecase.auth.LoginUseCase
import com.labs.pokedex_cmp.domain.usecase.auth.LogoutUseCase
import com.labs.pokedex_cmp.domain.usecase.auth.ObserveCurrentUserUseCase
import com.labs.pokedex_cmp.domain.usecase.auth.RegisterUseCase
import com.labs.pokedex_cmp.domain.usecase.pokemon.GetPokemonDetailUseCase
import com.labs.pokedex_cmp.domain.usecase.pokemon.GetPokemonListUseCase
import com.labs.pokedex_cmp.domain.usecase.pokemon.LoadPagePokemonUseCase
import com.labs.pokedex_cmp.domain.usecase.pokemon.SearchPokemonUseCase
import com.labs.pokedex_cmp.domain.util.AuthValidator
import com.labs.pokedex_cmp.presentation.auth.login.LoginViewModel
import com.labs.pokedex_cmp.presentation.auth.register.RegisterViewModel
import com.labs.pokedex_cmp.presentation.main.detail.DetailViewModel
import com.labs.pokedex_cmp.presentation.main.home.HomeViewModel
import com.labs.pokedex_cmp.presentation.main.profil.ProfileViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

expect fun platformModule(): Module

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
    single {
        val json = get<Json>()
        HttpClient {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 30000
                connectTimeoutMillis = 20000
                socketTimeoutMillis = 30000
            }
            expectSuccess = false
        }
    }
}

val databaseModule = module {
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().pokemonDao() }
}

val dataModule = module {
    singleOf(::PokemonServiceImpl) { bind<PokemonService>() }
    singleOf(::PasswordHasherImpl) { bind<PasswordHasher>() }
    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }
    singleOf(::PokemonRepositoryImpl) { bind<PokemonRepository>() }
}

val domainModule = module {
    factoryOf(::AuthValidator)
    factoryOf(::RegisterUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::ObserveCurrentUserUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::GetPokemonListUseCase)
    factoryOf(::LoadPagePokemonUseCase)
    factoryOf(::SearchPokemonUseCase)
    factoryOf(::GetPokemonDetailUseCase)
}

val viewModelModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::DetailViewModel)
    viewModelOf(::ProfileViewModel)
}

fun initKoin(config: KoinAppDeclaration? = null) {
    if (KoinPlatform.getKoinOrNull() != null)
        return

    startKoin {
        config?.invoke(this)
        modules(
            platformModule(),
            networkModule,
            databaseModule,
            dataModule,
            domainModule,
            viewModelModule
        )
    }
}