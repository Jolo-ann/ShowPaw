package com.example.showpaw

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ShoppingAdapter(
    private val items: List<Items>,
    private val onAddToCart: (Items) -> Unit
) : RecyclerView.Adapter<ShoppingAdapter.ShopViewHolder>() {

    inner class ShopViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkbox: CheckBox = itemView.findViewById(R.id.itemCheckbox)
        val image: ImageView = itemView.findViewById(R.id.itemImage)
        val name: TextView = itemView.findViewById(R.id.itemName)
        val price: TextView = itemView.findViewById(R.id.itemPrice)
        val qty: TextView = itemView.findViewById(R.id.itemQuantity)
        val btnAdd: Button = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShopViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return ShopViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ShopViewHolder, position: Int) {
        val item = items[position]

        holder.image.setImageResource(item.imageResId)
        holder.name.text = item.heading

        // Hide unwanted fields for shopping mode
        holder.checkbox.visibility = View.GONE
        holder.price.visibility = View.GONE
        holder.qty.visibility = View.GONE

        holder.btnAdd.setOnClickListener {
            onAddToCart(item)
        }
    }
}
