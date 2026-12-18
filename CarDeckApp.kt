package com.cardeck.app

import android.app.Application

class CarDeckApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
    }
}
