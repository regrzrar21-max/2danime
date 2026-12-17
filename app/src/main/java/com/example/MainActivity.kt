package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.KurdiMotionApp
import com.example.ui.theme.KurdiMotionTheme
import com.example.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KurdiMotionTheme {
                val studioViewModel: StudioViewModel = viewModel()
                KurdiMotionApp(studioViewModel = studioViewModel)
            }
        }
    }
}
