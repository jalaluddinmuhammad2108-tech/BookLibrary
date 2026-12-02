package com.example.booklibrary

import android.app.Application
import com.example.booklibrary.data.AppContainer

class BookLibraryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}