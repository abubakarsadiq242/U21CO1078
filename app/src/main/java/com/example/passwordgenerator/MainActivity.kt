package com.example.passwordgenerator

import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.passwordgenerator.databinding.ActivityMainBinding

/**
 * Main Activity that handles user interactions and connects the UI to the generation logic.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var passwordLength = 12

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        
        // Generate an initial password on startup
        generatePassword()
    }

    private fun setupListeners() {
        // Handle slider changes for password length
        binding.sliderLength.addOnChangeListener { _, value, _ ->
            passwordLength = value.toInt()
            binding.tvLengthLabel.text = getString(R.string.label_password_length, passwordLength)
        }

        // Generate button click
        binding.btnGenerate.setOnClickListener {
            // Add a simple click animation
            val animation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            binding.btnGenerate.startAnimation(animation)
            
            generatePassword()
        }

        // Copy button click
        binding.btnCopy.setOnClickListener {
            val password = binding.tvGeneratedPassword.text.toString()
            if (password.isNotEmpty()) {
                Utils.copyToClipboard(this, password)
            }
        }
    }

    private fun generatePassword() {
        val uppercase = binding.cbUppercase.isChecked
        val lowercase = binding.cbLowercase.isChecked
        val numbers = binding.cbNumbers.isChecked
        val symbols = binding.cbSymbols.isChecked

        // Check if at least one option is selected
        if (!uppercase && !lowercase && !numbers && !symbols) {
            binding.tvGeneratedPassword.text = getString(R.string.msg_select_option)
            binding.strengthIndicator.setBackgroundColor(ContextCompat.getColor(this, R.color.error))
            return
        }

        val generator = PasswordGenerator(uppercase, lowercase, numbers, symbols)
        val password = generator.generatePassword(passwordLength)
        
        binding.tvGeneratedPassword.text = password
        updateStrengthIndicator(generator.calculateStrength(password))
    }

    private fun updateStrengthIndicator(strength: Int) {
        val colorRes = when (strength) {
            3 -> R.color.strength_strong
            2 -> R.color.strength_medium
            1 -> R.color.strength_medium
            else -> R.color.strength_weak
        }
        binding.strengthIndicator.setBackgroundColor(ContextCompat.getColor(this, colorRes))
    }
}