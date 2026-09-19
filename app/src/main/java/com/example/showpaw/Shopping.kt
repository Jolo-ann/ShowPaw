package com.example.showpaw

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showpaw.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Shopping : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var itemList: ArrayList<Items>
    private lateinit var filteredList: ArrayList<Items>
    private lateinit var shoppingAdapter: ShoppingAdapter
    private lateinit var searchInput: EditText
    private lateinit var noResultsText: TextView

    private lateinit var imageId: Array<Int>
    private lateinit var heading: Array<String>

    private val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "guest"
    private val cartRef = FirebaseFirestore.getInstance()
        .collection("carts")
        .document(userEmail)
        .collection("items")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_shopping, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        searchInput = view.findViewById(R.id.searchInput)
        noResultsText = view.findViewById(R.id.noResultsText)

        imageId = arrayOf(
            R.drawable.bucket_hat,
            R.drawable.suit_jacket,
            R.drawable.christmas_dress,
            R.drawable.reindeer_costume,
            R.drawable.fleece_winter_coat,
            R.drawable.doctor_costume,
            R.drawable.flower_girl,
            R.drawable.reeses_costume,
            R.drawable.cute_pink_dress,
            R.drawable.warm_jumpsuit
        )

        heading = arrayOf(
            "Crochet Bucket Cat",
            "Suit Jacket",
            "Christmas Tree Costume",
            "Reindeer Costume",
            "Fleece Winter Coat",
            "Doctor Costume",
            "Flower Girl",
            "Reeses Costume",
            "Cute Pink Dress",
            "Warm Jumpsuit"
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)

        itemList = ArrayList()
        for (i in imageId.indices) {
            itemList.add(Items(imageId[i], heading[i]))
        }

        filteredList = ArrayList()
        filteredList.addAll(itemList)

        shoppingAdapter = ShoppingAdapter(filteredList) { item ->
            addItemToCart(item)
        }

        recyclerView.adapter = shoppingAdapter

        searchInput.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                filterItems(searchInput.text.toString())
                true
            } else false
        }
    }

    private fun filterItems(query: String) {
        filteredList.clear()
        if (query.isEmpty()) {
            filteredList.addAll(itemList)
            noResultsText.visibility = View.GONE
        } else {
            val searchQuery = query.trim().lowercase()
            for (item in itemList) {
                if (item.heading.lowercase().contains(searchQuery)) {
                    filteredList.add(item)
                }
            }
            noResultsText.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
        }

        shoppingAdapter = ShoppingAdapter(filteredList) { item ->
            addItemToCart(item)
        }
        recyclerView.adapter = shoppingAdapter
    }

    private fun addItemToCart(item: Items) {
        val cartItem = CartItem(
            imageResId = item.imageResId,
            name = item.heading,
            price = 0.0,
            quantity = 1,
            isSelected = false
        )

        val itemRef = cartRef.document(item.heading)

        itemRef.get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                Toast.makeText(requireContext(), "Already in cart!", Toast.LENGTH_SHORT).show()
            } else {
                itemRef.set(cartItem).addOnSuccessListener {
                    Toast.makeText(requireContext(), "Added to cart", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
