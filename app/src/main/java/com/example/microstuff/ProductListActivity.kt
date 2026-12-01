package com.example.microstuff

import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class ProductListActivity : AppCompatActivity() {
    private enum class SortOption(val label: String, val comparator: Comparator<Product>) {
        STOCK_ASC("Stok Terendah", compareBy<Product> { it.stock }),
        STOCK_DESC("Stok Tertinggi", compareByDescending<Product> { it.stock }),
        NAME("Nama A-Z", compareBy<Product> { it.name.lowercase() }),
        PRICE_ASC("Harga Terendah", compareBy<Product> { it.price }),
        PRICE_DESC("Harga Tertinggi", compareByDescending<Product> { it.price }),
    }

    private val allProducts = listOf(
        Product(1, "Indomie Goreng Spesial", "IDM-001", "Makanan & Mie", 3500, 25),
        Product(2, "Aqua 600ml Dingin", "AQU-600", "Minuman", 4000, 8),
        Product(3, "Kopi Kapal Api Sachet", "KPL-010", "Minuman", 5000, 3),
        Product(4, "Teh Botol Sosro 450ml", "TBS-450", "Minuman", 5000, 15),
        Product(5, "Minyak Goreng SunCo 2L", "SNC-002", "Sembako", 38500, 0),
        Product(6, "Gula Pasir Gulaku 1kg", "GLK-1KG", "Sembako", 18000, 12)
    )
    private var selectedCategory: String? = null
    private var query = ""
    private var sort = SortOption.STOCK_ASC

    private lateinit var adapter: ProductAdapter
    private lateinit var tvSort: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_product_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvSort = findViewById(R.id.tvSort)

        setupHeaderCounts()
        setupRecycler()
        setupSearch()
        setupChips()
        setupSort()
        setupBottomNav()

        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener {
            Toast.makeText(this, "Tambah Produk", Toast.LENGTH_SHORT).show()
        }
        applyFilters()
    }

    private fun setupHeaderCounts() {
        findViewById<TextView>(R.id.tvActiveCount).text = "${allProducts.size} Aktif"

        val habis = allProducts.count { it.status == StockStatus.HABIS }
        val tvOut = findViewById<TextView>(R.id.tvOutOfStock)
        tvOut.text = "● $habis Habis Total"
        tvOut.visibility = if (habis > 0) View.VISIBLE else View.GONE
    }

    private fun setupRecycler() {
        adapter = ProductAdapter { product, anchor ->
            PopupMenu(this, anchor).apply {
                menu.add("Edit")
                menu.add("Hapus")
                setOnMenuItemClickListener {
                    Toast.makeText(
                        this@ProductListActivity,
                        "${it.title} ${product.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
                show()
            }
        }
        findViewById<RecyclerView>(R.id.rvProducts).apply{
            layoutManager = LinearLayoutManager(this@ProductListActivity)
            adapter = this@ProductListActivity.adapter
        }
    }

    private fun setupSearch(){
        findViewById<EditText>(R.id.etSearch).doAfterTextChanged {
            query = it?.toString().orEmpty().trim()
            applyFilters()
        }
    }

    private fun setupChips() {
        val group = findViewById<ChipGroup>(R.id.chipGroup)

        fun addChip(label: String, category: String?): Chip {
            val chip = layoutInflater.inflate(R.layout.item_chip, group, false) as Chip
            chip.id = View.generateViewId()
            chip.text = label
            chip.tag = category
            group.addView(chip)
            return chip
        }

        val first = addChip("Semua (${allProducts.size})", null)
        allProducts.groupingBy{ it.category }.eachCount().forEach{
                (cat, count) -> addChip("$cat ($count)", cat)
        }
        first.isChecked = true

        group.setOnCheckedStateChangeListener { g, ids ->
            val chip = ids.firstOrNull()?.let {g.findViewById<Chip>(it)}
            selectedCategory = chip?.tag as? String
            applyFilters()
        }
    }

    private fun setupSort(){
        updateSortLabel()
        findViewById<View>(R.id.cardSort).setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                SortOption.entries.forEachIndexed { i, opt -> menu.add(0, i, i, opt.label)  }
                setOnMenuItemClickListener {
                    sort = SortOption.entries[it.itemId]
                    updateSortLabel()
                    applyFilters()
                    true
                }
                show()
            }
        }
    }

    private fun updateSortLabel(){
        tvSort.text = "Urutan: ${sort.label}"

    }

    private fun setupBottomNav() {
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        nav.selectedItemId = R.id.nav_product
        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_product -> true
                R.id.nav_home -> {
                    startActivity(Intent(this, DashboardActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    })
                    true
                }
                R.id.nav_kasir -> {
                    startActivity(Intent(this, KasirActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    })
                    true
                }
                else -> {
                    Toast.makeText(this, "${item.title} belum tersedia", Toast.LENGTH_SHORT).show()
                    false
                }
            }
        }
    }

    private fun applyFilters(){
        val result = allProducts.filter { p -> (selectedCategory == null || p.category == selectedCategory) &&
                (query.isEmpty() || p.name.contains(query, ignoreCase = true) ||
                p.sku.contains(query, ignoreCase = true))
        }.sortedWith(sort.comparator)
        adapter.submitList(result)
    }
}
