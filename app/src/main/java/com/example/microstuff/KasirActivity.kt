package com.example.microstuff

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.microstuff.adapter.BestSellerAdapter
import com.example.microstuff.adapter.CartAdapter
import com.example.microstuff.model.CartItem
import com.example.microstuff.model.Product
import com.example.microstuff.utils.CurrencyFormatter
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KasirActivity : AppCompatActivity() {

    private lateinit var bestSellerAdapter: BestSellerAdapter
    private lateinit var cartAdapter: CartAdapter

    private val allProducts = mutableListOf<Product>()
    private val cartItems = mutableListOf<CartItem>()

    private var selectedPaymentMethod = "Tunai / Cash"
    private var discountAmount = 0
    private var receivedCash = 0
    private var isExactCashSelected = true
    private var transactionCounter = 25

    // UI References
    private lateinit var tvTransactionNumber: TextView
    private lateinit var tvCartItemBadge: TextView
    private lateinit var tvSummarySubtotal: TextView
    private lateinit var tvSummaryDiscount: TextView
    private lateinit var tvChangeAmount: TextView
    private lateinit var tvTotalBill: TextView
    private lateinit var tvButtonTotal: TextView
    private lateinit var layoutCashReceived: HorizontalScrollView
    private lateinit var rowChange: LinearLayout

    private lateinit var cardPayCash: MaterialCardView
    private lateinit var cardPayQris: MaterialCardView
    private lateinit var cardPayTransfer: MaterialCardView
    private lateinit var tvPayCash: TextView
    private lateinit var tvPayQris: TextView
    private lateinit var tvPayTransfer: TextView

    private lateinit var chipExactCash: TextView
    private lateinit var chipCash20k: TextView
    private lateinit var chipCash50k: TextView
    private lateinit var chipCash100k: TextView
    private lateinit var chipCustomCash: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kasir)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, 0)
            insets
        }

        initViews()
        seedInitialData()
        setupRecyclerViews()
        setupSearchAndActions()
        setupPaymentSelection()
        setupCashChips()
        BottomNav.setup(this, NavTab.KASIR)

        generateTransactionCode()
        recalculateTotals()
    }

    private fun initViews() {
        tvTransactionNumber = findViewById(R.id.tvTransactionNumber)
        tvCartItemBadge = findViewById(R.id.tvCartItemBadge)
        tvSummarySubtotal = findViewById(R.id.tvSummarySubtotal)
        tvSummaryDiscount = findViewById(R.id.tvSummaryDiscount)
        tvChangeAmount = findViewById(R.id.tvChangeAmount)
        tvTotalBill = findViewById(R.id.tvTotalBill)
        tvButtonTotal = findViewById(R.id.tvButtonTotal)
        layoutCashReceived = findViewById(R.id.layoutCashReceived)
        rowChange = findViewById(R.id.rowChange)

        cardPayCash = findViewById(R.id.cardPayCash)
        cardPayQris = findViewById(R.id.cardPayQris)
        cardPayTransfer = findViewById(R.id.cardPayTransfer)
        tvPayCash = findViewById(R.id.tvPayCash)
        tvPayQris = findViewById(R.id.tvPayQris)
        tvPayTransfer = findViewById(R.id.tvPayTransfer)

        chipExactCash = findViewById(R.id.chipExactCash)
        chipCash20k = findViewById(R.id.chipCash20k)
        chipCash50k = findViewById(R.id.chipCash50k)
        chipCash100k = findViewById(R.id.chipCash100k)
        chipCustomCash = findViewById(R.id.chipCustomCash)
    }

    private fun seedInitialData() {
        val indomie = Product("P01", "8998866200578", "Indomie Goreng", "Indomie Goreng Spesial", 3500, 48, R.drawable.ilustrasi_toko)
        val aqua = Product("P02", "8886008101053", "Aqua 600ml", "Aqua 600ml Dingin", 4000, 24, R.drawable.ilustrasi_toko)
        val kopi = Product("P03", "8991002101128", "Kopi Kapal Api", "Kopi Kapal Api Sachet", 5000, 35, R.drawable.ilustrasi_toko)
        val tehBotol = Product("P04", "8996001301012", "Teh Botol Sosro", "Teh Botol Kotak 250ml", 4500, 30, R.drawable.ilustrasi_toko)

        allProducts.addAll(listOf(indomie, aqua, kopi, tehBotol))

        // Data keranjang awal sesuai tampilan desain Figma (Total Rp 16.000)
        cartItems.add(CartItem(indomie, 2))
        cartItems.add(CartItem(aqua, 1))
        cartItems.add(CartItem(kopi, 1))
    }

    private fun setupRecyclerViews() {
        val rvBestSellers = findViewById<RecyclerView>(R.id.rvBestSellers)
        bestSellerAdapter = BestSellerAdapter(allProducts) { product ->
            addProductToCart(product)
        }
        rvBestSellers.adapter = bestSellerAdapter

        val rvCartItems = findViewById<RecyclerView>(R.id.rvCartItems)
        cartAdapter = CartAdapter(
            items = cartItems,
            onIncrease = { item ->
                if (item.quantity < item.product.stock) {
                    item.quantity++
                    cartAdapter.notifyDataSetChanged()
                    recalculateTotals()
                } else {
                    Toast.makeText(this, "Stok maksimal tercapai (${item.product.stock})", Toast.LENGTH_SHORT).show()
                }
            },
            onDecrease = { item ->
                if (item.quantity > 1) {
                    item.quantity--
                } else {
                    cartItems.remove(item)
                }
                cartAdapter.notifyDataSetChanged()
                recalculateTotals()
            },
            onRemove = { item ->
                cartItems.remove(item)
                cartAdapter.notifyDataSetChanged()
                recalculateTotals()
            }
        )
        rvCartItems.adapter = cartAdapter
    }

    private fun addProductToCart(product: Product) {
        val existing = cartItems.find { it.product.id == product.id }
        if (existing != null) {
            if (existing.quantity < product.stock) {
                existing.quantity++
            } else {
                Toast.makeText(this, "Stok ${product.name} tidak mencukupi", Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            if (product.stock > 0) {
                cartItems.add(CartItem(product, 1))
            } else {
                Toast.makeText(this, "Stok ${product.name} habis", Toast.LENGTH_SHORT).show()
                return
            }
        }
        cartAdapter.notifyDataSetChanged()
        recalculateTotals()
    }

    private fun setupSearchAndActions() {
        val etSearch = findViewById<EditText>(R.id.etSearchProduct)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = if (query.isEmpty()) {
                    allProducts
                } else {
                    allProducts.filter {
                        it.name.lowercase().contains(query) || it.barcode.contains(query)
                    }
                }
                bestSellerAdapter.updateData(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        findViewById<MaterialCardView>(R.id.btnScanBarcode).setOnClickListener {
            showQuickBarcodeDialog()
        }

        findViewById<TextView>(R.id.tvSeeAllProducts).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }

        findViewById<TextView>(R.id.tvClearCart).setOnClickListener {
            if (cartItems.isEmpty()) return@setOnClickListener
            cartItems.clear()
            discountAmount = 0
            cartAdapter.notifyDataSetChanged()
            recalculateTotals()
        }

        findViewById<LinearLayout>(R.id.rowDiscount).setOnClickListener {
            showDiscountDialog()
        }

        findViewById<MaterialCardView>(R.id.btnCheckout).setOnClickListener {
            processCheckout()
        }
    }

    private fun showQuickBarcodeDialog() {
        val productNames = allProducts.map { "${it.name} (${it.barcode})" }.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle("Simulasi Scan Barcode")
            .setItems(productNames) { _, which ->
                addProductToCart(allProducts[which])
                Toast.makeText(this, "${allProducts[which].name} ditambahkan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun setupPaymentSelection() {
        cardPayCash.setOnClickListener { selectPaymentMethod("Tunai / Cash") }
        cardPayQris.setOnClickListener { selectPaymentMethod("QRIS") }
        cardPayTransfer.setOnClickListener { selectPaymentMethod("Transfer") }
    }

    private fun selectPaymentMethod(method: String) {
        selectedPaymentMethod = method
        val activeColor = ContextCompat.getColor(this, R.color.rose_active)
        val inactiveColor = ContextCompat.getColor(this, R.color.white)
        val whiteText = ContextCompat.getColor(this, R.color.white)
        val darkText = ContextCompat.getColor(this, R.color.text_primary)

        cardPayCash.setCardBackgroundColor(inactiveColor)
        cardPayQris.setCardBackgroundColor(inactiveColor)
        cardPayTransfer.setCardBackgroundColor(inactiveColor)
        tvPayCash.setTextColor(darkText)
        tvPayQris.setTextColor(darkText)
        tvPayTransfer.setTextColor(darkText)
        tvPayCash.text = "💵\nTunai / Cash"
        tvPayQris.text = "📱\nQRIS"
        tvPayTransfer.text = "🏛️\nTransfer"

        when (method) {
            "Tunai / Cash" -> {
                cardPayCash.setCardBackgroundColor(activeColor)
                tvPayCash.setTextColor(whiteText)
                tvPayCash.text = "💵 ✓\nTunai / Cash"
                layoutCashReceived.visibility = View.VISIBLE
                rowChange.visibility = View.VISIBLE
            }
            "QRIS" -> {
                cardPayQris.setCardBackgroundColor(activeColor)
                tvPayQris.setTextColor(whiteText)
                tvPayQris.text = "📱 ✓\nQRIS"
                layoutCashReceived.visibility = View.GONE
                rowChange.visibility = View.GONE
            }
            "Transfer" -> {
                cardPayTransfer.setCardBackgroundColor(activeColor)
                tvPayTransfer.setTextColor(whiteText)
                tvPayTransfer.text = "🏛️ ✓\nTransfer"
                layoutCashReceived.visibility = View.GONE
                rowChange.visibility = View.GONE
            }
        }
        recalculateTotals()
    }

    private fun setupCashChips() {
        chipExactCash.setOnClickListener {
            isExactCashSelected = true
            highlightCashChip(chipExactCash)
            recalculateTotals()
        }
        chipCash20k.setOnClickListener {
            isExactCashSelected = false
            receivedCash = 20000
            highlightCashChip(chipCash20k)
            recalculateTotals()
        }
        chipCash50k.setOnClickListener {
            isExactCashSelected = false
            receivedCash = 50000
            highlightCashChip(chipCash50k)
            recalculateTotals()
        }
        chipCash100k.setOnClickListener {
            isExactCashSelected = false
            receivedCash = 100000
            highlightCashChip(chipCash100k)
            recalculateTotals()
        }
        chipCustomCash.setOnClickListener {
            showCustomCashDialog()
        }
    }

    private fun showCustomCashDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Masukkan jumlah uang diterima (Rp)"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Nominal Uang Diterima")
            .setView(input)
            .setPositiveButton("Gunakan") { _, _ ->
                val amount = input.text.toString().toIntOrNull()
                if (amount != null && amount > 0) {
                    isExactCashSelected = false
                    receivedCash = amount
                    chipCustomCash.text = CurrencyFormatter.formatRupiah(amount)
                    highlightCashChip(chipCustomCash)
                    recalculateTotals()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun highlightCashChip(selected: TextView) {
        val pinkTint = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.pink_pill_bg))
        val blueTint = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.chip_blue_soft))
        val darkBerry = ContextCompat.getColor(this, R.color.berry_dark)
        val darkText = ContextCompat.getColor(this, R.color.text_primary)

        listOf(chipExactCash, chipCash20k, chipCash50k, chipCash100k, chipCustomCash).forEach { chip ->
            chip.backgroundTintList = blueTint
            chip.setTextColor(darkText)
        }
        selected.backgroundTintList = pinkTint
        selected.setTextColor(darkBerry)
    }

    private fun showDiscountDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Masukkan nominal diskon (Rp)"
            setText(if (discountAmount > 0) discountAmount.toString() else "")
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Potongan / Diskon Transaksi")
            .setView(input)
            .setPositiveButton("Terapkan") { _, _ ->
                discountAmount = input.text.toString().toIntOrNull() ?: 0
                recalculateTotals()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun recalculateTotals() {
        val subtotal = cartItems.sumOf { it.subtotal }
        val validDiscount = discountAmount.coerceAtMost(subtotal)
        val total = (subtotal - validDiscount).coerceAtLeast(0)

        if (isExactCashSelected) {
            receivedCash = total
        }
        val change = (receivedCash - total).coerceAtLeast(0)

        tvCartItemBadge.text = "${cartItems.size} Item"
        tvSummarySubtotal.text = CurrencyFormatter.formatRupiah(subtotal)
        tvSummaryDiscount.text = "- ${CurrencyFormatter.formatRupiah(validDiscount)}"
        tvChangeAmount.text = CurrencyFormatter.formatRupiah(change)
        tvTotalBill.text = CurrencyFormatter.formatRupiah(total)
        tvButtonTotal.text = CurrencyFormatter.formatRupiah(total)
    }

    private fun processCheckout() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Keranjang belanja masih kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val subtotal = cartItems.sumOf { it.subtotal }
        val total = (subtotal - discountAmount.coerceAtMost(subtotal)).coerceAtLeast(0)

        if (selectedPaymentMethod == "Tunai / Cash" && !isExactCashSelected && receivedCash < total) {
            Toast.makeText(this, "Uang diterima kurang dari total tagihan!", Toast.LENGTH_SHORT).show()
            return
        }

        val change = if (selectedPaymentMethod == "Tunai / Cash") (receivedCash - total).coerceAtLeast(0) else 0

        cartItems.forEach { cartItem ->
            cartItem.product.stock = (cartItem.product.stock - cartItem.quantity).coerceAtLeast(0)
        }
        bestSellerAdapter.notifyDataSetChanged()

        val receiptSummary = buildString {
            appendLine("No. Transaksi : #TRX-${getTodayDate()}-${String.format("%04d", transactionCounter)}")
            appendLine("Metode Bayar  : $selectedPaymentMethod")
            appendLine("Total Tagihan : ${CurrencyFormatter.formatRupiah(total)}")
            if (selectedPaymentMethod == "Tunai / Cash") {
                appendLine("Uang Diterima : ${CurrencyFormatter.formatRupiah(receivedCash)}")
                appendLine("Kembalian     : ${CurrencyFormatter.formatRupiah(change)}")
            }
            append("\nStok barang telah diperbarui.")
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("✅ Transaksi Berhasil")
            .setMessage(receiptSummary)
            .setPositiveButton("Transaksi Baru") { _, _ ->
                transactionCounter++
                generateTransactionCode()
                cartItems.clear()
                discountAmount = 0
                isExactCashSelected = true
                chipCustomCash.text = "Nominal Lain"
                highlightCashChip(chipExactCash)
                cartAdapter.notifyDataSetChanged()
                recalculateTotals()
            }
            .setCancelable(false)
            .show()
    }

    private fun generateTransactionCode() {
        val code = String.format("%04d", transactionCounter)
        tvTransactionNumber.text = "⚡ #TRX-${getTodayDate()}-$code"
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    }

    private fun setupBottomNavigation() {
        findViewById<View>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            })
        }
        findViewById<View>(R.id.navProduct).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            })
        }
        findViewById<View>(R.id.navKasir).setOnClickListener {

        }
        findViewById<View>(R.id.navReport).setOnClickListener {
            Toast.makeText(this, "Halaman Laporan Penjualan", Toast.LENGTH_SHORT).show()
        }
    }
}