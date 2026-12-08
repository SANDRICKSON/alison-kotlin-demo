package com.example.alisonxmldemo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.alisonxmldemo.databinding.ActivityLoginBinding
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

class LoginActivity : AppCompatActivity() {

    private companion object {
        const val TAG = "AuthDebug"
    }

    private val binding by lazy {
        ActivityLoginBinding.inflate(layoutInflater)
    }

    private val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.loginButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            Log.d(TAG, "Login button clicked with email: $email")

            if (email.isEmpty()) {
                binding.emailInput.error = "გთხოვთ შეიყვანოთ ელ-ფოსტა"
                binding.emailInput.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.passwordInput.error = "გთხოვთ შეიყვანოთ პაროლი"
                binding.passwordInput.requestFocus()
                return@setOnClickListener
            }

            loginUser(email, password)
        }

        binding.googleButton.setOnClickListener {
            Log.d(TAG, "Google Sign-In button clicked")
            signInWithGoogle()
        }

        binding.signUpRedirectText.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }

    private fun loginUser(email: String, pass: String) {
        Log.d(TAG, "Attempting email login for: $email")
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Email login successful for user: ${auth.currentUser?.uid}")
                    Toast.makeText(this, "წარმატებული ავტორიზაცია!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    finish()
                } else {
                    Log.e(TAG, "Email login failed", task.exception)
                    Toast.makeText(
                        this,
                        "ავტორიზაცია ვერ მოხერხდა: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun signInWithGoogle() {
        val rawNonce = UUID.randomUUID().toString()
        val bytes = rawNonce.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

        Log.d(TAG, "Initiating Google Sign-In with Credential Manager")

        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId("838711003487-cvvcv2s8fo5ls4ueepd3o98cn0sumhc0.apps.googleusercontent.com")
            .setNonce(hashedNonce)
            .build()

        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val credentialManager = CredentialManager.create(this@LoginActivity)
                val result = credentialManager.getCredential(
                    context = this@LoginActivity,
                    request = request
                )
                Log.d(TAG, "Credential Manager returned result successfully")
                handleGoogleCredential(result.credential, rawNonce)
            } catch (e: GetCredentialCancellationException) {
                Log.d(TAG, "Google Sign-In cancelled by user: ${e.localizedMessage}")
            } catch (e: NoCredentialException) {
                Log.e(TAG, "NoCredentialException during Google Sign-In", e)
                Toast.makeText(this@LoginActivity, "მოწყობილობაზე არ მოიძებნა Google ანგარიში", Toast.LENGTH_SHORT).show()
            } catch (e: GetCredentialException) {
                Log.e(TAG, "GetCredentialException during Google Sign-In", e)
                Toast.makeText(this@LoginActivity, "Google Sign-In failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "General Exception during Google Sign-In", e)
                Toast.makeText(this@LoginActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleGoogleCredential(credential: Credential, rawNonce: String) {
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val googleIdToken = googleIdTokenCredential.idToken
                Log.d(TAG, "Successfully extracted Google ID Token. Authenticating with Firebase...")

                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, rawNonce)

                auth.signInWithCredential(authCredential)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Firebase Google Auth successful for user: ${auth.currentUser?.uid}")
                            Toast.makeText(this, "Google-ით ავტორიზაცია წარმატებულია!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, ProfileActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            finish()
                        } else {
                            Log.e(TAG, "Firebase Google Auth failed", task.exception)
                            Toast.makeText(this, "Firebase Auth failed: ${task.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing Google credential data", e)
                Toast.makeText(this, "Error parsing credential: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Log.e(TAG, "Unexpected credential type received: ${credential.type}")
            Toast.makeText(this, "Unexpected credential type", Toast.LENGTH_SHORT).show()
        }
    }
}
