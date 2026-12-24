package com.labs.pokedex_cmp

import androidx.compose.ui.window.ComposeUIViewController
import com.labs.pokedex_cmp.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) {
    App()
}
