package com.notezap.app

import android.app.Application
import com.notezap.app.auth.AndroidGoogleSignInProvider
import com.notezap.app.auth.GoogleSignInProvider
import com.notezap.app.data.DatabaseBuilderFactory
import com.notezap.app.di.initKoin
import org.koin.dsl.module

class NoteZapApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val androidModule =
            module {
                single<GoogleSignInProvider> { AndroidGoogleSignInProvider(this@NoteZapApp) }
                single { DatabaseBuilderFactory(this@NoteZapApp) }
            }
        initKoin(platformModules = listOf(androidModule))
    }
}
