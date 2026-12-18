package com.cardeck.app.car

import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Template
import androidx.car.app.navigation.NavigationManager
import androidx.car.app.navigation.NavigationManagerCallback
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Màn hình duy nhất trên xe. Dùng "NavigationTemplate" chỉ để xin được một bề mặt (Surface)
 * phủ toàn màn hình; toàn bộ giao diện thật do [DeckPresentation] vẽ lên đó.
 */
class DeckScreen(carContext: CarContext) : Screen(carContext) {

    private val renderer = DeckRenderer(carContext)

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                carContext.getCarService(AppManager::class.java).setSurfaceCallback(renderer)
                try {
                    val nav = carContext.getCarService(NavigationManager::class.java)
                    nav.setNavigationManagerCallback(object : NavigationManagerCallback {
                        override fun onStopNavigation() {}
                        override fun onAutoDriveEnabled() {}
                    })
                    nav.navigationStarted()
                } catch (e: Exception) {
                    // Bỏ qua: một số phiên bản host không yêu cầu bước này.
                }
            }

            override fun onDestroy(owner: LifecycleOwner) {
                renderer.release()
                try {
                    carContext.getCarService(NavigationManager::class.java).navigationEnded()
                } catch (e: Exception) {
                }
            }
        })
    }

    override fun onGetTemplate(): Template {
        val exit = Action.Builder()
            .setTitle("Thoát")
            .setOnClickListener { carContext.finishCarApp() }
            .build()
        val strip = ActionStrip.Builder().addAction(exit).build()

        // Action.PAN để host gửi sự kiện cuộn/vuốt trên màn hình cảm ứng xuống Surface.
        val mapStrip = ActionStrip.Builder().addAction(Action.PAN).build()

        return NavigationTemplate.Builder()
            .setActionStrip(strip)
            .setMapActionStrip(mapStrip)
            .setPanModeListener { _: Boolean -> }
            .build()
    }
}
