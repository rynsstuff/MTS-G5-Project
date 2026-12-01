package com.example.microstuff

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.microstuff.model.CartItem
import com.example.microstuff.model.Product
import com.example.microstuff.utils.CurrencyFormatter
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@SuppressLint("SetTextI18n")
class KasirActivity : AppCompatActivity() {

    private val allProducts = mutableListOf<Product>()
    private val cartItems = mutableListOf<CartItem>()

    private var selectedPaymentMethod = "Tunai / Cash"
    private var discountAmount = 0
    private var receivedCash = 0
    private var isExactCashSelected = true
    private var transactionCounter = 25

    // UI Containers & Views
    private lateinit var containerBestSellers: LinearLayout
    private lateinit var containerCartItems: LinearLayout
    private lateinit var cardEmptyCart: MaterialCardView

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

        initViews()
        seedInitialData()
        renderBestSellers(allProducts)
        renderCartItems()
        setupSearchAndActions()
        setupPaymentSelection()
        setupCashChips()
        setupBottomNavigation()

        generateTransactionCode()
        recalculateTotals()
    }

    private fun initViews() {
        containerBestSellers = findViewById(R.id.containerBestSellers)
        containerCartItems = findViewById(R.id.containerCartItems)
        cardEmptyCart = findViewById(R.id.cardEmptyCart)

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

        // Isi awal sesuai tampilan desain Figma (Total Rp 16.000)
        cartItems.add(CartItem(indomie, 2))
        cartItems.add(CartItem(aqua, 1))
        cartItems.add(CartItem(kopi, 1))
    }

    private fun renderBestSellers(products: List<Product>) {
        containerBestSellers.removeAllViews()
        for (product in products) {
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(144), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(12)
                }
                setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
                radius = dp(16).toFloat()
                cardElevation = dp(2).toFloat()
                strokeColor = Color.parseColor("#F4D5E0")
                strokeWidth = dp(1)
            }

            val inner = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(10), dp(10), dp(10))
            }

            val imgCard = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(84))
                radius = dp(12).toFloat()
                cardElevation = 0f
                strokeWidth = 0
            }

            val frame = FrameLayout(this)
            val iv = ImageView(this).apply {
                layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageResource(product.imageRes)
            }

            val stockBadge = TextView(this).apply {
                layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
                    gravity = Gravity.TOP or Gravity.END
                    setMargins(dp(6), dp(6), dp(6), dp(6))
                }
                setBackgroundResource(R.drawable.bg_rounded_card)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EBFFFFFF"))
                setPadding(dp(7), dp(2), dp(7), dp(2))
                text = "Stok ${product.stock}"
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 10f
                setTypeface(null, Typeface.BOLD)
            }

            frame.addView(iv)
            frame.addView(stockBadge)
            imgCard.addView(frame)

            val tvName = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dp(8)
                }
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                text = product.name
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            }

            val tvPrice = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dp(2)
                }
                text = CurrencyFormatter.formatRupiah(product.price)
                setTextColor(ContextCompat.getColor(context, R.color.berry_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            }

            val isAvailable = product.stock > 0
            val btnAdd = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(34)).apply {
                    topMargin = dp(8)
                }
                setBackgroundResource(R.drawable.bg_rounded_card)
                backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, if (isAvailable) R.color.pink_button_soft else R.color.stepper_bg)
                )
                gravity = Gravity.CENTER
                text = if (isAvailable) "+ Tambah" else "Habis"
                setTextColor(
                    ContextCompat.getColor(context, if (isAvailable) R.color.berry_dark else R.color.text_secondary)
                )
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                isEnabled = isAvailable

                setOnClickListener { view ->
                    view.animate().scaleX(0.93f).scaleY(0.93f).setDuration(70).withEndAction {
                        view.animate().scaleX(1f).scaleY(1f).setDuration(70).start()
                    }.start()
                    addProductToCart(product)
                }
            }

            inner.addView(imgCard)
            inner.addView(tvName)
            inner.addView(tvPrice)
            inner.addView(btnAdd)
            card.addView(inner)
            containerBestSellers.addView(card)
        }
    }

    private fun renderCartItems() {
        containerCartItems.removeAllViews()
        cardEmptyCart.visibility = if (cartItems.isEmpty()) View.VISIBLE else View.GONE

        for (item in cartItems) {
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = dp(10)
                }
                setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
                radius = dp(14).toFloat()
                cardElevation = dp(1).toFloat()
                strokeColor = Color.parseColor("#F4D5E0")
                strokeWidth = dp(1)
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(12), dp(12))
            }

            val infoCol = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                orientation = LinearLayout.VERTICAL
            }

            val tvTitle = TextView(this).apply {
                text = item.product.cartName
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
            }

            val priceRow = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dp(3)
                }
                orientation = LinearLayout.HORIZONTAL
            }

            val tvFormula = TextView(this).apply {
                text = "${CurrencyFormatter.formatRupiah(item.product.price)} × ${item.quantity} = "
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f
            }

            val tvSubtotal = TextView(this).apply {
                text = CurrencyFormatter.formatRupiah(item.subtotal)
                setTextColor(ContextCompat.getColor(context, R.color.berry_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            }

            priceRow.addView(tvFormula)
            priceRow.addView(tvSubtotal)
            infoCol.addView(tvTitle)
            infoCol.addView(priceRow)

            // Stepper [- qty +]
            val stepper = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34))
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_rounded_card)
                backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.stepper_bg))
                setPadding(dp(4), 0, dp(4), 0)
            }

            val btnMinus = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(28))
                gravity = Gravity.CENTER
                text = "−"
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setOnClickListener {
                    if (item.quantity > 1) {
                        item.quantity--
                    } else {
                        cartItems.remove(item)
                    }
                    renderCartItems()
                    recalculateTotals()
                }
            }

            val tvQty = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(24), LinearLayout.LayoutParams.WRAP_CONTENT)
                gravity = Gravity.CENTER
                text = item.quantity.toString()
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            }

            val btnPlus = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(28))
                gravity = Gravity.CENTER
                text = "+"
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setOnClickListener {
                    if (item.quantity < item.product.stock) {
                        item.quantity++
                        renderCartItems()
                        recalculateTotals()
                    } else {
                        Toast.makeText(this@KasirActivity, "Stok maksimal tercapai (${item.product.stock})", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            stepper.addView(btnMinus)
            stepper.addView(tvQty)
            stepper.addView(btnPlus)

            val ivDelete = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                    marginStart = dp(6)
                }
                setPadding(dp(6), dp(6), dp(6), dp(6))
                setImageResource(R.drawable.ic_delete)
                setOnClickListener {
                    cartItems.remove(item)
                    renderCartItems()
                    recalculateTotals()
                }
            }

            row.addView(infoCol)
            row.addView(stepper)
            row.addView(ivDelete)
            card.addView(row)
            containerCartItems.addView(card)
        }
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
        renderCartItems()
        recalculateTotals()
    }

    private fun setupSearchAndActions() {
        val etSearch = findViewById<EditText>(R.id.etSearchProduct)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase(Locale.ROOT)
                val filtered = if (query.isEmpty()) {
                    allProducts
                } else {
                    allProducts.filter {
                        it.name.lowercase(Locale.ROOT).contains(query) || it.barcode.contains(query)
                    }
                }
                renderBestSellers(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        findViewById<MaterialCardView>(R.id.btnScanBarcode).setOnClickListener {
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

        findViewById<TextView>(R.id.tvSeeAllProducts).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }

        findViewById<TextView>(R.id.tvClearCart).setOnClickListener {
            if (cartItems.isEmpty()) return@setOnClickListener
            cartItems.clear()
            discountAmount = 0
            renderCartItems()
            recalculateTotals()
        }

        findViewById<LinearLayout>(R.id.rowDiscount).setOnClickListener {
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

        findViewById<MaterialCardView>(R.id.btnCheckout).setOnClickListener {
            processCheckout()
        }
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
        val inactiveStroke = Color.parseColor("#F4D5E0")
        val whiteText = ContextCompat.getColor(this, R.color.white)
        val darkText = ContextCompat.getColor(this, R.color.text_primary)

        listOf(cardPayCash, cardPayQris, cardPayTransfer).forEach {
            it.setCardBackgroundColor(inactiveColor)
            it.strokeColor = inactiveStroke
        }
        tvPayCash.setTextColor(darkText)
        tvPayQris.setTextColor(darkText)
        tvPayTransfer.setTextColor(darkText)
        tvPayCash.text = "💵\nTunai / Cash"
        tvPayQris.text = "📱\nQRIS"
        tvPayTransfer.text = "🏛️\nTransfer"

        when (method) {
            "Tunai / Cash" -> {
                cardPayCash.setCardBackgroundColor(activeColor)
                cardPayCash.strokeColor = activeColor
                tvPayCash.setTextColor(whiteText)
                tvPayCash.text = "💵 ✓\nTunai / Cash"
                layoutCashReceived.visibility = View.VISIBLE
                rowChange.visibility = View.VISIBLE
            }
            "QRIS" -> {
                cardPayQris.setCardBackgroundColor(activeColor)
                cardPayQris.strokeColor = activeColor
                tvPayQris.setTextColor(whiteText)
                tvPayQris.text = "📱 ✓\nQRIS"
                layoutCashReceived.visibility = View.GONE
                rowChange.visibility = View.GONE
            }
            "Transfer" -> {
                cardPayTransfer.setCardBackgroundColor(activeColor)
                cardPayTransfer.strokeColor = activeColor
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
        renderBestSellers(allProducts)

        val formattedCounter = String.format(Locale.US, "%04d", transactionCounter)
        val receiptSummary = buildString {
            appendLine("No. Transaksi : #TRX-${getTodayDate()}-$formattedCounter")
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
                renderCartItems()
                recalculateTotals()
            }
            .setCancelable(false)
            .show()
    }

    private fun generateTransactionCode() {
        val code = String.format(Locale.US, "%04d", transactionCounter)
        tvTransactionNumber.text = "🧾 #TRX-${getTodayDate()}-\n$code"
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }

    private fun setupBottomNavigation() {
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            Toast.makeText(this, "Halaman Beranda", Toast.LENGTH_SHORT).show()
        }
        findViewById<LinearLayout>(R.id.navProduct).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.navReport).setOnClickListener {
            Toast.makeText(this, "Halaman Laporan Penjualan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}