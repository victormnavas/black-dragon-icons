package com.victor.blackdragonlauncher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private data class LaunchableApp(
        val label: String,
        val packageName: String,
        val className: String,
        val icon: android.graphics.drawable.Drawable
    )

    private val black = Color.rgb(9, 9, 9)
    private val panel = Color.rgb(22, 22, 22)
    private val gold = Color.rgb(214, 173, 85)
    private val cream = Color.rgb(245, 239, 225)
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val apps = mutableListOf<LaunchableApp>()
    private lateinit var root: LinearLayout
    private lateinit var grid: LinearLayout
    private lateinit var search: EditText
    private lateinit var heading: TextView
    private var drawerOpen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = black
        window.navigationBarColor = black
        buildShell()
        loadAppsOnce()
    }

    private fun buildShell() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(12))
            setBackgroundColor(black)
        }
        val brand = TextView(this).apply {
            text = "BLACK DRAGON"
            textSize = 12f
            letterSpacing = 0.24f
            setTextColor(gold)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        root.addView(brand, matchWrap())
        val title = TextView(this).apply {
            text = "Tu espacio. Tu velocidad."
            textSize = 25f
            setTextColor(cream)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setPadding(0, dp(7), 0, dp(18))
        }
        root.addView(title, matchWrap())

        search = EditText(this).apply {
            hint = "Buscar aplicaciones"
            setSingleLine(true)
            textSize = 15f
            setTextColor(cream)
            setHintTextColor(Color.GRAY)
            setPadding(dp(16), 0, dp(16), 0)
            background = rounded(panel, 14)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(18) })

        heading = TextView(this).apply {
            text = "TUS APLICACIONES"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(gold)
            setPadding(2, 0, 0, dp(12))
        }
        root.addView(heading, matchWrap())

        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(grid, android.widget.FrameLayout.LayoutParams(-1, -2))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "◆   BLACK DRAGON LAUNCHER   ◆"
            textSize = 10f
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(130, 111, 75))
            setPadding(0, dp(12), 0, dp(4))
        }
        root.addView(footer, matchWrap())
        search.addTextChangedListener(SimpleTextWatcher { renderApps(it) })
        setContentView(root)
    }

    private fun loadAppsOnce() {
        heading.text = "CARGANDO APLICACIONES…"
        worker.execute {
            val found = packageManager.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                PackageManager.MATCH_ALL
            ).mapNotNull { info ->
                try {
                    val activityInfo = info.activityInfo ?: return@mapNotNull null
                    LaunchableApp(
                        info.loadLabel(packageManager).toString(),
                        activityInfo.packageName,
                        activityInfo.name,
                        info.loadIcon(packageManager)
                    )
                } catch (_: Exception) {
                    null
                }
            }.distinctBy { it.packageName }.sortedBy { it.label.lowercase(Locale.getDefault()) }

            mainHandler.post {
                apps.clear()
                apps.addAll(found)
                heading.text = "TUS APLICACIONES  ·  ${apps.size}"
                renderApps(search.text?.toString().orEmpty())
            }
        }
    }

    private fun renderApps(query: String) {
        if (!::grid.isInitialized) return
        grid.removeAllViews()
        val filtered = if (query.isBlank()) apps else apps.filter {
            it.label.contains(query.trim(), ignoreCase = true)
        }
        filtered.chunked(4).forEach { rowApps ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }
            rowApps.forEach { app ->
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(7), dp(3), dp(10))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { launch(app) }
                }
                val icon = ImageView(this).apply {
                    setImageDrawable(app.icon)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    background = rounded(Color.rgb(34, 31, 25), 20)
                    clipToOutline = true
                    outlineProvider = object : ViewOutlineProvider() {
                        override fun getOutline(view: View, outline: Outline) {
                            outline.setRoundRect(0, 0, view.width, view.height, dp(20).toFloat())
                        }
                    }
                    contentDescription = app.label
                }
                item.addView(icon, LinearLayout.LayoutParams(dp(52), dp(52)))
                val label = TextView(this).apply {
                    text = app.label
                    textSize = 10.5f
                    gravity = Gravity.CENTER
                    maxLines = 2
                    setTextColor(cream)
                    setPadding(0, dp(6), 0, 0)
                }
                item.addView(label, LinearLayout.LayoutParams(-1, dp(34)))
                row.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
            }
            repeat(4 - rowApps.size) {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            }
            grid.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (apps.isEmpty()) "No se encontraron aplicaciones." else "No hay coincidencias."
                setTextColor(Color.LTGRAY)
                textSize = 14f
                setPadding(0, dp(20), 0, dp(20))
            }
            grid.addView(empty)
        }
    }

    private fun launch(app: LaunchableApp) {
        val intent = packageManager.getLaunchIntentForPackage(app.packageName)
            ?: Intent().setClassName(app.packageName, app.className)
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}

private class SimpleTextWatcher(val changed: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        changed(s?.toString().orEmpty())
    }
    override fun afterTextChanged(s: android.text.Editable?) = Unit
}
