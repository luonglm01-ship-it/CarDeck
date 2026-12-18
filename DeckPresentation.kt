package com.cardeck.app.car

import android.app.Presentation
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.TextUtils
import android.view.Display
import android.view.Gravity
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.cardeck.app.CarBridge
import com.cardeck.app.Engine
import com.cardeck.app.Store
import com.cardeck.app.Tile
import com.cardeck.app.Urls

/**
 * Toàn bộ giao diện hiển thị trên màn hình xe: thanh công cụ, launcher, trình duyệt,
 * bàn phím và chế độ toàn màn hình cho video.
 */
class DeckPresentation(outer: Context, display: Display) : Presentation(outer, display) {

    private companion object {
        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
        val BG = 0xFF0B1220.toInt()
        val BAR = 0xFF111827.toInt()
        val CARD = 0xFF1E293B.toInt()
        val INPUT_BG = 0xFF0F172A.toInt()
        const val HINT = "Nhấn để tìm kiếm / nhập địa chỉ"
    }

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var web: WebView
    private lateinit var launcherHost: FrameLayout
    private var launcherScroll: ScrollView? = null
    private lateinit var urlLabel: TextView
    private lateinit var desktopBtn: TextView
    private lateinit var keyboard: LinearLayout
    private lateinit var kbText: TextView
    private lateinit var fullscreenHost: FrameLayout
    private lateinit var fsClose: TextView

    private var customCb: WebChromeClient.CustomViewCallback? = null
    private val kbBuf = StringBuilder()
    private var desktop = Store.desktopMode

    // ---------------------------------------------------------------- dựng giao diện

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.setBackgroundDrawable(ColorDrawable(BG))

        val root = FrameLayout(context)
        root.setBackgroundColor(BG)

        val main = LinearLayout(context)
        main.orientation = LinearLayout.VERTICAL
        main.addView(buildToolbar(), LinearLayout.LayoutParams(MATCH, WRAP))

        val content = FrameLayout(context)
        web = buildWebView()
        launcherHost = FrameLayout(context)
        content.addView(web, FrameLayout.LayoutParams(MATCH, MATCH))
        content.addView(launcherHost, FrameLayout.LayoutParams(MATCH, MATCH))
        main.addView(content, LinearLayout.LayoutParams(MATCH, 0, 1f))
        root.addView(main, FrameLayout.LayoutParams(MATCH, MATCH))

        keyboard = buildKeyboard()
        root.addView(keyboard, FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM))

        fsClose = button("✕ Thu nhỏ") { exitFullscreen() }
        fullscreenHost = FrameLayout(context)
        fullscreenHost.setBackgroundColor(Color.BLACK)
        fullscreenHost.visibility = View.GONE
        root.addView(fullscreenHost, FrameLayout.LayoutParams(MATCH, MATCH))

        setContentView(root)

        CarBridge.onCommand = { cmd -> load(Urls.resolve(cmd)) }

        val last = Store.lastUrl
        if (last.isNotEmpty()) load(last) else showLauncher()
    }

    override fun onStop() {
        super.onStop()
        CarBridge.onCommand = null
        handler.removeCallbacksAndMessages(null)
        try {
            web.stopLoading()
            (web.parent as? ViewGroup)?.removeView(web)
            web.destroy()
        } catch (e: Exception) {
        }
    }

    private fun dp(v: Int): Int = (v * context.resources.displayMetrics.density + 0.5f).toInt()

    private fun round(color: Int, radius: Int): GradientDrawable {
        val d = GradientDrawable()
        d.setColor(color)
        d.cornerRadius = radius.toFloat()
        return d
    }

    private fun button(label: String, onClick: () -> Unit): TextView {
        val b = TextView(context)
        b.text = label
        b.setTextColor(Color.WHITE)
        b.textSize = 22f
        b.gravity = Gravity.CENTER
        b.setPadding(dp(16), dp(6), dp(16), dp(6))
        b.minWidth = dp(60)
        b.minHeight = dp(52)
        b.background = round(CARD, dp(14))
        b.setOnClickListener { onClick() }
        return b
    }

    private fun barLp(width: Int, weight: Float = 0f): LinearLayout.LayoutParams {
        val lp = LinearLayout.LayoutParams(width, WRAP, weight)
        lp.setMargins(dp(4), 0, dp(4), 0)
        return lp
    }

    private fun buildToolbar(): View {
        val bar = LinearLayout(context)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setBackgroundColor(BAR)
        bar.setPadding(dp(8), dp(6), dp(8), dp(6))

        bar.addView(button("🏠") { showLauncher() }, barLp(WRAP))
        bar.addView(button("◀") {
            if (launcherHost.visibility == View.GONE && web.canGoBack()) web.goBack() else showLauncher()
        }, barLp(WRAP))
        bar.addView(button("▶") {
            if (web.canGoForward()) {
                showWeb()
                web.goForward()
            }
        }, barLp(WRAP))
        bar.addView(button("⟳") {
            if (launcherHost.visibility == View.GONE) web.reload()
        }, barLp(WRAP))

        urlLabel = TextView(context)
        urlLabel.text = HINT
        urlLabel.setTextColor(0xFFCBD5E1.toInt())
        urlLabel.textSize = 18f
        urlLabel.isSingleLine = true
        urlLabel.ellipsize = TextUtils.TruncateAt.END
        urlLabel.gravity = Gravity.CENTER_VERTICAL
        urlLabel.setPadding(dp(16), 0, dp(16), 0)
        urlLabel.minHeight = dp(52)
        urlLabel.background = round(INPUT_BG, dp(14))
        urlLabel.setOnClickListener { openKeyboard() }
        bar.addView(urlLabel, barLp(0, 1f))

        bar.addView(button("🔍") { openKeyboard() }, barLp(WRAP))
        desktopBtn = button(if (desktop) "🖥️" else "📱") { toggleDesktop() }
        bar.addView(desktopBtn, barLp(WRAP))
        bar.addView(button("A−") { changeZoom(-10) }, barLp(WRAP))
        bar.addView(button("A+") { changeZoom(10) }, barLp(WRAP))
        return bar
    }

    // ---------------------------------------------------------------- launcher

    private fun buildLauncher(): ScrollView {
        val sv = ScrollView(context)
        sv.setBackgroundColor(BG)

        val col = LinearLayout(context)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(12), dp(16), dp(24))

        val title = TextView(context)
        title.text = "CarDeck – chọn ứng dụng"
        title.textSize = 26f
        title.setTextColor(Color.WHITE)
        col.addView(title)

        val warn = TextView(context)
        warn.text = "⚠️ Chỉ xem khi xe đã dừng / đỗ an toàn."
        warn.textSize = 16f
        warn.setTextColor(0xFFFBBF24.toInt())
        warn.setPadding(0, dp(4), 0, dp(12))
        col.addView(warn)

        val tiles = Store.tiles()
        val cols = maxOf(3, context.resources.displayMetrics.widthPixels / dp(220))
        var i = 0
        while (i < tiles.size) {
            val row = LinearLayout(context)
            row.orientation = LinearLayout.HORIZONTAL
            for (c in 0 until cols) {
                val idx = i + c
                val lp = LinearLayout.LayoutParams(0, WRAP, 1f)
                lp.setMargins(dp(6), dp(6), dp(6), dp(6))
                if (idx < tiles.size) {
                    row.addView(buildTile(tiles[idx]), lp)
                } else {
                    row.addView(View(context), lp)
                }
            }
            col.addView(row)
            i += cols
        }
        sv.addView(col)
        return sv
    }

    private fun buildTile(t: Tile): View {
        val box = LinearLayout(context)
        box.orientation = LinearLayout.VERTICAL
        box.gravity = Gravity.CENTER
        box.setPadding(dp(8), dp(20), dp(8), dp(20))
        box.background = round(CARD, dp(20))

        val icon = TextView(context)
        icon.text = t.emoji
        icon.textSize = 44f
        icon.gravity = Gravity.CENTER
        box.addView(icon, LinearLayout.LayoutParams(MATCH, WRAP))

        val name = TextView(context)
        name.text = t.name
        name.textSize = 20f
        name.setTextColor(Color.WHITE)
        name.gravity = Gravity.CENTER
        name.isSingleLine = true
        box.addView(name, LinearLayout.LayoutParams(MATCH, WRAP))

        box.setOnClickListener { load(t.url) }
        return box
    }

    private fun showLauncher() {
        closeKeyboard()
        launcherHost.removeAllViews()
        val s = buildLauncher()
        launcherScroll = s
        launcherHost.addView(s, FrameLayout.LayoutParams(MATCH, MATCH))
        launcherHost.visibility = View.VISIBLE
        web.visibility = View.GONE
        urlLabel.text = HINT
    }

    private fun showWeb() {
        launcherHost.visibility = View.GONE
        web.visibility = View.VISIBLE
    }

    private fun load(url: String) {
        closeKeyboard()
        showWeb()
        web.loadUrl(url)
    }

    // ---------------------------------------------------------------- trình duyệt

    private fun buildWebView(): WebView {
        val w = WebView(context)
        w.setBackgroundColor(Color.BLACK)

        val s = w.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.mediaPlaybackRequiresUserGesture = false
        s.useWideViewPort = true
        s.setSupportZoom(false)
        s.textZoom = Store.textZoom
        s.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        applyUserAgent(w)

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true)

        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val scheme = request?.url?.scheme ?: return false
                val ok = scheme == "http" || scheme == "https" || scheme == "about" ||
                    scheme == "data" || scheme == "blob" || scheme == "javascript"
                return !ok
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (url == null || url == "about:blank") return
                Store.lastUrl = url
                val title = view?.title
                urlLabel.text = if (!title.isNullOrBlank()) title else url
            }
        }

        w.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: WebChromeClient.CustomViewCallback?) {
                if (view == null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customCb = callback
                fullscreenHost.removeAllViews()
                fullscreenHost.addView(view, FrameLayout.LayoutParams(MATCH, MATCH))
                val lp = FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP or Gravity.START)
                lp.setMargins(dp(16), dp(16), 0, 0)
                fullscreenHost.addView(fsClose, lp)
                fullscreenHost.visibility = View.VISIBLE
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }
        }
        return w
    }

    private fun exitFullscreen() {
        val cb = customCb
        customCb = null
        fullscreenHost.visibility = View.GONE
        fullscreenHost.removeAllViews()
        cb?.onCustomViewHidden()
    }

    private fun applyUserAgent(w: WebView) {
        val def = WebSettings.getDefaultUserAgent(context)
        // Bỏ "; wv" và "Version/4.0" để giống Chrome thường, nhiều web chạy tốt hơn.
        val mobile = def.replace("; wv", "").replace(" Version/4.0", "")
        val desk = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/126.0.0.0 Safari/537.36"
        w.settings.userAgentString = if (desktop) desk else mobile
        w.settings.loadWithOverviewMode = desktop
    }

    private fun toggleDesktop() {
        desktop = !desktop
        Store.desktopMode = desktop
        desktopBtn.text = if (desktop) "🖥️" else "📱"
        applyUserAgent(web)
        if (launcherHost.visibility == View.GONE) web.reload()
    }

    private fun changeZoom(delta: Int) {
        val z = (Store.textZoom + delta).coerceIn(50, 250)
        Store.textZoom = z
        web.settings.textZoom = z
    }

    // ---------------------------------------------------------------- bàn phím

    private fun keyLp(weight: Float): LinearLayout.LayoutParams {
        val lp = LinearLayout.LayoutParams(0, dp(50), weight)
        lp.setMargins(dp(3), dp(3), dp(3), dp(3))
        return lp
    }

    private fun key(label: String, onClick: () -> Unit): TextView {
        val k = button(label, onClick)
        k.textSize = 20f
        k.minWidth = 0
        k.minHeight = 0
        k.isSingleLine = true
        k.setPadding(dp(4), 0, dp(4), 0)
        return k
    }

    private fun buildKeyboard(): LinearLayout {
        val kb = LinearLayout(context)
        kb.orientation = LinearLayout.VERTICAL
        kb.setBackgroundColor(0xF2111827.toInt())
        kb.setPadding(dp(10), dp(10), dp(10), dp(10))
        kb.visibility = View.GONE

        kbText = TextView(context)
        kbText.textSize = 24f
        kbText.setTextColor(Color.WHITE)
        kbText.setPadding(dp(16), dp(10), dp(16), dp(10))
        kbText.minHeight = dp(56)
        kbText.isSingleLine = true
        kbText.ellipsize = TextUtils.TruncateAt.START
        kbText.background = round(INPUT_BG, dp(12))
        kb.addView(kbText, LinearLayout.LayoutParams(MATCH, WRAP))

        val rows = listOf("1234567890", "qwertyuiop", "asdfghjkl-", "zxcvbnm./:")
        for (r in rows) {
            val row = LinearLayout(context)
            row.orientation = LinearLayout.HORIZONTAL
            for (ch in r) {
                val s = ch.toString()
                row.addView(key(s) { typeChar(s) }, keyLp(1f))
            }
            kb.addView(row, LinearLayout.LayoutParams(MATCH, WRAP))
        }

        val act = LinearLayout(context)
        act.orientation = LinearLayout.HORIZONTAL
        act.addView(key("✕") { closeKeyboard() }, keyLp(1f))
        act.addView(key("⌫") { backspace() }, keyLp(1f))
        act.addView(key("Cách") { typeChar(" ") }, keyLp(2f))
        act.addView(key("▶ YouTube") { submit(Engine.YOUTUBE) }, keyLp(2.5f))
        act.addView(key("🔍 Google") { submit(Engine.GOOGLE) }, keyLp(2.5f))
        act.addView(key("Mở web") { submit(null) }, keyLp(2f))
        kb.addView(act, LinearLayout.LayoutParams(MATCH, WRAP))
        return kb
    }

    private fun refreshKb() {
        kbText.text = kbBuf.toString() + "▏"
    }

    private fun openKeyboard() {
        kbBuf.setLength(0)
        refreshKb()
        keyboard.visibility = View.VISIBLE
    }

    private fun closeKeyboard() {
        if (::keyboard.isInitialized) keyboard.visibility = View.GONE
    }

    private fun typeChar(s: String) {
        kbBuf.append(s)
        refreshKb()
    }

    private fun backspace() {
        if (kbBuf.isNotEmpty()) kbBuf.setLength(kbBuf.length - 1)
        refreshKb()
    }

    private fun submit(engine: Engine?) {
        val q = kbBuf.toString().trim()
        if (q.isEmpty()) return
        val url = if (engine == null) Urls.resolve(q, Engine.GOOGLE) else Urls.search(q, engine)
        load(url)
    }

    // ---------------------------------------------------------------- cảm ứng từ màn hình xe

    /** Android Auto gửi toạ độ chạm; ta tạo lại sự kiện chạm và đưa vào giao diện. */
    fun tap(x: Float, y: Float) {
        val decor = window?.decorView ?: return
        val t = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0)
        down.source = InputDevice.SOURCE_TOUCHSCREEN
        decor.dispatchTouchEvent(down)
        down.recycle()
        handler.postDelayed({
            val t2 = SystemClock.uptimeMillis()
            val up = MotionEvent.obtain(t, t2, MotionEvent.ACTION_UP, x, y, 0)
            up.source = InputDevice.SOURCE_TOUCHSCREEN
            decor.dispatchTouchEvent(up)
            up.recycle()
        }, 60)
    }

    private fun sign(): Int = if (Store.invertScroll) -1 else 1

    fun scroll(dx: Float, dy: Float) {
        if (keyboard.visibility == View.VISIBLE || fullscreenHost.visibility == View.VISIBLE) return
        val s = sign()
        if (launcherHost.visibility == View.VISIBLE) {
            launcherScroll?.scrollBy(0, (dy * s).toInt())
        } else {
            web.scrollBy((dx * s).toInt(), (dy * s).toInt())
        }
    }

    fun fling(vx: Float, vy: Float) {
        if (keyboard.visibility == View.VISIBLE || fullscreenHost.visibility == View.VISIBLE) return
        val s = sign()
        if (launcherHost.visibility == View.VISIBLE) {
            launcherScroll?.fling((-vy * s).toInt())
        } else {
            web.flingScroll((-vx * s).toInt(), (-vy * s).toInt())
        }
    }
}
