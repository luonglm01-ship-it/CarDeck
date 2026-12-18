package com.cardeck.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Màn hình trên điện thoại: hướng dẫn, điều khiển xe từ xa và chỉnh danh sách ứng dụng. */
class MainActivity : Activity() {

    private val reqVoice = 101

    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var tileBox: LinearLayout

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

    private fun label(text: String, size: Float = 15f, bold: Boolean = false): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        if (bold) t.setTypeface(null, Typeface.BOLD)
        t.setPadding(0, dp(6), 0, dp(6))
        return t
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)

        val scroll = ScrollView(this)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(28), dp(16), dp(40))
        scroll.addView(col, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(scroll)

        col.addView(label("CarDeck", 30f, true))
        col.addView(label("Biến màn hình ô tô (Android Auto) thành màn hình thông minh: YouTube, TikTok, Maps, nghe nhạc, xem web…"))
        status = label("")
        col.addView(status)

        // ---- Điều khiển
        col.addView(label("Điều khiển từ điện thoại", 20f, true))
        input = EditText(this)
        input.hint = "Từ khoá tìm trên YouTube hoặc địa chỉ web"
        input.setSingleLine()
        col.addView(input)

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val send = Button(this)
        send.text = "▶ Mở / tìm trên xe"
        send.setOnClickListener { sendToCar(input.text.toString()) }
        val mic = Button(this)
        mic.text = "🎤 Nói"
        mic.setOnClickListener { startVoice() }
        row.addView(send, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f))
        row.addView(mic, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        col.addView(row)
        col.addView(label("Gõ chữ có dấu hay nói tiếng Việt ở đây rất tiện, vì bàn phím trên màn hình xe chỉ gõ không dấu.", 13f))

        // ---- Tuỳ chọn
        col.addView(label("Tuỳ chọn", 20f, true))
        val cbDesktop = CheckBox(this)
        cbDesktop.text = "Giao diện máy tính (trang rộng hơn)"
        cbDesktop.isChecked = Store.desktopMode
        cbDesktop.setOnCheckedChangeListener { _, checked -> Store.desktopMode = checked }
        col.addView(cbDesktop)
        val cbInvert = CheckBox(this)
        cbInvert.text = "Đảo chiều vuốt (bật nếu vuốt trên xe bị ngược)"
        cbInvert.isChecked = Store.invertScroll
        cbInvert.setOnCheckedChangeListener { _, checked -> Store.invertScroll = checked }
        col.addView(cbInvert)

        // ---- Danh sách ứng dụng
        col.addView(label("Ứng dụng hiện trên xe", 20f, true))
        tileBox = LinearLayout(this)
        tileBox.orientation = LinearLayout.VERTICAL
        col.addView(tileBox)

        val eEmoji = EditText(this)
        eEmoji.hint = "Biểu tượng (vd: 🎮)"
        eEmoji.setSingleLine()
        val eName = EditText(this)
        eName.hint = "Tên hiển thị"
        eName.setSingleLine()
        val eUrl = EditText(this)
        eUrl.hint = "Địa chỉ web (vd: https://...)"
        eUrl.setSingleLine()
        col.addView(eEmoji)
        col.addView(eName)
        col.addView(eUrl)

        val addRow = LinearLayout(this)
        addRow.orientation = LinearLayout.HORIZONTAL
        val add = Button(this)
        add.text = "＋ Thêm"
        add.setOnClickListener {
            val name = eName.text.toString().trim()
            var url = eUrl.text.toString().trim()
            if (name.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, "Nhập tên và địa chỉ web", Toast.LENGTH_SHORT).show()
            } else {
                if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://$url"
                val emoji = eEmoji.text.toString().trim().ifEmpty { "🌐" }
                val list = Store.tiles()
                list.add(Tile(emoji, name, url))
                Store.saveTiles(list)
                eEmoji.setText("")
                eName.setText("")
                eUrl.setText("")
                refreshTiles()
            }
        }
        val reset = Button(this)
        reset.text = "Khôi phục mặc định"
        reset.setOnClickListener {
            Store.resetTiles()
            refreshTiles()
        }
        addRow.addView(add, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        addRow.addView(reset, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        col.addView(addRow)
        col.addView(label("Thay đổi có hiệu lực khi bạn bấm 🏠 trên màn hình xe.", 13f))

        // ---- Hướng dẫn
        col.addView(label("Cách bật trên xe", 20f, true))
        col.addView(
            label(
                "1. Mở Android Auto trên điện thoại → kéo xuống dòng \"Phiên bản\" → bấm 10 lần → OK.\n" +
                    "2. Bấm ⋮ góc trên phải → \"Cài đặt dành cho nhà phát triển\" → bật \"Nguồn không xác định\".\n" +
                    "3. Trong Android Auto chọn \"Tuỳ chỉnh trình chạy\" → tích CarDeck.\n" +
                    "4. Kết nối lại với xe, mở lưới ứng dụng trên màn hình xe và chọn CarDeck.\n\n" +
                    "⚠️ Chỉ dùng khi xe đã dừng / đỗ an toàn."
            )
        )

        refreshTiles()
    }

    override fun onResume() {
        super.onResume()
        status.text = if (CarBridge.connected) {
            "✅ CarDeck đang mở trên màn hình xe"
        } else {
            "⚪ Chưa mở CarDeck trên màn hình xe"
        }
    }

    private fun refreshTiles() {
        tileBox.removeAllViews()
        val list = Store.tiles()
        for (i in list.indices) {
            val t = list[i]
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            val tv = TextView(this)
            tv.text = "${t.emoji} ${t.name}\n${t.url}"
            tv.textSize = 14f
            val del = Button(this)
            del.text = "Xoá"
            del.setOnClickListener {
                list.removeAt(i)
                Store.saveTiles(list)
                refreshTiles()
            }
            row.addView(tv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(del)
            tileBox.addView(row)
        }
    }

    private fun sendToCar(text: String) {
        val q = text.trim()
        if (q.isEmpty()) return
        if (!CarBridge.connected) {
            Toast.makeText(this, "Hãy mở CarDeck trên màn hình xe trước", Toast.LENGTH_LONG).show()
            return
        }
        CarBridge.open(q)
        Toast.makeText(this, "Đã gửi lên xe", Toast.LENGTH_SHORT).show()
    }

    private fun startVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
        try {
            startActivityForResult(intent, reqVoice)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Điện thoại chưa hỗ trợ nhận giọng nói", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == reqVoice && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) {
                input.setText(text)
                sendToCar(text)
            }
        }
    }
}
