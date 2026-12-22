package com.krishikanakku.app

import android.app.Application
import com.krishikanakku.app.data.database.KrishiDatabase
import com.krishikanakku.app.data.preferences.SettingsDataStore
import com.krishikanakku.app.data.repository.KrishiRepository

class KrishiKanakkuApp : Application() {
    val database by lazy { KrishiDatabase.getInstance(this) }
    val repository by lazy {
        KrishiRepository(
            database.rubberDao(),
            database.pepperDao(),
            database.coffeeDao(),
            database.monthlyDao(),
            database.adminDao()
        )
    }
    val settingsDataStore by lazy { SettingsDataStore(this) }
}
