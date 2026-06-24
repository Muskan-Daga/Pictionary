package com.pictionary.app

import android.app.Application
import com.pictionary.app.data.WordRepository

class PictionaryApplication : Application() {
    lateinit var wordRepository: WordRepository
        private set

    override fun onCreate() {
        super.onCreate()
        wordRepository = WordRepository(this)
    }
}
