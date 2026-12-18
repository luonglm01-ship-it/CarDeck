package com.cardeck.app

import android.net.Uri

enum class Engine { YOUTUBE, GOOGLE }

object Urls {
    fun search(query: String, engine: Engine): String {
        val q = Uri.encode(query.trim())
        return when (engine) {
            Engine.YOUTUBE -> "https://m.youtube.com/results?search_query=$q"
            Engine.GOOGLE -> "https://www.google.com/search?q=$q"
        }
    }

    /** Nếu là địa chỉ web thì mở thẳng, ngược lại tìm kiếm bằng [engine]. */
    fun resolve(input: String, engine: Engine = Engine.YOUTUBE): String {
        val s = input.trim()
        if (s.startsWith("http://") || s.startsWith("https://")) return s
        if (!s.contains(' ') && s.contains('.')) return "https://$s"
        return search(s, engine)
    }
}
