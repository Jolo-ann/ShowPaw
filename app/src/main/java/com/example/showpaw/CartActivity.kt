package com.example.showpaw

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showpaw.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CartActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()

    private lateinit var btnDeleteSelected: Button
    private lateinit var btnCheckout: Button
    private lateinit var backButton: ImageView

    private val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "guest"
    private val cartRef = FirebaseFirestore.getInstance()
        .collection("carts")
        .document(userEmail)
        .collection("items")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        backButton = findViewById(R.id.backButton)
        btnDeleteSelected = findViewById(R.id.btnDeleteSelected)
        btnCheckout = findViewById(R.id.btnCheckout)
        recyclerView = findViewById(R.id.cartRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)

        cartAdapter = CartAdapter(
            cartItems,
            onItemCheckedChange = { item, isChecked ->
                cartRef.document(item.name).update("isSelected", isChecked)
            },
            onQuantityChanged = { item ->
                cartRef.document(item.name).update("quantity", item.quantity)
                updateCartBadge()
            }
        )

        recyclerView.adapter = cartAdapter

        loadCartItems()
        updateCartBadge()

        backButton.setOnClickListener { finish() }

        btnDeleteSelected.setOnClickListener { deleteSelectedItems() }
    }

    private fun loadCartItems() {
        cartRef.get().addOnSuccessListener { snapshot ->
            cartItems.clear()
            for (doc in snapshot.documents) {
                val name = doc.getString("name") ?: continue
                val quantity = (doc.getLong("quantity") ?: 1L).toInt()
                val price = doc.getDouble("price") ?: 0.0
                val isSelected = doc.getBoolean("isSelected") ?: false
                // Default image if missing
                val imageResId = doc.getLong("imageResId")?.toInt() ?: R.drawable.showpaw

                cartItems.add(CartItem(imageResId, name, price, quantity, isSelected))
            }
            cartAdapter.notifyDataSetChanged()
            updateCartBadge()
        }.addOnFailureListener {
            it.printStackTrace()
        }
    }


    private fun deleteSelectedItems() {
        val selectedItems = cartItems.filter { it.isSelected }
        for (item in selectedItems) {
            cartRef.document(item.name).delete()
        }
        cartItems.removeAll { it.isSelected }
        cartAdapter.notifyDataSetChanged()
        updateCartBadge()
    }

    private fun updateCartBadge() {
        BottomNavBadgeHelper.updateBadge(this)
    }
}
