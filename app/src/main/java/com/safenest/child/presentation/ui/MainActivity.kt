package com.safenest.child.presentation.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.ui.components.GlassCommandCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.BluePrimary
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dataStore: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        var isLoading by mutableStateOf(true)
        
        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "SafeNest",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(48.dp))
                        
                        if (isLoading) {
                            CircularProgressIndicator(color = BluePrimary)
                        } else {
                            GlassCommandCard(
                                icon = Icons.Default.PlayArrow,
                                title = "Get Started",
                                description = "Pair with Parent device",
                                color = BluePrimary,
                                onClick = {
                                    startActivity(Intent(this@MainActivity, PairingActivity::class.java))
                                }
                            )
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            checkSetupStatus { loading -> isLoading = loading }
        }
    }

    private suspend fun checkSetupStatus(setLoading: (Boolean) -> Unit) {
        val setupComplete = dataStore.isSetupComplete()

        if (setupComplete) {
            startMonitoringService()
            navigateToStatus()
        } else {
            setLoading(false)
        }
    }

    private fun startMonitoringService() {
        val intent = Intent(this, MainMonitoringService::class.java)
        startForegroundService(intent)
    }

    private fun navigateToStatus() {
        startActivity(Intent(this, ChildStatusActivity::class.java))
        finish()
    }
}
