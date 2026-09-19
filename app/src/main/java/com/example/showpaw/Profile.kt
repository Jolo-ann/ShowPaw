package com.example.showpaw

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Profile : Fragment() {

    private lateinit var profileImage: ImageView
    private lateinit var uploadButton: Button
    private lateinit var deleteButton: Button
    private lateinit var logoutButton: Button
    private lateinit var contactSupportButton: Button
    private lateinit var profileName: TextView
    private lateinit var profileEmail: TextView

    private val PICK_IMAGE_REQUEST = 100
    private var imageUri: Uri? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        profileImage = view.findViewById(R.id.profile_image)
        uploadButton = view.findViewById(R.id.upload_photo_button)
        deleteButton = view.findViewById(R.id.delete_photo_button)
        logoutButton = view.findViewById(R.id.logout_button)
        contactSupportButton = view.findViewById(R.id.contact_support_button)
        profileName = view.findViewById(R.id.profile_name)
        profileEmail = view.findViewById(R.id.profile_email)

        loadUserProfile()

        uploadButton.setOnClickListener {
            pickImageFromGallery()
        }

        deleteButton.setOnClickListener {
            profileImage.setImageResource(R.drawable.profilebutton)
            imageUri = null
            Toast.makeText(requireContext(), "Profile photo removed", Toast.LENGTH_SHORT).show()
        }

        logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        contactSupportButton.setOnClickListener {
            Toast.makeText(requireContext(), "Contacting customer service...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<ImageView>(R.id.orders_icon).setOnClickListener {
            Toast.makeText(requireContext(), "Orders clicked", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<ImageView>(R.id.to_ship_icon).setOnClickListener {
            Toast.makeText(requireContext(), "To Ship clicked", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<ImageView>(R.id.cancelled_icon).setOnClickListener {
            Toast.makeText(requireContext(), "Cancelled clicked", Toast.LENGTH_SHORT).show()
        }

        return view
    }

    private fun loadUserProfile() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val firstName = doc.getString("firstName") ?: ""
                    val lastName = doc.getString("lastName") ?: ""
                    val email = doc.getString("email") ?: ""

                    profileName.text = "$firstName $lastName"
                    profileEmail.text = email
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.data
            profileImage.setImageURI(imageUri)
        }
    }
}
