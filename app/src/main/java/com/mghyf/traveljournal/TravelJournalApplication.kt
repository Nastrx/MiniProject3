package com.mghyf.traveljournal

import android.app.Application
import com.mghyf.traveljournal.data.AppContainer

class TravelJournalApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
