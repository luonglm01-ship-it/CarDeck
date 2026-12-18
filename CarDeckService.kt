package com.cardeck.app.car

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

class CarDeckService : CarAppService() {

    // App cài ngoài (sideload) nên cho phép mọi host Android Auto.
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = CarDeckSession()
}

class CarDeckSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen = DeckScreen(carContext)
}
