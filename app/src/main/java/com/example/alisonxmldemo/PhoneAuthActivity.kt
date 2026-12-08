package com.example.alisonxmldemo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.alisonxmldemo.databinding.ActivityPhoneAuthBinding
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import java.util.concurrent.TimeUnit

class PhoneAuthActivity : AppCompatActivity() {
    private val TAG = "PhoneAuthActivity"
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val binding by lazy {
        ActivityPhoneAuthBinding.inflate(layoutInflater)
    }
    private val databaseReference = FirebaseDatabase.getInstance().reference.child("my_users")

    var verifivationCode = ""

    lateinit var mCallbacks : PhoneAuthProvider.OnVerificationStateChangedCallbacks

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.buttonBackToLogin.setOnClickListener {
            finish()
        }

        binding.buttonSendVerification.setOnClickListener {
            val userPhoneNumber = binding.editTextPhoneNumber.text.toString().trim()
            Log.d(TAG, "Attempting to send verification code to: $userPhoneNumber")
            if (userPhoneNumber.isEmpty()) {
                Toast.makeText(this, "Please enter a phone number", Toast.LENGTH_SHORT).show()
                Log.w(TAG, "Phone number is empty")
                return@setOnClickListener
            }
            val options =
                PhoneAuthOptions.newBuilder(auth).setPhoneNumber(userPhoneNumber).setTimeout(
                    60L,
                    TimeUnit.SECONDS
                ).setActivity(this@PhoneAuthActivity).setCallbacks(mCallbacks).build()

            PhoneAuthProvider.verifyPhoneNumber(options)
            Toast.makeText(this, "Sending verification code...", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "PhoneAuthProvider.verifyPhoneNumber initiated")
        }

        binding.buttonVerifyCode.setOnClickListener {
            signInWithSmsCode()
        }

        mCallbacks = object  : PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
            override fun onVerificationCompleted(p0: PhoneAuthCredential) {
                Log.d(TAG, "onVerificationCompleted: Success")
                signInWithPhoneAuthCredential(p0)
            }

            override fun onVerificationFailed(p0: FirebaseException) {
                Log.e(TAG, "onVerificationFailed: ${p0.message}", p0)
                Toast.makeText(this@PhoneAuthActivity, "Verification failed: ${p0.message}", Toast.LENGTH_LONG).show()
            }

            override fun onCodeSent(p0: String, p1: PhoneAuthProvider.ForceResendingToken) {
                super.onCodeSent(p0, p1)
                Log.d(TAG, "onCodeSent: verificationId = $p0")
                verifivationCode = p0
                Toast.makeText(this@PhoneAuthActivity, "Verification code sent.", Toast.LENGTH_SHORT).show()
            }

        }
    }

    fun signInWithSmsCode(){
        val userEnterCode = binding.editTextVerificationCode.text.toString().trim()
        Log.d(TAG, "signInWithSmsCode: verificationCode=$verifivationCode, userEnterCode=$userEnterCode")
        if (verifivationCode.isEmpty()) {
            Toast.makeText(this, "Please request verification code first", Toast.LENGTH_SHORT).show()
            Log.w(TAG, "verifivationCode is empty")
            return
        }
        if (userEnterCode.isEmpty()) {
            Toast.makeText(this, "Please enter verification code", Toast.LENGTH_SHORT).show()
            Log.w(TAG, "userEnterCode is empty")
            return
        }
        val credential = PhoneAuthProvider.getCredential(verifivationCode, userEnterCode)
        signInWithPhoneAuthCredential(credential)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        Log.d(TAG, "signInWithPhoneAuthCredential: Signing in with credential...")
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "signInWithCredential: Success")
                    val firebaseUser = auth.currentUser
                    val userId = firebaseUser?.uid ?: databaseReference.push().key.toString()
                    val phone = firebaseUser?.phoneNumber ?: "Phone User"
                    val user = Users(userId, "Phone User", 0, phone)

                    databaseReference.child(userId).setValue(user)
                        .addOnCompleteListener {
                            Toast.makeText(this, "Phone authentication successful!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            finish()
                        }
                } else {
                    Log.e(TAG, "signInWithCredential: Failure", task.exception)
                    Toast.makeText(this, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}
