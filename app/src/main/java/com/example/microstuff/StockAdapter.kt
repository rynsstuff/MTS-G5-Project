package com.example.microstuff

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.microstuff.model.Product
import com.example.microstuff.model.StockStatus
import com.google.android.material.button.MaterialButton

sealed class StockRow{
    enum class Level { CRITICAL, WARNING, NEUTRAL }

    data class Header(val title: String, val badge: String, val level: Level) : StockRow()
    data class Item(val product: Product) : StockRow()
}

class StockAdapter (private val onRestock: (Product) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var rows: List<StockRow> = emptyList()

    fun submit(newRows: List<StockRow>) {
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int) =
        if (rows[position] is StockRow.Header) TYPE_HEADER else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return if (viewType == TYPE_HEADER) {
            HeaderVH(inflater.inflate(R.layout.item_stock_header, parent, false))
        } else {
            ItemVH(inflater.inflate(R.layout.item_stock_row, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is StockRow.Header -> (holder as HeaderVH).bind(row)
            is StockRow.Item -> (holder as ItemVH).bind(row.product)
        }
    }

    private fun View.color(id: Int) = ContextCompat.getColor(context, id)

    private class HeaderStyle(val icon: Int, val iconColor: Int, val badgeBg: Int, val badgeText: Int)

    inner class HeaderVH(view: View) : RecyclerView.ViewHolder(view){
        private val ivIcon = view.findViewById<ImageView>(R.id.ivHeaderIcon)
        private val tvTitle = view.findViewById<TextView>(R.id.tvHeaderTitle)
        private val tvBadge = view.findViewById<TextView>(R.id.tvHeaderBadge)

        fun bind(row: StockRow.Header) {
            val style = when (row.level) {
                StockRow.Level.CRITICAL ->
                    HeaderStyle(R.drawable.ic_cancel, R.color.red_700, R.color.danger_bg, R.color.red_700)
                StockRow.Level.WARNING ->
                    HeaderStyle(R.drawable.ic_warning, R.color.amber_text, R.color.amber_bg, R.color.amber_text)
                StockRow.Level.NEUTRAL ->
                    HeaderStyle(R.drawable.ic_inventory, R.color.red_700, R.color.white, R.color.red_700)
            }
            ivIcon.setImageResource(style.icon)
            ivIcon.imageTintList = ColorStateList.valueOf(itemView.color(style.iconColor))
            tvTitle.text = row.title
            tvBadge.text = row.badge
            tvBadge.backgroundTintList = ColorStateList.valueOf(itemView.color(style.badgeBg))
            tvBadge.setTextColor(itemView.color(style.badgeText))
        }
    }

    inner class ItemVH(view: View) : RecyclerView.ViewHolder(view) {
        private val tvName = view.findViewById<TextView>(R.id.tvName)
        private val tvStockBadge = view.findViewById<TextView>(R.id.tvStockBadge)
        private val tvMin = view.findViewById<TextView>(R.id.tvMin)
        private val btnRestock = view.findViewById<MaterialButton>(R.id.btnRestock)

        fun bind(p: Product) {
            tvName.text = p.name
            tvMin.text = "• Min: ${p.lowStockThreshold}"

            val unit = p.unit.substringBefore(" /").lowercase()
            val label: String
            val bg: Int
            val fg: Int
            when (p.status) {
                StockStatus.HABIS -> {
                    label = "0 Sisa"; bg = R.color.danger_bg; fg = R.color.red_700
                }
                StockStatus.KRITIS, StockStatus.MENIPIS -> {
                    label = "Sisa ${p.stock} $unit"; bg = R.color.amber_bg; fg = R.color.amber_text
                }
                StockStatus.TERSEDIA -> {
                    label = "Sisa ${p.stock} $unit"; bg = R.color.green_bg; fg = R.color.green_text
                }
            }
            tvStockBadge.text = label
            tvStockBadge.backgroundTintList = ColorStateList.valueOf(itemView.color(bg))
            tvStockBadge.setTextColor(itemView.color(fg))

            val urgent = p.status == StockStatus.HABIS
            val btnBg = if (urgent) R.color.red_700 else R.color.pink_pill_bg
            val btnFg = if (urgent) R.color.white else R.color.red_700
            btnRestock.backgroundTintList = ColorStateList.valueOf(itemView.color(btnBg))
            btnRestock.setTextColor(itemView.color(btnFg))
            btnRestock.iconTint = ColorStateList.valueOf(itemView.color(btnFg))
            btnRestock.setOnClickListener { onRestock(p) }
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }
}
