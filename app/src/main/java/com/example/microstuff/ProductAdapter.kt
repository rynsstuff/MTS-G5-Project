package com.example.microstuff

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import java.text.NumberFormat
import java.util.Locale
import com.example.microstuff.model.Product
import com.example.microstuff.model.StockStatus

class ProductAdapter(private val onMoreClicks: (Product, View) -> Unit): ListAdapter<Product, ProductAdapter.VH>(Diff) {
    class VH(view: View): RecyclerView.ViewHolder(view){
        val card: MaterialCardView = view.findViewById(R.id.card)
        val ivProduct: ImageView = view.findViewById(R.id.ivProduct)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvSku: TextView = view.findViewById(R.id.tvSku)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val ivMore: ImageView = view.findViewById(R.id.ivMore)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvStock: TextView = view.findViewById(R.id.tvStock)
    }

    private class StatusStyle(
        val label: String,
        val bg: Int,
        val fg: Int,
        val icon: Int,
        val stockColor: Int
    )

    private object Diff: DiffUtil.ItemCallback<Product>(){
        override fun areItemsTheSame(a: Product, b: Product) = a.id == b.id
        override fun areContentsTheSame(a: Product, b: Product) = a == b
    }

    private val rupiah = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = getItem(position)
        val ctx = holder.itemView.context
        fun color(id: Int) = ContextCompat.getColor(ctx, id)

        holder.tvName.text = p.name
        holder.tvSku.text = "SKU: ${p.barcode} • ${p.category}"
        holder.tvPrice.text = "Rp ${rupiah.format(p.price)}"
        holder.tvStock.text = "${p.stock} pcs"

        if (p.imageRes != null) holder.ivProduct.setImageResource(p.imageRes)
        else holder.ivProduct.setImageDrawable(null)

        val s = when(p.status){
            StockStatus.TERSEDIA -> StatusStyle("Tersedia", color(R.color.green_bg), color(R.color.green_text), R.drawable.ic_check_circle, color(R.color.text_secondary))
            StockStatus.MENIPIS -> StatusStyle("Menipis", color(R.color.amber_bg), color(R.color.amber_text), R.drawable.ic_warning, color(R.color.amber_text))
            StockStatus.KRITIS -> StatusStyle("Kritis", color(R.color.amber_bg), color(R.color.amber_text), R.drawable.ic_warning, color(R.color.amber_text))
            StockStatus.HABIS -> StatusStyle("Habis", color(R.color.danger_bg), color(R.color.danger_text), R.drawable.ic_cancel, color(R.color.danger_text))
        }

        holder.tvStatus.text = s.label
        holder.tvStatus.setTextColor(s.fg)
        holder.tvStatus.backgroundTintList = ColorStateList.valueOf(s.bg)
        holder.tvStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(s.icon, 0, 0, 0)
        TextViewCompat.setCompoundDrawableTintList(holder.tvStatus, ColorStateList.valueOf(s.fg))
        holder.tvStock.setTextColor(s.stockColor)

        val habis = p.status == StockStatus.HABIS
        holder.card.setCardBackgroundColor(color(if (habis) R.color.red_50 else R.color.white))
        holder.ivProduct.alpha = if (habis) 0.5f else 1f

        holder.ivMore.setOnClickListener { onMoreClicks(p, it) }
    }


}