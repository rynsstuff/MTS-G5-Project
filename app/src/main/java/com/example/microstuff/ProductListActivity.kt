package com.example.microstuff

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProductListActivity : AppCompatActivity() {
    private enum class SortOption(val label: String, val comparator: Comparator<Product>){
        STOCK_ASC("Stok Terendah", compareBy<Product>{ it.stock }),
        STOCK_DESC("Stok Tertinggi", compareByDescending<Product>{ it.stock }),
        NAME("Nama A-Z", compareBy<Product>{ it.name.lowercase() }),
        PRICE_ASC("Harga Terendah", compareBy<Product>{ it.price }),
        PRICE_DESC("Harga Tertinggi", compareByDescending<Product>{ it.price }),
    }

    private val allProducts = listOf(
        Product(1, "Indomie Goreng Spesial", "IDM-001", "Makanan & Mie", 3500, 25),
        Product(2, "Aqua 600ml Dingin", "AQU-600", "Minuman", 4000, 8),
        Product(3, "Kopi Kapal Api Sachet", "KPL-010", "Minuman", 5000, 3),
        Product(4, "Teh Botol Sosro 450ml", "TBS-450", "Minuman", 5000, 15),
        Product(5, "Minyak Goreng SunCo 2L", "SNC-002", "Sembako", 38500, 0),
        Product(6, "Gula Pasir Gulaku 1kg", "GLK-1KG", "Sembako", 18000, 12)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_product_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}