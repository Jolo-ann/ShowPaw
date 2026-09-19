package com.example.showpaw

import android.app.Activity
import android.content.Intent
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object BottomNavBadgeHelper {

    fun updateBadge(activity: Activity) {
        val bottomNav = activity.findViewById<BottomNavigationView>(R.id.bottomNavigationView)
            ?: return

        val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "guest"

        FirebaseFirestore.getInstance()
            .collection("carts")
            .document(userEmail)
            .collection("items")
            .get()
            .addOnSuccessListener { snapshot ->
                val count = snapshot.size()
                val badge: BadgeDrawable = bottomNav.getOrCreateBadge(R.id.cart)
                badge.isVisible = count > 0
                badge.number = count
            }
            .addOnFailureListener {
                it.printStackTrace()
            }
    }

    fun openCart(activity: Activity) {
        activity.startActivity(Intent(activity, CartActivity::class.java))
    }
}
