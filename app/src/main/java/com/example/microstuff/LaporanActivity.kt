package com.example.microstuff

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.microstuff.utils.CurrencyFormatter
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

@SuppressLint("SetTextI18n")
class LaporanActivity : AppCompatActivity() {

    private data class TopProductStat(
        val rank: Int,
        val name: String,
        val soldText: String,
        val revenue: Int,
        val marginPercent: Int
    )

    private data class PeriodReport(
        val label: String,
        val totalRevenue: Int,
        val growthText: String,
        val comparisonText: String,
        val txCount: Int,
        val txSub: String,
        val soldCount: String,
        val avgText: String,
        val chartSubtitle: String,
        val dayLabels: List<String>,
        val shortValues: List<String>,
        val exactValues: List<Int>,
        val barHeightsDp: List<Int>,
        val defaultHighlightIndex: Int,
        val grossProfit: Int,
        val marginPercent: Int,
        val cashPercent: Int,
        val qrisPercent: Int,
        val cashAmount: Int,
        val qrisAmount: Int,
        val topProducts: List<TopProductStat>,
        val insightTitle: String,
        val insightBody: String
    )

    private lateinit var tabToday: TextView
    private lateinit var tabWeek: TextView
    private lateinit var tabMonth: TextView
    private lateinit var tabCustom: TextView

    private lateinit var tvGrowthBadge: TextView
    private lateinit var tvTotalRevenue: TextView
    private lateinit var tvRevenueComparison: TextView
    private lateinit var tvStatTransactions: TextView
    private lateinit var tvStatTransactionsSub: TextView
    private lateinit var tvStatSold: TextView
    private lateinit var tvStatSoldSub: TextView
    private lateinit var tvStatAverage: TextView
    private lateinit var tvStatAverageSub: TextView

    private lateinit var tvChartSubtitle: TextView
    private lateinit var tvPeakDayBadge: TextView
    private lateinit var tvBarHint: TextView

    private lateinit var tvGrossProfit: TextView
    private lateinit var tvProfitMargin: TextView

    private lateinit var tvPaymentTotalTx: TextView
    private lateinit var barCashRatio: View
    private lateinit var barQrisRatio: View
    private lateinit var tvCashPercent: TextView
    private lateinit var tvCashAmount: TextView
    private lateinit var tvQrisPercent: TextView
    private lateinit var tvQrisAmount: TextView

    private lateinit var containerTopProducts: LinearLayout
    private lateinit var tvInsightTitle: TextView
    private lateinit var tvInsightBody: TextView

    private val barColumns = mutableListOf<LinearLayout>()
    private val barValues = mutableListOf<TextView>()
    private val barViews = mutableListOf<View>()
    private val barDayLabels = mutableListOf<TextView>()

    private lateinit var currentReport: PeriodReport

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan)

        setupHeaderAndBottomNav()
        initViews()
        setupPeriodTabs()
        setupInteractiveActions()

        selectPeriod(tabWeek, buildWeeklyReport())
    }

    override fun onResume() {
        super.onResume()
        BottomNav.setup(this, NavTab.REPORT)
    }

    private fun setupHeaderAndBottomNav() {
        val headerView = findViewById<View>(R.id.includeHeader)
        val initialHeaderTop = headerView.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(headerView) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, initialHeaderTop + bars.top, v.paddingRight, v.paddingBottom)
            insets
        }
        BottomNav.setup(this, NavTab.REPORT)
    }

    private fun initViews() {
        tabToday = findViewById(R.id.tabToday)
        tabWeek = findViewById(R.id.tabWeek)
        tabMonth = findViewById(R.id.tabMonth)
        tabCustom = findViewById(R.id.tabCustom)

        tvGrowthBadge = findViewById(R.id.tvGrowthBadge)
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue)
        tvRevenueComparison = findViewById(R.id.tvRevenueComparison)
        tvStatTransactions = findViewById(R.id.tvStatTransactions)
        tvStatTransactionsSub = findViewById(R.id.tvStatTransactionsSub)
        tvStatSold = findViewById(R.id.tvStatSold)
        tvStatSoldSub = findViewById(R.id.tvStatSoldSub)
        tvStatAverage = findViewById(R.id.tvStatAverage)
        tvStatAverageSub = findViewById(R.id.tvStatAverageSub)

        tvChartSubtitle = findViewById(R.id.tvChartSubtitle)
        tvPeakDayBadge = findViewById(R.id.tvPeakDayBadge)
        tvBarHint = findViewById(R.id.tvBarHint)

        tvGrossProfit = findViewById(R.id.tvGrossProfit)
        tvProfitMargin = findViewById(R.id.tvProfitMargin)

        tvPaymentTotalTx = findViewById(R.id.tvPaymentTotalTx)
        barCashRatio = findViewById(R.id.barCashRatio)
        barQrisRatio = findViewById(R.id.barQrisRatio)
        tvCashPercent = findViewById(R.id.tvCashPercent)
        tvCashAmount = findViewById(R.id.tvCashAmount)
        tvQrisPercent = findViewById(R.id.tvQrisPercent)
        tvQrisAmount = findViewById(R.id.tvQrisAmount)

        containerTopProducts = findViewById(R.id.containerTopProducts)
        tvInsightTitle = findViewById(R.id.tvInsightTitle)
        tvInsightBody = findViewById(R.id.tvInsightBody)

        val colIds = listOf(R.id.colDay0, R.id.colDay1, R.id.colDay2, R.id.colDay3, R.id.colDay4, R.id.colDay5, R.id.colDay6)
        val valIds = listOf(R.id.tvBarVal0, R.id.tvBarVal1, R.id.tvBarVal2, R.id.tvBarVal3, R.id.tvBarVal4, R.id.tvBarVal5, R.id.tvBarVal6)
        val barIds = listOf(R.id.barDay0, R.id.barDay1, R.id.barDay2, R.id.barDay3, R.id.barDay4, R.id.barDay5, R.id.barDay6)
        val lblIds = listOf(R.id.tvDayLabel0, R.id.tvDayLabel1, R.id.tvDayLabel2, R.id.tvDayLabel3, R.id.tvDayLabel4, R.id.tvDayLabel5, R.id.tvDayLabel6)

        for (i in 0..6) {
            barColumns.add(findViewById(colIds[i]))
            barValues.add(findViewById(valIds[i]))
            barViews.add(findViewById(barIds[i]))
            barDayLabels.add(findViewById(lblIds[i]))
        }
    }

    private fun setupPeriodTabs() {
        tabToday.setOnClickListener {
            selectPeriod(tabToday, buildTodayReport())
        }
        tabWeek.setOnClickListener {
            selectPeriod(tabWeek, buildWeeklyReport())
        }
        tabMonth.setOnClickListener {
            selectPeriod(tabMonth, buildMonthlyReport())
        }
        tabCustom.setOnClickListener {
            val ranges = arrayOf(
                "7 Hari Terakhir (25 Nov - 01 Des)",
                "14 Hari Terakhir (18 Nov - 01 Des)",
                "Akhir Pekan (Sabtu - Minggu)"
            )
            MaterialAlertDialogBuilder(this)
                .setTitle("Pilih Rentang Tanggal Kustom")
                .setItems(ranges) { _, which ->
                    val report = when (which) {
                        0 -> buildWeeklyReport().copy(label = "25 Nov - 01 Des", chartSubtitle = "Rentang kustom (25 Nov - 01 Des)")
                        1 -> buildMonthlyReport().copy(label = "18 Nov - 01 Des", chartSubtitle = "Rentang kustom 14 hari")
                        else -> buildTodayReport().copy(label = "Sab - Min", chartSubtitle = "Performa khusus akhir pekan")
                    }
                    selectPeriod(tabCustom, report)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun selectPeriod(activeTab: TextView, report: PeriodReport) {
        currentReport = report

        val inactiveText = ContextCompat.getColor(this, R.color.text_secondary)
        val activeBg = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.berry_primary))

        listOf(tabToday, tabWeek, tabMonth, tabCustom).forEach { tab ->
            tab.background = null
            tab.setTextColor(inactiveText)
        }

        activeTab.setBackgroundResource(R.drawable.bg_rounded_card)
        activeTab.backgroundTintList = activeBg
        activeTab.setTextColor(Color.WHITE)

        bindReportData(report)
    }

    private fun bindReportData(report: PeriodReport) {
        tvGrowthBadge.text = report.growthText
        tvTotalRevenue.text = CurrencyFormatter.formatRupiah(report.totalRevenue)
        tvRevenueComparison.text = report.comparisonText

        tvStatTransactions.text = report.txCount.toString()
        tvStatTransactionsSub.text = report.txSub
        tvStatSold.text = report.soldCount
        tvStatAverage.text = report.avgText

        tvChartSubtitle.text = report.chartSubtitle
        val peakDay = report.dayLabels[report.defaultHighlightIndex]
        tvPeakDayBadge.text = "☆ $peakDay Tertinggi"

        for (i in 0..6) {
            barDayLabels[i].text = report.dayLabels[i]
            barValues[i].text = report.shortValues[i]
            barViews[i].layoutParams = barViews[i].layoutParams.apply {
                height = dp(report.barHeightsDp[i])
            }
            barColumns[i].setOnClickListener {
                highlightBar(i)
            }
        }
        highlightBar(report.defaultHighlightIndex, resetHint = true)

        tvGrossProfit.text = CurrencyFormatter.formatRupiah(report.grossProfit)
        tvProfitMargin.text = "Margin Sehat ${report.marginPercent}%"

        tvPaymentTotalTx.text = "${report.txCount} Transaksi"
        (barCashRatio.layoutParams as LinearLayout.LayoutParams).weight = report.cashPercent.toFloat()
        (barQrisRatio.layoutParams as LinearLayout.LayoutParams).weight = report.qrisPercent.toFloat()
        barCashRatio.requestLayout()
        barQrisRatio.requestLayout()

        tvCashPercent.text = "Tunai (${report.cashPercent}%)"
        tvCashAmount.text = CurrencyFormatter.formatRupiah(report.cashAmount)
        tvQrisPercent.text = "QRIS (${report.qrisPercent}%)"
        tvQrisAmount.text = CurrencyFormatter.formatRupiah(report.qrisAmount)

        renderTopProducts(report.topProducts)

        tvInsightTitle.text = report.insightTitle
        tvInsightBody.text = formatInsightText(report.insightBody)
    }

    private fun highlightBar(selectedIndex: Int, resetHint: Boolean = false) {
        val activeBarColor = ColorStateList.valueOf(Color.parseColor("#046A46"))
        val inactiveBarColor = ColorStateList.valueOf(Color.parseColor("#94EFE0"))
        val activeTextColor = Color.parseColor("#046A46")
        val inactiveTextColor = ContextCompat.getColor(this, R.color.text_secondary)

        for (i in 0..6) {
            val isSelected = i == selectedIndex
            barViews[i].backgroundTintList = if (isSelected) activeBarColor else inactiveBarColor
            barValues[i].visibility = if (isSelected) View.VISIBLE else View.INVISIBLE
            barDayLabels[i].setTextColor(if (isSelected) activeTextColor else inactiveTextColor)
            barDayLabels[i].setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
        }

        if (resetHint) {
            tvBarHint.text = "💡 Ketuk salah satu batang untuk detail nominal harian"
        } else {
            val dayName = currentReport.dayLabels[selectedIndex]
            val amount = CurrencyFormatter.formatRupiah(currentReport.exactValues[selectedIndex])
            tvBarHint.text = "📊 Detail $dayName: Total penjualan mencapai $amount"
        }
    }

    private fun renderTopProducts(items: List<TopProductStat>) {
        containerTopProducts.removeAllViews()
        for ((idx, item) in items.withIndex()) {
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (idx < items.lastIndex) bottomMargin = dp(8)
                }
                setCardBackgroundColor(Color.parseColor("#FAF7F9"))
                radius = dp(14).toFloat()
                cardElevation = 0f
                strokeColor = Color.parseColor("#F3E3EA")
                strokeWidth = dp(1)
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(10), dp(10), dp(10))
            }

            val badgeBg = when (item.rank) {
                1 -> ContextCompat.getColor(this, R.color.berry_dark)
                2 -> ContextCompat.getColor(this, R.color.berry_primary)
                3 -> ContextCompat.getColor(this, R.color.rose_active)
                else -> ContextCompat.getColor(this, R.color.pink_pill_bg)
            }
            val badgeTextCol = if (item.rank <= 3) Color.WHITE else ContextCompat.getColor(this, R.color.berry_dark)

            val tvRank = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(24), dp(24))
                setBackgroundResource(R.drawable.bg_pill_pink)
                backgroundTintList = ColorStateList.valueOf(badgeBg)
                gravity = Gravity.CENTER
                text = item.rank.toString()
                setTextColor(badgeTextCol)
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
            }

            val imgCard = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(38)).apply {
                    marginStart = dp(10)
                }
                radius = dp(10).toFloat()
                cardElevation = 0f
                strokeWidth = 0
            }

            val ivThumb = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageResource(R.drawable.ilustrasi_toko)
            }
            imgCard.addView(ivThumb)

            val infoCol = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dp(10)
                }
                orientation = LinearLayout.VERTICAL
            }

            val tvName = TextView(this).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                text = item.name
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            }

            val tvSold = TextView(this).apply {
                text = item.soldText
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 11f
            }

            infoCol.addView(tvName)
            infoCol.addView(tvSold)

            val rightCol = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                gravity = Gravity.END
                orientation = LinearLayout.VERTICAL
            }

            val tvRev = TextView(this).apply {
                text = CurrencyFormatter.formatRupiah(item.revenue)
                setTextColor(ContextCompat.getColor(context, R.color.berry_dark))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            }

            val tvMargin = TextView(this).apply {
                text = "Margin ${item.marginPercent}%"
                setTextColor(ContextCompat.getColor(context, R.color.rose_active))
                textSize = 10.5f
                setTypeface(null, Typeface.BOLD)
            }

            rightCol.addView(tvRev)
            rightCol.addView(tvMargin)

            row.addView(tvRank)
            row.addView(imgCard)
            row.addView(infoCol)
            row.addView(rightCol)
            card.addView(row)
            containerTopProducts.addView(card)
        }
    }

    private fun setupInteractiveActions() {
        findViewById<MaterialCardView>(R.id.btnDownloadReport).setOnClickListener {
            val summary = buildString {
                appendLine("Toko : Toko Berkah Jaya (MicroStuff)")
                appendLine("Periode : ${currentReport.label}")
                appendLine("Total Omzet : ${CurrencyFormatter.formatRupiah(currentReport.totalRevenue)}")
                appendLine("Laba Kotor : ${CurrencyFormatter.formatRupiah(currentReport.grossProfit)} (${currentReport.marginPercent}%)")
                appendLine("Total Transaksi : ${currentReport.txCount} Nota")
                append("\nLaporan siap diekspor ke format PDF / CSV.")
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("📄 Unduh Laporan Penjualan")
                .setMessage(summary)
                .setPositiveButton("Simpan PDF") { _, _ ->
                    Toast.makeText(this, "Laporan ${currentReport.label} berhasil diunduh", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Tutup", null)
                .show()
        }

        findViewById<MaterialCardView>(R.id.cardGrossProfit).setOnClickListener {
            val hpp = currentReport.totalRevenue - currentReport.grossProfit
            val detail = buildString {
                appendLine("Omzet Kotor : ${CurrencyFormatter.formatRupiah(currentReport.totalRevenue)}")
                appendLine("Estimasi Modal (HPP) : ${CurrencyFormatter.formatRupiah(hpp)}")
                appendLine("Laba Kotor Bersih : ${CurrencyFormatter.formatRupiah(currentReport.grossProfit)}")
                append("Rasio Margin : ${currentReport.marginPercent}% (Kategori Sehat)")
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("💰 Rincian Estimasi Laba Kotor")
                .setMessage(detail)
                .setPositiveButton("Mengerti", null)
                .show()
        }

        findViewById<TextView>(R.id.tvSeeAllTopProducts).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }
    }

    private fun formatInsightText(raw: String): CharSequence {
        val builder = SpannableStringBuilder(raw)
        val highlights = listOf("Indomie Goreng", "Aqua Dingin", "Beras Ramos")
        for (word in highlights) {
            val start = raw.indexOf(word)
            if (start >= 0) {
                builder.setSpan(
                    StyleSpan(Typeface.BOLD),
                    start,
                    start + word.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        return builder
    }

    private fun buildWeeklyReport() = PeriodReport(
        label = "Minggu Ini",
        totalRevenue = 6450000,
        growthText = "↗ +18.4%",
        comparisonText = "Dibanding Rp 5.445.000 minggu lalu",
        txCount = 184,
        txSub = "Nota lunas",
        soldCount = "412 pcs",
        avgText = "Rp 35rb",
        chartSubtitle = "7 hari terakhir (Senin - Minggu)",
        dayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
        shortValues = listOf("880K", "790K", "920K", "860K", "1.15M", "940K", "910K"),
        exactValues = listOf(880000, 790000, 920000, 860000, 1150000, 940000, 910000),
        barHeightsDp = listOf(88, 78, 92, 85, 112, 94, 90),
        defaultHighlightIndex = 4,
        grossProfit = 1420000,
        marginPercent = 22,
        cashPercent = 65,
        qrisPercent = 35,
        cashAmount = 4192500,
        qrisAmount = 2257500,
        topProducts = listOf(
            TopProductStat(1, "Indomie Goreng", "52 bungkus terjual", 182000, 28),
            TopProductStat(2, "Aqua 600ml Dingin", "41 botol terjual", 164000, 30),
            TopProductStat(3, "Kopi Kapal Api Sachet", "35 sachet terjual", 175000, 25),
            TopProductStat(4, "Teh Botol Sosro", "28 botol terjual", 140000, 20),
            TopProductStat(5, "Beras Ramos 5kg", "12 karung terjual", 864000, 14)
        ),
        insightTitle = "Performa Toko Sangat Baik!",
        insightBody = "Omzet minggu ini naik 18.4%. Stok Indomie Goreng dan Aqua Dingin aman, namun perhatikan stok Beras Ramos menjelang akhir pekan."
    )

    private fun buildTodayReport() = PeriodReport(
        label = "Hari Ini",
        totalRevenue = 985000,
        growthText = "↗ +12.0%",
        comparisonText = "Dibanding Rp 879.000 kemarin",
        txCount = 29,
        txSub = "Nota lunas",
        soldCount = "68 pcs",
        avgText = "Rp 34rb",
        chartSubtitle = "Distribusi penjualan per jam hari ini",
        dayLabels = listOf("08h", "10h", "12h", "14h", "16h", "18h", "20h"),
        shortValues = listOf("95K", "130K", "210K", "120K", "150K", "175K", "105K"),
        exactValues = listOf(95000, 130000, 210000, 120000, 150000, 175000, 105000),
        barHeightsDp = listOf(56, 74, 110, 68, 84, 96, 62),
        defaultHighlightIndex = 2,
        grossProfit = 226500,
        marginPercent = 23,
        cashPercent = 60,
        qrisPercent = 40,
        cashAmount = 591000,
        qrisAmount = 394000,
        topProducts = listOf(
            TopProductStat(1, "Indomie Goreng", "11 bungkus terjual", 38500, 28),
            TopProductStat(2, "Aqua 600ml Dingin", "9 botol terjual", 36000, 30),
            TopProductStat(3, "Kopi Kapal Api Sachet", "8 sachet terjual", 40000, 25),
            TopProductStat(4, "Teh Botol Sosro", "6 botol terjual", 30000, 20),
            TopProductStat(5, "Beras Ramos 5kg", "2 karung terjual", 144000, 14)
        ),
        insightTitle = "Jam Sibuk Siang Hari!",
        insightBody = "Puncak transaksi hari ini terjadi pukul 12.00 siang. Pastikan stok Indomie Goreng dan Aqua Dingin di rak depan tetap penuh."
    )

    private fun buildMonthlyReport() = PeriodReport(
        label = "Bulan Ini",
        totalRevenue = 24850000,
        growthText = "↗ +24.6%",
        comparisonText = "Dibanding Rp 19.940.000 bulan lalu",
        txCount = 712,
        txSub = "Nota lunas",
        soldCount = "1.640 pcs",
        avgText = "Rp 35rb",
        chartSubtitle = "Tren omzet 7 periode bulanan",
        dayLabels = listOf("M1", "M2", "M3", "M4", "M5", "M6", "M7"),
        shortValues = listOf("3.1M", "3.4M", "3.2M", "3.8M", "4.2M", "3.6M", "3.5M"),
        exactValues = listOf(3100000, 3400000, 3200000, 3800000, 4200000, 3600000, 3550000),
        barHeightsDp = listOf(78, 86, 80, 96, 112, 92, 88),
        defaultHighlightIndex = 4,
        grossProfit = 5715500,
        marginPercent = 23,
        cashPercent = 62,
        qrisPercent = 38,
        cashAmount = 15407000,
        qrisAmount = 9443000,
        topProducts = listOf(
            TopProductStat(1, "Beras Ramos 5kg", "48 karung terjual", 3456000, 14),
            TopProductStat(2, "Indomie Goreng", "215 bungkus terjual", 752500, 28),
            TopProductStat(3, "Aqua 600ml Dingin", "180 botol terjual", 720000, 30),
            TopProductStat(4, "Kopi Kapal Api Sachet", "145 sachet terjual", 725000, 25),
            TopProductStat(5, "Teh Botol Sosro", "118 botol terjual", 590000, 20)
        ),
        insightTitle = "Pertumbuhan Bulanan Stabil!",
        insightBody = "Omzet bulan ini tumbuh 24.6%. Permintaan Beras Ramos, Indomie Goreng, dan Aqua Dingin menyumbang kontribusi tertinggi."
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}