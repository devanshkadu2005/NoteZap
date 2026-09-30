package com.studynotes.app.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module =
    module {
        // Milestone bindings (data layer, providers, etc.) are added as each
        // milestone that needs them lands — see docs/BRIEF.md section 13.
    }

fun initKoin() {
    startKoin {
        modules(appModule)
    }
}
