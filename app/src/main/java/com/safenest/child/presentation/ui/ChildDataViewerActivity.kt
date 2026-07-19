package com.safenest.child.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.ui.components.GlassCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.BluePrimary
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import com.safenest.child.ui.theme.SecondaryText
import com.safenest.child.ui.theme.SuccessGreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ChildDataViewerActivity : ComponentActivity() {

    @Inject lateinit var dataStore: DataStoreManager
    @Inject lateinit var db: SafeNestDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val childPin = dataStore.getChildPinSync()

        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    var isAuthenticated by remember { mutableStateOf(childPin == null) }
                    var pinInput by remember { mutableStateOf("") }
                    var showPinError by remember { mutableStateOf(false) }

                    if (!isAuthenticated) {
                        PinEntryScreen(
                            pinInput = pinInput,
                            onPinChange = { pinInput = it },
                            onSubmit = {
                                if (pinInput == childPin) {
                                    isAuthenticated = true
                                } else {
                                    showPinError = true
                                    pinInput = ""
                                }
                            },
                            showError = showPinError
                        )
                    } else {
                        DataViewerScreen(db = db)
                    }
                }
            }
        }
    }
}

@Composable
fun PinEntryScreen(
    pinInput: String,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    showError: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = BluePrimary
        )
        Spacer(Modifier.height(24.dp))
        Text("Enter PIN to view data", style = MaterialTheme.typography.titleLarge, color = PrimaryText)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = pinInput,
            onValueChange = onPinChange,
            label = { Text("PIN") },
            modifier = Modifier.fillMaxWidth(),
            isError = showError,
            supportingText = if (showError) {{ Text("Incorrect PIN") }} else null,
            singleLine = true
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Unlock")
        }
    }
}

@Composable
fun DataViewerScreen(db: SafeNestDatabase) {
    var selectedCategory by remember { mutableStateOf("messages") }

    val categories = listOf(
        Triple("messages", "Messages", Icons.Default.Email),
        Triple("calls", "Calls", Icons.Default.Call),
        Triple("sessions", "App Usage", Icons.Default.DateRange),
        Triple("locations", "Locations", Icons.Default.LocationOn),
        Triple("webHistory", "Web History", Icons.Default.Star)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "My Data",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryText,
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, label, icon) ->
                GlassCard(
                    onClick = { selectedCategory = key },
                    padding = 12.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null, tint = BluePrimary)
                        Spacer(Modifier.width(12.dp))
                        Text(label, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                    }
                }
            }
        }
    }
}
