package com.cardeck.app

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class Tile(val emoji: String, val name: String, val url: String)

/** Lưu cài đặt và danh sách ứng dụng (dùng chung cho app điện thoại và màn hình xe). */
object Store {
    private lateinit var sp: SharedPreferences

    fun init(context: Context) {
        sp = context.applicationContext.getSharedPreferences("cardeck", Context.MODE_PRIVATE)
    }

    var desktopMode: Boolean
        get() = sp.getBoolean("desktop", false)
        set(value) {
            sp.edit().putBoolean("desktop", value).apply()
        }

    var invertScroll: Boolean
        get() = sp.getBoolean("invert", false)
        set(value) {
            sp.edit().putBoolean("invert", value).apply()
        }

    var textZoom: Int
        get() = sp.getInt("zoom", 100)
        set(value) {
            sp.edit().putInt("zoom", value).apply()
        }

    var lastUrl: String
        get() = sp.getString("last", "") ?: ""
        set(value) {
            sp.edit().putString("last", value).apply()
        }

    fun defaultTiles(): List<Tile> = listOf(
        Tile("▶️", "YouTube", "https://m.youtube.com"),
        Tile("🔍", "Google", "https://www.google.com"),
        Tile("🗺️", "Google Maps", "https://www.google.com/maps"),
        Tile("🎵", "TikTok", "https://www.tiktok.com"),
        Tile("👥", "Facebook", "https://m.facebook.com"),
        Tile("🎧", "Zing MP3", "https://zingmp3.vn"),
        Tile("🎶", "NhacCuaTui", "https://www.nhaccuatui.com"),
        Tile("💚", "Spotify", "https://open.spotify.com"),
        Tile("🎬", "Netflix", "https://www.netflix.com"),
        Tile("📺", "VTV Go", "https://vtvgo.vn"),
        Tile("📰", "VnExpress", "https://vnexpress.net"),
        Tile("💬", "Zalo Web", "https://chat.zalo.me")
    )

    fun tiles(): MutableList<Tile> {
        val raw = sp.getString("tiles", null) ?: return defaultTiles().toMutableList()
        return try {
            val arr = JSONArray(raw)
            val out = mutableListOf<Tile>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(Tile(o.getString("e"), o.getString("n"), o.getString("u")))
            }
            out
        } catch (e: Exception) {
            defaultTiles().toMutableList()
        }
    }

    fun saveTiles(list: List<Tile>) {
        val arr = JSONArray()
        for (t in list) {
            arr.put(JSONObject().put("e", t.emoji).put("n", t.name).put("u", t.url))
        }
        sp.edit().putString("tiles", arr.toString()).apply()
    }

    fun resetTiles() {
        sp.edit().remove("tiles").apply()
    }
}
