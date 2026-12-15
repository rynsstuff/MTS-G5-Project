package com.example.microstuff

import android.os.Bundle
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
import com.example.microstuff.model.Product
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.example.microstuff.model.StockStatus
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProductListActivity : AppCompatActivity() {
    private enum class SortOption(val label: String, val comparator: Comparator<Product>) {
        STOCK_ASC("Stok Terendah", compareBy<Product> { it.stock }),
        STOCK_DESC("Stok Tertinggi", compareByDescending<Product> { it.stock }),
        NAME("Nama A-Z", compareBy<Product> { it.name.lowercase() }),
        PRICE_ASC("Harga Terendah", compareBy<Product> { it.price }),
        PRICE_DESC("Harga Tertinggi", compareByDescending<Product> { it.price }),
    }

    private var allProducts: List<Product> = emptyList()
    private var selectedCategory: String? = null
    private var query = ""
    private var sort = SortOption.STOCK_ASC
    private var rebuildingChips = false
    private lateinit var adapter: ProductAdapter
    private lateinit var tvSort: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_product_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        tvSort = findViewById(R.id.tvSort)

        setupRecycler()
        setupSearch()
        setupChipListener()
        setupSort()
        setupBottomNav()

        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener {
            startActivity(ProductFormActivity.newIntent(this))
        }

        findViewById<View>(R.id.tvOutOfStock).setOnClickListener {
            startActivity(StockMonitorActivity.newIntent(this))
        }
    }

    override fun onResume(){
        super.onResume()
        refresh()
    }

    private fun refresh(){
        allProducts = ProductRepository.all()
        setupHeaderCounts()
        rebuildChips()
        applyFilters()
    }

    private fun confirmDelete(product: Product){
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus produk?")
            .setMessage("\"${product.name}\" akan dihapus permanen. Yakin?")
            .setPositiveButton("Hapus") {_, _ ->
                ProductRepository.delete(product.id)
                refresh()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupHeaderCounts() {
        findViewById<TextView>(R.id.tvActiveCount).text = "${allProducts.count { it.isActive }} Aktif"

        val habis = allProducts.count { it.status == StockStatus.HABIS }
        val tvOut = findViewById<TextView>(R.id.tvOutOfStock)
        tvOut.text = "● $habis Habis Total"
        tvOut.visibility = if (habis > 0) View.VISIBLE else View.GONE
    }

    private fun setupRecycler() {
        adapter = ProductAdapter { product, anchor ->
            PopupMenu(this, anchor).apply {
                menu.add(0, 0, 0,"Edit")
                menu.add(0, 1, 1, "Hapus")
                setOnMenuItemClickListener {
                    when (it.itemId){
                        0 -> startActivity(ProductFormActivity.newIntent(this@ProductListActivity, product.id))
                        1 -> confirmDelete(product)
                    }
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

    private fun setupChipListener() {
        findViewById<ChipGroup>(R.id.chipGroup).setOnCheckedStateChangeListener { g, ids ->
            if (rebuildingChips) return@setOnCheckedStateChangeListener
            val chip = ids.firstOrNull()?.let {g.findViewById<Chip>(it)}
            selectedCategory = chip?.tag as? String
            applyFilters()
        }
    }

    private fun rebuildChips(){
        val group = findViewById<ChipGroup>(R.id.chipGroup)
        val keep = selectedCategory
        rebuildingChips = true
        group.removeAllViews()

        fun addChip(label: String, category: String?): Chip {
            val chip = layoutInflater.inflate(R.layout.item_chip, group, false) as Chip
            chip.id = View.generateViewId()
            chip.text = label
            chip.tag = category
            group.addView(chip)
            return chip
        }

        val first = addChip("Semua (${allProducts.size})", null)
        var toCheck = first
        allProducts.groupingBy { it.category }.eachCount().forEach { (cat, count) ->
            val chip = addChip("$cat ($count)", cat)
            if (cat == keep) toCheck = chip
        }
        rebuildingChips = false
        group.check(toCheck.id)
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
        BottomNav.setup(this, NavTab.PRODUCT)
    }

    private fun applyFilters(){
        val result = allProducts.filter { p -> (selectedCategory == null || p.category == selectedCategory) &&
                (query.isEmpty() || p.name.contains(query, ignoreCase = true) ||
                p.barcode.contains(query, ignoreCase = true))
        }.sortedWith(sort.comparator)
        adapter.submitList(result)
    }
}
