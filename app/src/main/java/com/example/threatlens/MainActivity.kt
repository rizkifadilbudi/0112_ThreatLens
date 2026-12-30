package com.example.threatlens

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.threatlens.data.local.LocalFileStorage
import com.example.threatlens.data.local.TokenManager
import com.example.threatlens.data.remote.RetrofitClient
import com.example.threatlens.data.repository.ThreatLensRepository
import com.example.threatlens.ui.navigation.ThreatLensApp
import com.example.threatlens.ui.theme.ThreatLensTheme
import com.example.threatlens.viewmodel.AuthViewModel
import com.example.threatlens.viewmodel.MasterViewModel
import com.example.threatlens.viewmodel.ReportViewModel
import com.example.threatlens.viewmodel.ThreatLensViewModelFactory
import com.example.threatlens.viewmodel.WatchlistViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val tokenManager = TokenManager(applicationContext)
        val localFileStorage = LocalFileStorage(applicationContext)
        val api = RetrofitClient.getApi(tokenManager)
        val repository = ThreatLensRepository(api, tokenManager, localFileStorage)
        val factory = ThreatLensViewModelFactory(repository)

        val authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        val reportViewModel = ViewModelProvider(this, factory)[ReportViewModel::class.java]
        val watchlistViewModel = ViewModelProvider(this, factory)[WatchlistViewModel::class.java]
        val masterViewModel = ViewModelProvider(this, factory)[MasterViewModel::class.java]

        setContent {
            ThreatLensTheme {
                ThreatLensApp(
                    authViewModel = authViewModel,
                    reportViewModel = reportViewModel,
                    watchlistViewModel = watchlistViewModel,
                    masterViewModel = masterViewModel
                )
            }
        }
    }
}
