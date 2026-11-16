package com.pranoy.weddingcheck

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pranoy.weddingcheck.data.AuthSession
import com.pranoy.weddingcheck.ui.home.HomeRoute
import com.pranoy.weddingcheck.ui.home.HomeViewModel
import com.pranoy.weddingcheck.ui.home.LoginScreen
import com.pranoy.weddingcheck.ui.theme.Cream
import com.pranoy.weddingcheck.ui.theme.WeddingCheckTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
                val context = LocalContext.current
                val auth = remember { AuthSession(context.applicationContext) }
                var signedIn by remember { mutableStateOf<Boolean?>(if (auth.hasSession()) null else false) }
                LaunchedEffect(signedIn) {
                    if (signedIn == null) {
                        signedIn = withContext(Dispatchers.IO) { auth.accessToken() != null }
                    }
                }
                when (signedIn) {
                    null -> Box(Modifier.fillMaxSize().background(Cream))
                    false -> LoginScreen(auth) { signedIn = true }
                    true -> HomeRoute(viewModel())
                }
            }
        }
    }
}
