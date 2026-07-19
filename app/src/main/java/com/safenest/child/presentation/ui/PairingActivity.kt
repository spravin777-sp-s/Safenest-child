package com.safenest.child.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.pairing.PairingManager
import com.safenest.child.ui.components.GlassCommandCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.BluePrimary
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PairingActivity : ComponentActivity() {

    @Inject
    lateinit var pairingManager: PairingManager

    @Inject
    lateinit var dataStore: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    PairingScreen()
                }
            }
        }
    }

    @Composable
    private fun PairingScreen() {
        var pairingCode by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Link to Parent",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter the 8-digit pairing code from the Parent app.",
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryText.copy(alpha = 0.8f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            OutlinedTextField(
                value = pairingCode,
                onValueChange = { if (it.length <= 8) pairingCode = it },
                label = { Text("Pairing Code") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = PrimaryText.copy(alpha = 0.5f),
                    focusedLabelColor = BluePrimary,
                    unfocusedLabelColor = PrimaryText.copy(alpha = 0.5f),
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText
                )
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = BluePrimary)
            } else {
                GlassCommandCard(
                    icon = Icons.Default.Lock,
                    title = "Pair Device",
                    description = "Securely link with parent",
                    color = BluePrimary,
                    onClick = {
                        if (pairingCode.length != 8) {
                            errorMessage = "Enter the 8-digit code from parent app"
                        } else {
                            pairWithCode(pairingCode) { loading -> isLoading = loading }
                            errorMessage = null
                        }
                    }
                )
            }
        }
    }

    private fun pairWithCode(code: String, setLoading: (Boolean) -> Unit) {
        setLoading(true)

        lifecycleScope.launch {
            try {
                val result = pairingManager.pairDevice(code, "Child")
                result.fold(
                    onSuccess = { pairResult ->
                        dataStore.saveChildId(pairResult.childId)
                        dataStore.saveParentId(pairResult.parentId)
                        dataStore.setSetupComplete(false)

                        startActivity(
                            Intent(this@PairingActivity, ConsentActivity::class.java)
                        )
                        finish()
                    },
                    onFailure = { e ->
                        Toast.makeText(this@PairingActivity, e.message ?: "Pairing failed", Toast.LENGTH_LONG).show()
                        setLoading(false)
                    }
                )
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                Toast.makeText(this@PairingActivity, "Pairing failed: ${e.message}", Toast.LENGTH_LONG).show()
                setLoading(false)
            }
        }
    }
}
