package com.example.microstuff.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.microstuff.R
import com.example.microstuff.model.Product
import com.example.microstuff.utils.CurrencyFormatter
import com.google.android.material.button.MaterialButton

class BestSellerAdapter(
    private var products: List<Product>,
    private val onAddClicked: (Product) -> Unit
) : RecyclerView.Adapter<BestSellerAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProductImage: ImageView = itemView.findViewById(R.id.ivProductImage)
        val tvStockBadge: TextView = itemView.findViewById(R.id.tvStockBadge)
        val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvProductPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val btnQuickAdd: MaterialButton = itemView.findViewById(R.id.btnQuickAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_best_seller, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.ivProductImage.setImageResource(product.imageRes)
        holder.tvStockBadge.text = "Stok ${product.stock}"
        holder.tvProductName.text = product.name
        holder.tvProductPrice.text = CurrencyFormatter.formatRupiah(product.price)

        val isAvailable = product.stock > 0
        holder.btnQuickAdd.isEnabled = isAvailable
        holder.btnQuickAdd.text = if (isAvailable) "+ Tambah" else "Habis"

        holder.btnQuickAdd.setOnClickListener {
            it.animate().scaleX(0.93f).scaleY(0.93f).setDuration(70).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(70).start()
            }.start()
            onAddClicked(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateData(newList: List<Product>) {
        products = newList
        notifyDataSetChanged()
    }
}