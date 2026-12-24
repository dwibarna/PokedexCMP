package com.labs.pokedex_cmp.di

import com.labs.pokedex_cmp.data.local.database.AppDatabase
import com.labs.pokedex_cmp.data.local.database.getAppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<AppDatabase> { getAppDatabase() }
}