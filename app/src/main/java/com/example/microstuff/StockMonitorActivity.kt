package com.example.microstuff

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.microstuff.model.Product
import com.example.microstuff.model.StockStatus
import android.content.DialogInterface
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class StockMonitorActivity : AppCompatActivity() {

    private enum class Tab { RESTOCK, ALL }

    private var currentTab = Tab.RESTOCK
    private lateinit var adapter: StockAdapter
    private lateinit var tabRestock: TextView
    private lateinit var tabAll: TextView
    private lateinit var tabHistory: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_stock_monitor)
        val bottomBar = findViewById<View>(R.id.bottomBarContainer)
        val bottomBarPad = bottomBar.paddingBottom
        val scroll = findViewById<View>(R.id.scrollContent)
        bottomBar.addOnLayoutChangeListener { _, _, top, _, bottom, _, _, _, _ ->
            val barHeight = bottom - top
            if (scroll.paddingBottom != barHeight) {
                scroll.setPadding(scroll.paddingLeft, scroll.paddingTop, scroll.paddingRight, barHeight)
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            bottomBar.setPadding(
                bottomBar.paddingLeft, bottomBar.paddingTop,
                bottomBar.paddingRight, bottomBarPad + systemBars.bottom
            )
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        tabRestock = findViewById(R.id.tabRestock)
        tabAll = findViewById(R.id.tabAll)
        tabHistory = findViewById(R.id.tabHistory)

        tabRestock.setOnClickListener { selectTab(Tab.RESTOCK) }
        tabAll.setOnClickListener { selectTab(Tab.ALL) }
        tabHistory.setOnClickListener {
            Toast.makeText(this, "Riwayat Mutasi tersedia setelah database terhubung", Toast.LENGTH_SHORT).show()
        }

        adapter = StockAdapter { product -> onRestockClicked(product) }
        findViewById<RecyclerView>(R.id.rvStock).apply {
            layoutManager = LinearLayoutManager(this@StockMonitorActivity)
            adapter = this@StockMonitorActivity.adapter
        }

        findViewById<View>(R.id.btnPurchaseNote).setOnClickListener { showPurchaseNote() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun selectTab(tab: Tab) {
        currentTab = tab
        refresh()
    }

    private fun onRestockClicked(product: Product) {
        val view = layoutInflater.inflate(R.layout.dialog_restock, null)
        val til = view.findViewById<TextInputLayout>(R.id.tilRestockQty)
        val et = view.findViewById<TextInputEditText>(R.id.etRestockQty)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Restock ${product.name}")
            .setMessage("Stok saat ini: ${product.stock} ${product.unit.substringBefore(" /").lowercase()}")
            .setView(view)
            .setPositiveButton("Tambah", null)   // diisi di bawah supaya dialog tidak langsung tertutup
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val qty = et.text.toString().trim().toIntOrNull()
                if (qty == null || qty <= 0) {
                    til.error = "Masukkan jumlah lebih dari 0"
                    return@setOnClickListener
                }
                ProductRepository.update(product.copy(stock = product.stock + qty))
                dialog.dismiss()
                Toast.makeText(this, "Stok ${product.name} +$qty", Toast.LENGTH_SHORT).show()
                refresh()
            }
        }
        dialog.show()
    }

    private fun showPurchaseNote() {
        val needs = ProductRepository.all()
            .filter { it.status != StockStatus.TERSEDIA }
            .sortedBy { it.stock }

        if (needs.isEmpty()) {
            Toast.makeText(this, "Tidak ada produk yang perlu dikulak", Toast.LENGTH_SHORT).show()
            return
        }

        val message = needs.joinToString("\n") {
            "• ${it.name}: stok ${it.stock} (min ${it.lowStockThreshold})"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Catatan Kulakan")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun refresh() {
        val products = ProductRepository.all()
        val habis = products.filter { it.status == StockStatus.HABIS }
        val menipis = products
            .filter { it.status == StockStatus.MENIPIS || it.status == StockStatus.KRITIS }
            .sortedBy { it.stock }
        val aman = products.count { it.status == StockStatus.TERSEDIA }

        findViewById<TextView>(R.id.tvCountSafe).text = aman.toString()
        findViewById<TextView>(R.id.tvCountLow).text = menipis.size.toString()
        findViewById<TextView>(R.id.tvCountOut).text = habis.size.toString()

        tabRestock.text = "Restock Segera (${habis.size + menipis.size})"
        tabAll.text = "Semua (${products.size})"
        val critical = habis.size + menipis.size
        findViewById<TextView>(R.id.tvCriticalCount).text = "$critical Produk Kritis"
        findViewById<View>(R.id.cardRestockBar).visibility =
            if (critical > 0) View.VISIBLE else View.GONE
        styleTabs()

        val rows = mutableListOf<StockRow>()
        when (currentTab) {
            Tab.RESTOCK -> {
                if (habis.isNotEmpty()) {
                    rows += StockRow.Header("Kritis: Stok Habis", "${habis.size} Barang", StockRow.Level.CRITICAL)
                    habis.forEach { rows += StockRow.Item(it) }
                }
                if (menipis.isNotEmpty()) {
                    rows += StockRow.Header("Peringatan: Stok Menipis", "Di Bawah Batas Min", StockRow.Level.WARNING)
                    menipis.forEach { rows += StockRow.Item(it) }
                }
            }
            Tab.ALL -> {
                rows += StockRow.Header("Semua Produk", "${products.size} Barang", StockRow.Level.NEUTRAL)
                products.sortedBy { it.stock }.forEach { rows += StockRow.Item(it) }
            }
        }
        adapter.submit(rows)
        findViewById<View>(R.id.tvEmpty).visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun styleTabs() {
        listOf(tabRestock to Tab.RESTOCK, tabAll to Tab.ALL).forEach { (tv, tab) ->
            if (tab == currentTab) {
                tv.setBackgroundResource(R.drawable.bg_badge)
                tv.backgroundTintList = ColorStateList.valueOf(color(R.color.white))
                tv.setTextColor(color(R.color.navy))
            } else {
                tv.background = null
                tv.setTextColor(color(R.color.text_secondary))
            }
        }
    }

    private fun color(id: Int) = ContextCompat.getColor(this, id)

    companion object {
        fun newIntent(context: Context) = Intent(context, StockMonitorActivity::class.java)
    }
}