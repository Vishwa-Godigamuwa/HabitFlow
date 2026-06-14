package com.example.habitflow

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Check login status after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            checkLoginStatus()
        }, 3000) // 3000 milliseconds = 3 seconds
    }

    private fun checkLoginStatus() {
        val prefs = getSharedPreferences("HabitFlow", MODE_PRIVATE)
        val loggedInUser = prefs.getString("logged_in_user", null)

        val intent = if (loggedInUser != null) {
            // User is logged in - skip onboarding, go to main app
            Intent(this, MainActivity::class.java)
        } else {
            // User is not logged in - always show onboarding first
            Intent(this, OnboardingActivity::class.java)
        }

        startActivity(intent)
        finish()
    }
}