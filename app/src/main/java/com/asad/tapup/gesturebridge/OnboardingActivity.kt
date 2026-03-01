package com.asad.tapup.gesturebridge

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        findViewById<Button>(R.id.btn_accessibility).setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btn_default_launcher).setOnClickListener {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            val flags = Intent.FLAG_ACTIVITY_NEW_TASK
            intent.addFlags(flags)
            try {
                startActivity(intent)
            } catch (e: Exception) {
                // Fallback for older Android versions
                val fallbackIntent = Intent(Settings.ACTION_SETTINGS)
                fallbackIntent.addFlags(flags)
                startActivity(fallbackIntent)
            }
        }
    }
}
