package com.notezap.app.di

import com.notezap.app.auth.AuthRepository
import com.notezap.app.auth.FirebaseAuthRepository
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module =
    module {
        single<AuthRepository> { FirebaseAuthRepository() }
    }

/**
 * [platformModules] carries platform-only bindings (e.g. Android's
 * Credential Manager-backed [com.notezap.app.auth.GoogleSignInProvider])
 * that can't live in commonMain — supplied by each platform's entry point.
 */
fun initKoin(platformModules: List<Module> = emptyList()) {
    startKoin {
        modules(listOf(appModule) + platformModules)
    }
}
