package com.taqwim.khira

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private var current: KhiraItem? = null
    private lateinit var prefs: SharedPreferences
    private var showFullPage = false

    private lateinit var landingLayout: LinearLayout
    private lateinit var resultLayout: LinearLayout
    private lateinit var tvAyah: TextView
    private lateinit var tvSurahInfo: TextView
    private lateinit var tvKhiraKeyword: TextView
    private lateinit var tvKhira: TextView
    private lateinit var tvTijaraKeyword: TextView
    private lateinit var tvTijara: TextView
    private lateinit var tvZawajKeyword: TextView
    private lateinit var tvZawaj: TextView
    private lateinit var etPage: EditText
    private lateinit var tvFullPageText: TextView
    private lateinit var fullPageCard: MaterialCardView
    private lateinit var btnTabAyah: MaterialButton
    private lateinit var btnTabFullPage: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = getSharedPreferences("khira_history", MODE_PRIVATE)

        landingLayout = findViewById(R.id.landingLayout)
        resultLayout = findViewById(R.id.resultLayout)
        tvAyah = findViewById(R.id.tvAyah)
        tvSurahInfo = findViewById(R.id.tvSurahInfo)
        tvKhiraKeyword = findViewById(R.id.tvKhiraKeyword)
        tvKhira = findViewById(R.id.tvKhira)
        tvTijaraKeyword = findViewById(R.id.tvTijaraKeyword)
        tvTijara = findViewById(R.id.tvTijara)
        tvZawajKeyword = findViewById(R.id.tvZawajKeyword)
        tvZawaj = findViewById(R.id.tvZawaj)
        etPage = findViewById(R.id.etPage)
        tvFullPageText = findViewById(R.id.tvFullPageText)
        fullPageCard = findViewById(R.id.fullPageCard)
        btnTabAyah = findViewById(R.id.btnTabAyah)
        btnTabFullPage = findViewById(R.id.btnTabFullPage)

        findViewById<Button>(R.id.btnKhira).setOnClickListener { doKhira() }
        findViewById<Button>(R.id.btnNewKhira).setOnClickListener { doKhira() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { toLanding() }
        findViewById<Button>(R.id.btnShare).setOnClickListener { shareResult() }
        findViewById<Button>(R.id.btnHistory).setOnClickListener { showHistory() }
        findViewById<Button>(R.id.btnHistory2).setOnClickListener { showHistory() }
        findViewById<Button>(R.id.btnSearch).setOnClickListener { searchByPage() }
        findViewById<Button>(R.id.btnClearHistory).setOnClickListener { clearHistory() }
        btnTabAyah.setOnClickListener { setTab(false) }
        btnTabFullPage.setOnClickListener { setTab(true) }
    }

    private fun setTab(full: Boolean) {
        showFullPage = full
        if (full) {
            fullPageCard.visibility = View.VISIBLE
            btnTabFullPage.setBackgroundColor(Color.parseColor("#1E3A1E"))
            btnTabFullPage.setTextColor(Color.WHITE)
            btnTabAyah.setBackgroundColor(Color.parseColor("#FFF8E7"))
            btnTabAyah.setTextColor(Color.parseColor("#1E3A1E"))
        } else {
            fullPageCard.visibility = View.GONE
            btnTabAyah.setBackgroundColor(Color.parseColor("#1E3A1E"))
            btnTabAyah.setTextColor(Color.WHITE)
            btnTabFullPage.setBackgroundColor(Color.parseColor("#FFF8E7"))
            btnTabFullPage.setTextColor(Color.parseColor("#1E3A1E"))
        }
    }

    private fun doKhira() {
        if (KhiraData.items.isEmpty()) return
        val idx = Random.nextInt(KhiraData.items.size)
        val item = KhiraData.items[idx]
        current = item
        renderResult(item)
        saveHistory(item)
        landingLayout.visibility = View.GONE
        resultLayout.visibility = View.VISIBLE
    }

    private fun renderResult(item: KhiraItem) {
        tvAyah.text = "﴿ ${item.ayahText} ﴾"
        tvSurahInfo.text = "سورة ${item.surah} - الآية ${item.ayahNumber} - صفحة ${item.page}"
        tvFullPageText.text = item.fullPageText
        tvKhiraKeyword.text = item.khiraKeyword
        tvKhira.text = item.khira
        tvTijaraKeyword.text = item.tijaraKeyword
        tvTijara.text = item.tijara
        tvZawajKeyword.text = item.zawajKeyword
        tvZawaj.text = item.zawaj
        try {
            tvKhiraKeyword.setBackgroundColor(Color.parseColor(item.khiraColorHex))
            tvTijaraKeyword.setBackgroundColor(Color.parseColor(item.tijaraColorHex))
            tvZawajKeyword.setBackgroundColor(Color.parseColor(item.zawajColorHex))
        } catch (e: Exception) {
        }
        setTab(false)
    }

    private fun saveHistory(item: KhiraItem) {
        val old = prefs.getString("history_pages", "") ?: ""
        val list = old.split(",").filter { it.isNotBlank() }.toMutableList()
        list.add(0, item.page.toString())
        val trimmed = list.take(100).joinToString(",")
        prefs.edit().putString("history_pages", trimmed).apply()
    }

    private fun getHistoryItems(): List<KhiraItem> {
        val raw = prefs.getString("history_pages", "") ?: ""
        if (raw.isBlank()) return emptyList()
        val pages = raw.split(",").mapNotNull { it.toIntOrNull() }
        val out = mutableListOf<KhiraItem>()
        for (p in pages) {
            val found = KhiraData.items.firstOrNull { it.page == p }
            if (found != null) out.add(found)
        }
        return out
    }

    private fun showHistory() {
        val items = getHistoryItems()
        if (items.isEmpty()) {
            Toast.makeText(this, "السجل فارغ", Toast.LENGTH_SHORT).show()
            return
        }
        val labels = items.map { "سورة ${it.surah} - الآية ${it.ayahNumber} - صفحة ${it.page}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("السجل • آخر ${items.size} خيرات")
            .setItems(labels) { _, which ->
                val item = items[which]
                current = item
                renderResult(item)
                landingLayout.visibility = View.GONE
                resultLayout.visibility = View.VISIBLE
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun clearHistory() {
        prefs.edit().remove("history_pages").apply()
        Toast.makeText(this, "تم مسح السجل", Toast.LENGTH_SHORT).show()
    }

    private fun searchByPage() {
        val txt = etPage.text.toString().trim()
        val page = txt.toIntOrNull()
        if (page == null) {
            Toast.makeText(this, "اكتب رقم صفحة صحيح", Toast.LENGTH_SHORT).show()
            return
        }
        if (page % 2 == 0) {
            Toast.makeText(this, "أدخل رقم فردي 1-603", Toast.LENGTH_SHORT).show()
            return
        }
        val found = KhiraData.items.firstOrNull { it.page == page }
        if (found == null) {
            Toast.makeText(this, "لا توجد خيرة لهذه الصفحة", Toast.LENGTH_SHORT).show()
            return
        }
        current = found
        renderResult(found)
        saveHistory(found)
        landingLayout.visibility = View.GONE
        resultLayout.visibility = View.VISIBLE
    }

    private fun shareResult() {
        val item = current ?: return
        val text = "الخيرة المباركة\n\n﴿ ${item.ayahText} ﴾\n\nسورة ${item.surah} - الآية ${item.ayahNumber} - صفحة ${item.page}\n\nالعامة [${item.khiraKeyword}]: ${item.khira}\nالتجارة [${item.tijaraKeyword}]: ${item.tijara}\nالزواج [${item.zawajKeyword}]: ${item.zawaj}\n\n— التقويم الشامل —"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "مشاركة الخيرة"))
    }

    private fun toLanding() {
        resultLayout.visibility = View.GONE
        landingLayout.visibility = View.VISIBLE
    }
}
