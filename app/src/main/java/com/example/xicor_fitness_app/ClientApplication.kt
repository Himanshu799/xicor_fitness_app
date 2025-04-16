package com.example.xicor_fitness_app

import android.app.Application
import com.example.xicor_fitness_app.data.AppContainer
import com.example.xicor_fitness_app.data.AppDataContainer

class ClientApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }

}