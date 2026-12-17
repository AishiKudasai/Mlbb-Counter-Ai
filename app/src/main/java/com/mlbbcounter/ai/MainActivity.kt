package com.mlbbcounter.ai

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            AppTheme {
                var open by rememberSaveable { mutableStateOf<Feature?>(null) }
                BackHandler(enabled = open != null) { open = null }
                val feature = open
                if (feature == null) Dashboard(onOpen = {
                    if (it == Feature.SCREEN_READER)
                        startActivity(Intent(this, CaptureActivity::class.java))
                    else open = it
                })
                else if (feature == Feature.HEROES) HeroScreen(onBack = { open = null })
                else if (feature == Feature.DRAFT) DraftScreen(onBack = { open = null })
                else if (feature == Feature.COUNTERS) CounterScreen(onBack = { open = null })
                else if (feature == Feature.BANS) BanScreen(onBack = { open = null })
                else if (feature == Feature.ITEMS || feature == Feature.EMBLEMS) BuildScreen(onBack = { open = null })
                else if (feature == Feature.META) MetaScreen(onBack = { open = null })
                else if (feature == Feature.SYNC) DataScreen(onBack = { open = null })
                else PendingScreen(feature, onBack = { open = null })
            }
        }
    }
}
