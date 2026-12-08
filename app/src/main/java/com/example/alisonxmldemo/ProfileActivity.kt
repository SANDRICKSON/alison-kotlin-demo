package com.example.alisonxmldemo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.alisonxmldemo.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    private companion object {
        const val TAG = "AuthDebug"
    }

    private val binding by lazy {
        ActivityProfileBinding.inflate(layoutInflater)
    }

    private val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            Log.d(TAG, "ProfileActivity loaded for user: ${currentUser.email} (${currentUser.uid})")
            binding.profileEmailText.text = currentUser.email ?: "ელ-ფოსტა არ არის"
            binding.profileUidText.text = "UID: ${currentUser.uid}"
        } else {
            Log.w(TAG, "No current user found in ProfileActivity. Redirecting to LoginActivity.")
            navigateToLogin()
            return
        }

        binding.logoutButton.setOnClickListener {
            Log.d(TAG, "Logout button clicked for user: ${currentUser.email}")
            auth.signOut()
            Toast.makeText(this, "გამოვიდა სისტემიდან", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
