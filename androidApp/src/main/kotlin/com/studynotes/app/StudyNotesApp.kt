package com.studynotes.app

import android.app.Application
import com.studynotes.app.auth.AndroidGoogleSignInProvider
import com.studynotes.app.auth.GoogleSignInProvider
import com.studynotes.app.di.initKoin
import org.koin.dsl.module

class StudyNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val androidModule =
            module {
                single<GoogleSignInProvider> { AndroidGoogleSignInProvider(this@StudyNotesApp) }
            }
        initKoin(platformModules = listOf(androidModule))
    }
}
