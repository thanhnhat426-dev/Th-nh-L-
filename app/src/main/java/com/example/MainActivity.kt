package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ai.AiAssistantViewModel
import com.example.ai.configureAppCheck
import com.example.data.LearningProgressRepository
import com.example.ui.MarineQrMainScreen
import com.example.ui.theme.MarineQrTheme

class MainActivity : ComponentActivity() {

    private val aiViewModel: AiAssistantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModel operations
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge matching VMU Navy top header and light white bottom navigation bar
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#003B73")),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val progressRepository = LearningProgressRepository(applicationContext)

        setContent {
            MarineQrTheme {
                MarineQrMainScreen(
                    aiViewModel = aiViewModel,
                    progressRepository = progressRepository
                )
            }
        }
    }
}
