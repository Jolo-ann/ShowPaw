package com.example.showpaw

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.showpaw.model.CartItem

class CartAdapter(
    private val cartItems: MutableList<CartItem>,
    private val onItemCheckedChange: (CartItem, Boolean) -> Unit,
    private val onQuantityChanged: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemCheckbox: CheckBox = itemView.findViewById(R.id.itemCheckbox)
        val itemImage: ImageView = itemView.findViewById(R.id.itemImage)
        val itemName: TextView = itemView.findViewById(R.id.itemName)
        val itemPrice: TextView = itemView.findViewById(R.id.itemPrice)
        val itemQuantity: TextView = itemView.findViewById(R.id.itemQuantity)

        val btnIncrease: Button = itemView.findViewById(R.id.btnIncrease)
        val btnDecrease: Button = itemView.findViewById(R.id.btnDecrease)

        val btnAddToCart: Button = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun getItemCount(): Int = cartItems.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]

        holder.itemName.text = item.name
        holder.itemPrice.text = "$${String.format("%.2f", item.price)}"
        holder.itemQuantity.text = item.quantity.toString()
        holder.itemCheckbox.isChecked = item.isSelected

        holder.itemCheckbox.setOnCheckedChangeListener { _, isChecked ->
            item.isSelected = isChecked
            onItemCheckedChange(item, isChecked)
        }

        holder.itemImage.setImageResource(item.imageResId)

        // Hide Add to Cart button inside Cart
        holder.btnAddToCart.visibility = View.GONE

        // Increase quantity
        holder.btnIncrease.setOnClickListener {
            item.quantity++
            holder.itemQuantity.text = item.quantity.toString()
            onQuantityChanged(item)
        }

        // Decrease quantity
        holder.btnDecrease.setOnClickListener {
            if (item.quantity > 1) {
                item.quantity--
                holder.itemQuantity.text = item.quantity.toString()
                onQuantityChanged(item)
            }
        }
    }
}
