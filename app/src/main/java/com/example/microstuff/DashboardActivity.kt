package com.example.microstuff

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboardRoot)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<TextView>(R.id.dashboardDate).text =
            "▣  " + SimpleDateFormat("EEEE, d MMM yyyy", Locale("id", "ID")).format(Date())

        findViewById<View>(R.id.notificationButton).setOnClickListener {
            showMessage("Tidak ada notifikasi baru")
        }
        findViewById<View>(R.id.actionAddProduct).setOnClickListener {
            showMessage("Fitur tambah produk")
        }
        findViewById<View>(R.id.actionNewTransaction).setOnClickListener {
            showMessage("Fitur transaksi baru")
        }
        findViewById<View>(R.id.actionCheckStock).setOnClickListener {
            showMessage("Menampilkan stok barang")
        }
        findViewById<View>(R.id.stockSeeAll).setOnClickListener {
            showMessage("Daftar stok menipis")
        }
        findViewById<View>(R.id.transactionSeeAll).setOnClickListener {
            showMessage("Riwayat transaksi")
        }

        listOf(R.id.restockCoffee, R.id.restockWater, R.id.restockNoodles).forEach { id ->
            findViewById<View>(id).setOnClickListener {
                showMessage("Fitur restock")
            }
        }

        findViewById<View>(R.id.navProducts).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            })
        }
        findViewById<View>(R.id.navCashier).setOnClickListener {
            startActivity(Intent(this, KasirActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            })
        }
        findViewById<View>(R.id.navReports).setOnClickListener {
            showMessage("Menu ini belum tersedia")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
