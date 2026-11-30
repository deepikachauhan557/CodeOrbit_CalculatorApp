package com.example.calculator

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.calculator.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("calc_prefs", MODE_PRIVATE)
        binding.switchButtonSounds.isChecked = prefs.getBoolean("button_sounds", false)

        binding.btnBackSettings.setOnClickListener {
            finish()
        }

        binding.switchButtonSounds.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("button_sounds", isChecked).apply()
        }

        binding.tvOpenSource.setOnClickListener {
            Toast.makeText(
                this,
                "Built with AndroidX, Material & Kotlin standard libraries.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}