package com.example.microstuff

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

enum class NavTab(val viewId: Int, val target: Class<out Activity>?) {
    HOME(R.id.navHome, DashboardActivity::class.java),
    PRODUCT(R.id.navProduct, ProductListActivity::class.java),
    KASIR(R.id.navKasir, KasirActivity::class.java),
    REPORT(R.id.navReport, null)   // halaman Laporan belum ada
}

object BottomNav {
    fun setup(activity: Activity, selected: NavTab) {
        val navRoot = activity.findViewById<View>(NavTab.HOME.viewId).parent.parent as View
        ViewCompat.setOnApplyWindowInsetsListener(navRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, bars.bottom)
            insets
        }
        NavTab.entries.forEach { tab ->
            val tabView = activity.findViewById<LinearLayout>(tab.viewId)
            applyStyle(tabView, tab == selected)

            tabView.setOnClickListener {
                val target = tab.target
                when {
                    tab == selected -> Unit
                    target == null -> {
                        val label = (tabView.getChildAt(1) as TextView).text
                        Toast.makeText(activity, "$label belum tersedia", Toast.LENGTH_SHORT).show()
                    }
                    else -> activity.startActivity(
                        Intent(activity, target).apply {
                            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        }
                    )
                }
            }
        }
    }

    private fun applyStyle(tab: LinearLayout, active: Boolean) {
        val ctx = tab.context
        val pill = tab.getChildAt(0) as FrameLayout
        val icon = pill.getChildAt(0) as ImageView
        val label = tab.getChildAt(1) as TextView

        val color = ContextCompat.getColor(ctx, if (active) R.color.rose_active else R.color.text_secondary)
        pill.setBackgroundResource(if (active) R.drawable.bg_pill_pink else 0)
        ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color))
        label.setTextColor(color)
        label.setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
    }
}