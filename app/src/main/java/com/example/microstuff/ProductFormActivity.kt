package com.example.microstuff

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.microstuff.model.Product
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs


class ProductFormActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_PRODUCT_ID = "product_id"

        fun newIntent(context: Context, productId: String? = null): Intent =
            Intent(context, ProductFormActivity::class.java).apply {
                if (productId != null) putExtra(EXTRA_PRODUCT_ID, productId)
            }
    }

    private var editing: Product? = null
    private val rupiah = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

    private lateinit var tilBarcode: TextInputLayout
    private lateinit var tilName: TextInputLayout
    private lateinit var tilCategory: TextInputLayout
    private lateinit var tilUnit: TextInputLayout
    private lateinit var tilPrice: TextInputLayout
    private lateinit var tilThreshold: TextInputLayout

    private lateinit var etBarcode: TextInputEditText
    private lateinit var etName: TextInputEditText
    private lateinit var actCategory: MaterialAutoCompleteTextView
    private lateinit var actUnit: MaterialAutoCompleteTextView
    private lateinit var etPrice: TextInputEditText
    private lateinit var etCost: TextInputEditText
    private lateinit var etStock: EditText
    private lateinit var etThreshold: TextInputEditText
    private lateinit var swActive: MaterialSwitch
    private lateinit var tvMargin: TextView
    private lateinit var ivPhoto: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_product_form)

        // Bagian bawah ikut naik saat keyboard muncul, supaya tombol Simpan tidak tertutup.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            insets
        }

        val productId = intent.getStringExtra(EXTRA_PRODUCT_ID)
        editing = productId?.let { ProductRepository.find(it) }
        if (productId != null && editing == null) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bindViews()
        setupDropdowns()
        setupStepper()
        setupMargin()
        setupActions()

        val product = editing
        if (product != null) showEditMode(product) else showAddMode()
        updateMargin()
    }

    private fun bindViews() {
        tilBarcode = findViewById(R.id.tilBarcode)
        tilName = findViewById(R.id.tilName)
        tilCategory = findViewById(R.id.tilCategory)
        tilUnit = findViewById(R.id.tilUnit)
        tilPrice = findViewById(R.id.tilPrice)
        tilThreshold = findViewById(R.id.tilThreshold)

        etBarcode = findViewById(R.id.etBarcode)
        etName = findViewById(R.id.etName)
        actCategory = findViewById(R.id.actCategory)
        actUnit = findViewById(R.id.actUnit)
        etPrice = findViewById(R.id.etPrice)
        etCost = findViewById(R.id.etCost)
        etStock = findViewById(R.id.etStock)
        etThreshold = findViewById(R.id.etThreshold)
        swActive = findViewById(R.id.swActive)
        tvMargin = findViewById(R.id.tvMargin)
        ivPhoto = findViewById(R.id.ivPhoto)
    }

    private fun setupDropdowns() {
        actCategory.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, ProductRepository.categories())
        )
        actUnit.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, ProductRepository.UNITS)
        )
    }

    private fun setupStepper() {
        findViewById<View>(R.id.btnMinus).setOnClickListener { changeStock(-1) }
        findViewById<View>(R.id.btnPlus).setOnClickListener { changeStock(+1) }
    }

    private fun changeStock(delta: Int) {
        val current = etStock.text.toString().toIntOrNull() ?: 0
        etStock.setText((current + delta).coerceIn(0, 999_999).toString())
        etStock.setSelection(etStock.text.length)
        etStock.error = null
    }

    private fun setupMargin() {
        etPrice.doAfterTextChanged { updateMargin() }
        etCost.doAfterTextChanged { updateMargin() }
    }

    // Margin = harga jual - harga modal, dalam Rupiah dan persen dari harga jual.
    private fun updateMargin() {
        val price = etPrice.text.toString().toIntOrNull() ?: 0
        val cost = etCost.text.toString().toIntOrNull() ?: 0
        if (price <= 0 || cost <= 0) {
            tvMargin.text = "Margin: -"
            tvMargin.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            return
        }
        val margin = price - cost
        val percent = (margin.toLong() * 100 / price).toInt()
        val sign = if (margin >= 0) "+" else "-"
        tvMargin.text = "Margin: ${sign}Rp ${rupiah.format(abs(margin))} ($percent%)"
        tvMargin.setTextColor(
            ContextCompat.getColor(this, if (margin >= 0) R.color.red_700 else R.color.danger_text)
        )
    }

    private fun setupActions() {
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnCancel).setOnClickListener { finish() }
        findViewById<View>(R.id.btnSave).setOnClickListener { save() }

        // Placeholder: foto dan scan barcode dikerjakan setelah Supabase tersambung.
        findViewById<View>(R.id.btnChangePhoto).setOnClickListener {
            Toast.makeText(this, "Fitur ganti foto belum tersedia", Toast.LENGTH_SHORT).show()
        }
        findViewById<View>(R.id.btnScan).setOnClickListener {
            Toast.makeText(this, "Fitur scan barcode belum tersedia", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnDeleteTop).setOnClickListener { confirmDelete() }
        findViewById<View>(R.id.btnDelete).setOnClickListener { confirmDelete() }
    }

    private fun showAddMode() {
        findViewById<TextView>(R.id.tvFormTitle).text = "Tambah Produk Baru"
        findViewById<MaterialButton>(R.id.btnSave).text = "Simpan Produk"
        etStock.setText("0")
        etThreshold.setText("5")
    }

    private fun showEditMode(product: Product) {
        findViewById<TextView>(R.id.tvFormTitle).text = "Edit Produk"
        findViewById<MaterialButton>(R.id.btnSave).text = "Simpan Perubahan"
        findViewById<View>(R.id.layoutEditInfo).visibility = View.VISIBLE
        findViewById<View>(R.id.cardDanger).visibility = View.VISIBLE
        findViewById<TextView>(R.id.tvProductId).text = "ID: ${product.id}"

        etBarcode.setText(product.barcode)
        etName.setText(product.name)
        actCategory.setText(product.category, false)
        actUnit.setText(product.unit, false)
        etPrice.setText(product.price.toString())
        etCost.setText(if (product.costPrice > 0) product.costPrice.toString() else "")
        etStock.setText(product.stock.toString())
        etThreshold.setText(product.lowStockThreshold.toString())
        swActive.isChecked = product.isActive
        if (product.imageRes != 0) ivPhoto.setImageResource(product.imageRes)
    }

    private fun save() {
        val name = etName.text.toString().trim()
        val barcode = etBarcode.text.toString().trim()
        val category = actCategory.text.toString().trim()
        val unit = actUnit.text.toString().trim()
        val price = etPrice.text.toString().toIntOrNull()
        val cost = etCost.text.toString().toIntOrNull() ?: 0
        val stock = etStock.text.toString().toIntOrNull()
        val threshold = etThreshold.text.toString().toIntOrNull()

        tilName.error = if (name.isEmpty()) "Nama produk wajib diisi" else null
        tilBarcode.error =
            if (barcode.isNotEmpty() && ProductRepository.isBarcodeTaken(barcode, editing?.id))
                "Kode ini sudah dipakai produk lain" else null
        tilCategory.error = if (category.isEmpty()) "Pilih kategori produk" else null
        tilUnit.error = if (unit.isEmpty()) "Pilih satuan penjualan" else null
        tilPrice.error = if (price == null || price <= 0) "Harga jual wajib diisi" else null
        tilThreshold.error = if (threshold == null) "Wajib diisi" else null
        etStock.error = if (stock == null) "Wajib diisi" else null

        val valid = listOf(tilName, tilBarcode, tilCategory, tilUnit, tilPrice, tilThreshold)
            .all { it.error == null }
        if (!valid || price == null || stock == null || threshold == null) return

        val id = editing?.id ?: ProductRepository.nextId()
        val finalBarcode = barcode.ifEmpty { id }

        val base = editing ?: Product(id = id, barcode = finalBarcode, name = name, price = price, stock = stock)
        val saved = base.copy(
            barcode = finalBarcode,
            name = name,
            cartName = name,
            price = price,
            stock = stock,
            category = category,
            unit = unit,
            costPrice = cost,
            lowStockThreshold = threshold,
            isActive = swActive.isChecked
        )

        if (editing == null) ProductRepository.add(saved) else ProductRepository.update(saved)
        Toast.makeText(
            this,
            if (editing == null) "Produk ditambahkan" else "Perubahan disimpan",
            Toast.LENGTH_SHORT
        ).show()
        finish()
    }

    private fun confirmDelete() {
        val product = editing ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus produk?")
            .setMessage("\"${product.name}\" akan dihapus permanen dari daftar produk.")
            .setPositiveButton("Hapus") { _, _ ->
                ProductRepository.delete(product.id)
                Toast.makeText(this, "Produk dihapus", Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}