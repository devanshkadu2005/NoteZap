package com.notezap.app.di

import com.notezap.app.auth.AuthRepository
import com.notezap.app.auth.FirebaseAuthRepository
import com.notezap.app.data.AppDatabase
import com.notezap.app.data.DatabaseBuilderFactory
import com.notezap.app.data.PageRepository
import com.notezap.app.data.RoomPageRepository
import com.notezap.app.data.RoomSubjectRepository
import com.notezap.app.data.SubjectRepository
import com.notezap.app.data.buildDatabase
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module =
    module {
        single<AuthRepository> { FirebaseAuthRepository() }
        single<AppDatabase> { get<DatabaseBuilderFactory>().buildDatabase() }
        single<SubjectRepository> { RoomSubjectRepository(get<AppDatabase>().subjectDao()) }
        single<PageRepository> { RoomPageRepository(get<AppDatabase>().pageDao()) }
    }

/**
 * [platformModules] carries platform-only bindings (e.g. Android's
 * Credential Manager-backed [com.notezap.app.auth.GoogleSignInProvider] and
 * the Context-backed [DatabaseBuilderFactory]) that can't live in commonMain
 * — supplied by each platform's entry point.
 */
fun initKoin(platformModules: List<Module> = emptyList()) {
    startKoin {
        modules(listOf(appModule) + platformModules)
    }
}
