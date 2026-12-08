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
import com.example.alisonxmldemo.databinding.ActivitySignUpBinding
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

class SignUpActivity : AppCompatActivity() {

    private companion object {
        const val TAG = "AuthDebug"
    }

    private val binding by lazy {
        ActivitySignUpBinding.inflate(layoutInflater)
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

        binding.signUpButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()
            val confirmPassword = binding.confirmPasswordInput.text.toString().trim()

            Log.d(TAG, "Sign Up button clicked with email: $email")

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

            if (password.length < 6) {
                binding.passwordInput.error = "პაროლი უნდა შედგებოდეს მინიმუმ 6 სიმბოლოსგან"
                binding.passwordInput.requestFocus()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                binding.confirmPasswordInput.error = "პაროლები არ ემთხვევა ერთმანეთს"
                binding.confirmPasswordInput.requestFocus()
                return@setOnClickListener
            }

            registerUser(email, password)
        }

        binding.googleButton.setOnClickListener {
            Log.d(TAG, "Google Sign-In button clicked in Sign Up")
            signInWithGoogle()
        }

        binding.loginRedirectText.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser(email: String, pass: String) {
        Log.d(TAG, "Attempting email registration for: $email")
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Email registration successful for user: ${auth.currentUser?.uid}")
                    Toast.makeText(this, "რეგისტრაცია წარმატებულია!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    finish()
                } else {
                    Log.e(TAG, "Email registration failed", task.exception)
                    Toast.makeText(
                        this,
                        "რეგისტრაცია ვერ მოხერხდა: ${task.exception?.localizedMessage}",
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

        Log.d(TAG, "Initiating Google Sign-In in Sign Up")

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
                val credentialManager = CredentialManager.create(this@SignUpActivity)
                val result = credentialManager.getCredential(
                    context = this@SignUpActivity,
                    request = request
                )
                Log.d(TAG, "Credential Manager returned result successfully in Sign Up")
                handleGoogleCredential(result.credential, rawNonce)
            } catch (e: GetCredentialCancellationException) {
                Log.d(TAG, "Google Sign-In cancelled by user in Sign Up: ${e.localizedMessage}")
            } catch (e: NoCredentialException) {
                Log.e(TAG, "NoCredentialException during Google Sign-In in Sign Up", e)
                Toast.makeText(this@SignUpActivity, "მოწყობილობაზე არ მოიძებნა Google ანგარიში", Toast.LENGTH_SHORT).show()
            } catch (e: GetCredentialException) {
                Log.e(TAG, "GetCredentialException during Google Sign-In in Sign Up", e)
                Toast.makeText(this@SignUpActivity, "Google Sign-In failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "General Exception during Google Sign-In in Sign Up", e)
                Toast.makeText(this@SignUpActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleGoogleCredential(credential: Credential, rawNonce: String) {
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val googleIdToken = googleIdTokenCredential.idToken
                Log.d(TAG, "Successfully extracted Google ID Token in Sign Up. Authenticating with Firebase...")

                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, rawNonce)

                auth.signInWithCredential(authCredential)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Firebase Google Auth successful in Sign Up for user: ${auth.currentUser?.uid}")
                            Toast.makeText(this, "Google-ით ავტორიზაცია წარმატებულია!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, ProfileActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            finish()
                        } else {
                            Log.e(TAG, "Firebase Google Auth failed in Sign Up", task.exception)
                            Toast.makeText(this, "Firebase Auth failed: ${task.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing Google credential data in Sign Up", e)
                Toast.makeText(this, "Error parsing credential: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Log.e(TAG, "Unexpected credential type received in Sign Up: ${credential.type}")
            Toast.makeText(this, "Unexpected credential type", Toast.LENGTH_SHORT).show()
        }
    }
}
