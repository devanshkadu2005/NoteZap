package com.studynotes.app.di

import com.studynotes.app.auth.AuthRepository
import com.studynotes.app.auth.FirebaseAuthRepository
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module =
    module {
        single<AuthRepository> { FirebaseAuthRepository() }
    }

/**
 * [platformModules] carries platform-only bindings (e.g. Android's
 * Credential Manager-backed [com.studynotes.app.auth.GoogleSignInProvider])
 * that can't live in commonMain — supplied by each platform's entry point.
 */
fun initKoin(platformModules: List<Module> = emptyList()) {
    startKoin {
        modules(listOf(appModule) + platformModules)
    }
}
