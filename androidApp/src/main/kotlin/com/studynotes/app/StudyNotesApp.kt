package com.studynotes.app

import android.app.Application
import com.studynotes.app.di.initKoin

class StudyNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
