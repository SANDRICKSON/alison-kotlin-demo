package com.example.alisonxmldemo

import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import com.example.alisonxmldemo.databinding.ActivityChangeThemeBinding


class ChangeThemeActivity : AppCompatActivity() {
    private val binding by lazy { ActivityChangeThemeBinding.inflate(layoutInflater) }
    private val sharedPreferences: SharedPreferences by lazy {
        getSharedPreferences("Dark Theme", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val isDark = sharedPreferences.getBoolean("switch", false)
        binding.themeSwitch.isChecked = isDark

        binding.themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            sharedPreferences.edit { putBoolean("switch", isChecked) }
        }
    }

    override fun onResume() {
        super.onResume()
        val isDark = sharedPreferences.getBoolean("switch", false)
        if (binding.themeSwitch.isChecked != isDark) {
            binding.themeSwitch.isChecked = isDark
        }
    }
}