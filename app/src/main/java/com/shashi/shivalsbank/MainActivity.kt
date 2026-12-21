package com.shashi.shivalsbank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import com.shashi.shivalsbank.core.navigation.BankingNavHost
import com.shashi.shivalsbank.ui.theme.ShivaLSBankTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShivaLSBankTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BankingNavHost(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

