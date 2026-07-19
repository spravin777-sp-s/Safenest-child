package com.safenest.child.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.ui.components.GlassCard
import com.safenest.child.ui.components.GlassCommandCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.BluePrimary
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : ComponentActivity() {

    @Inject
    lateinit var dataStore: DataStoreManager

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            lifecycleScope.launch {
                onAuthSuccess()
            }
            return
        }

        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    LoginScreen()
                }
            }
        }
    }

    @Composable
    private fun LoginScreen() {
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                padding = 32.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SafeNest Child",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap below to continue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryText.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(32.dp))

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    if (isLoading) {
                        CircularProgressIndicator(color = BluePrimary)
                    } else {
                        GlassCommandCard(
                            icon = Icons.Default.Add,
                            title = "Continue",
                            description = "Start using SafeNest",
                            color = BluePrimary,
                            onClick = { anonymousLogin() { loading -> isLoading = loading } }
                        )
                    }
                }
            }
        }
    }

    private fun anonymousLogin(setLoading: (Boolean) -> Unit) {
        setLoading(true)
        lifecycleScope.launch {
            try {
                // Child device uses anonymous auth — no email/password needed
                auth.signInAnonymously().await()
                Log.d(TAG, "Anonymous auth successful, uid=${auth.currentUser?.uid}")
                onAuthSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Anonymous auth failed", e)
                FirebaseCrashlytics.getInstance().recordException(e)
                setLoading(false)
                Toast.makeText(this@LoginActivity, "Login failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private suspend fun onAuthSuccess() {
        val userId = auth.currentUser?.uid ?: return
        dataStore.saveChildId(userId)

        val setupComplete = dataStore.isSetupComplete()

        if (setupComplete) {
            startMonitoringService()
            startActivity(Intent(this@LoginActivity, ChildStatusActivity::class.java))
        } else {
            startActivity(Intent(this@LoginActivity, PairingActivity::class.java))
        }
        finish()
    }

    private fun startMonitoringService() {
        val intent = Intent(this, com.safenest.child.core.services.MainMonitoringService::class.java)
        startForegroundService(intent)
    }

    companion object {
        private const val TAG = "LoginActivity"
    }
}
