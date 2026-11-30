package com.example.microstuff.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.microstuff.R
import com.example.microstuff.model.CartItem
import com.example.microstuff.utils.CurrencyFormatter

class CartAdapter(
    private val items: MutableList<CartItem>,
    private val onIncrease: (CartItem) -> Unit,
    private val onDecrease: (CartItem) -> Unit,
    private val onRemove: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCartItemName: TextView = itemView.findViewById(R.id.tvCartItemName)
        val tvCartFormula: TextView = itemView.findViewById(R.id.tvCartFormula)
        val tvCartSubtotal: TextView = itemView.findViewById(R.id.tvCartSubtotal)
        val btnMinus: TextView = itemView.findViewById(R.id.btnMinus)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnPlus: TextView = itemView.findViewById(R.id.btnPlus)
        val btnDeleteItem: ImageButton = itemView.findViewById(R.id.btnDeleteItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val unitPriceFormatted = CurrencyFormatter.formatRupiah(item.product.price)
        val subtotalFormatted = CurrencyFormatter.formatRupiah(item.subtotal)

        holder.tvCartItemName.text = item.product.cartName
        holder.tvCartFormula.text = "$unitPriceFormatted × ${item.quantity} = "
        holder.tvCartSubtotal.text = subtotalFormatted
        holder.tvQuantity.text = item.quantity.toString()

        holder.btnPlus.setOnClickListener { onIncrease(item) }
        holder.btnMinus.setOnClickListener { onDecrease(item) }
        holder.btnDeleteItem.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount(): Int = items.size
}