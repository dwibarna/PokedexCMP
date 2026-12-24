package com.labs.pokedex_cmp

import android.app.Application
import com.labs.pokedex_cmp.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class PokedexApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@PokedexApplication)
        }
    }
}