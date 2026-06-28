package com.example.servd

import android.app.Application
import com.example.servd.data.DefaultServdRepository
import com.example.servd.data.ServdRepository
import com.example.servd.data.local.ServdDatabase

/**
 * Application-scoped manual DI container. Builds the Room database and repository once and
 * exposes them to ViewModels (via [com.example.servd.ui.ServdViewModelProvider]). Keeps data-source
 * construction out of the ViewModels, which makes them testable with fakes.
 */
class ServdApp : Application() {

    private val database by lazy { ServdDatabase.getInstance(this) }

    val repository: ServdRepository by lazy {
        DefaultServdRepository(dao = database.staffDao())
    }
}
