package com.wowforever.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.wowforever.companion.ui.CharacterScreen
import com.wowforever.companion.ui.WowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WowTheme { CharacterScreen() } }
    }
}
