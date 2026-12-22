package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val preferences = getPreferences(MODE_PRIVATE)
        val initialPreferences = NotificationPreferences(
            email = preferences.getBoolean("email", true),
            push = preferences.getBoolean("push", true),
            sms = preferences.getBoolean("sms", false)
        )
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                NotificationScreen(
                    initialPreferences = initialPreferences,
                    onBack = { finish() },
                    onSave = { updated ->
                        preferences.edit()
                            .putBoolean("email", updated.email)
                            .putBoolean("push", updated.push)
                            .putBoolean("sms", updated.sms)
                            .apply()
                        Toast.makeText(this, R.string.preferences_saved, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}
