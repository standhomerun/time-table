package com.pranoy.weddingcheck

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pranoy.weddingcheck.ui.home.HomeRoute
import com.pranoy.weddingcheck.ui.home.HomeViewModel
import com.pranoy.weddingcheck.ui.theme.WeddingCheckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cream = Color.parseColor("#F7F0E8")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(cream, cream),
            navigationBarStyle = SystemBarStyle.light(cream, cream),
        )
        setContent {
            WeddingCheckTheme {
                val viewModel: HomeViewModel = viewModel()
                HomeRoute(viewModel)
            }
        }
    }
}
