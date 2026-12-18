package com.cardeck.app

import android.os.Handler
import android.os.Looper

/** Cầu nối: app điện thoại gửi lệnh sang màn hình xe (cùng một tiến trình). */
object CarBridge {
    @Volatile
    var onCommand: ((String) -> Unit)? = null

    val connected: Boolean
        get() = onCommand != null

    fun open(urlOrQuery: String) {
        val cb = onCommand ?: return
        Handler(Looper.getMainLooper()).post { cb(urlOrQuery) }
    }
}
