package com.safenest.child.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FieldValue
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.firebase.FirebaseManager
import com.safenest.child.constants.FirebaseConstants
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
class ConsentActivity : ComponentActivity() {

    @Inject
    lateinit var firebase: FirebaseManager

    @Inject
    lateinit var dataStore: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    ConsentScreen()
                }
            }
        }
    }

    @Composable
    private fun ConsentScreen() {
        var isUnderstood by remember { mutableStateOf(false) }
        var isLoading by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "SafeNest helps your parents keep you safe online and in the real world. To do this, SafeNest needs some permissions on your device.",
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryText.copy(alpha = 0.8f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = isUnderstood,
                    onCheckedChange = { isUnderstood = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = BluePrimary,
                        uncheckedColor = PrimaryText.copy(alpha = 0.5f),
                        checkmarkColor = PrimaryText
                    )
                )
                Text(
                    text = "I understand and agree",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryText
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = BluePrimary)
            } else {
                GlassCommandCard(
                    icon = Icons.Default.Check,
                    title = "Continue",
                    description = "Proceed to setup permissions",
                    color = if (isUnderstood) BluePrimary else PrimaryText.copy(alpha = 0.3f),
                    onClick = {
                        if (isUnderstood) {
                            recordConsentAndContinue { loading -> isLoading = loading }
                        }
                    }
                )
            }
        }
    }

    private fun recordConsentAndContinue(setLoading: (Boolean) -> Unit) {
        setLoading(true)

        lifecycleScope.launch {
            try {
                val childId = dataStore.getChildIdSync() ?: throw Exception("Child ID not found")

                firebase.firestore.collection(FirebaseConstants.Collections.CHILDREN).document(childId)
                    .update(
                        mapOf(
                            "consentGiven" to true,
                            "consentTimestamp" to FieldValue.serverTimestamp()
                        )
                    ).await()

                firebase.realtimeDb.getReference(FirebaseConstants.RealtimeDb.STATUS).child(childId)
                    .updateChildren(
                        mapOf(
                            FirebaseConstants.RealtimeDb.StatusFields.ONLINE to true,
                            FirebaseConstants.RealtimeDb.StatusFields.LAST_SEEN to System.currentTimeMillis()
                        )
                    ).await()

                dataStore.setConsentGiven(true)

                startActivity(Intent(this@ConsentActivity, PermissionsWizardActivity::class.java))
                finish()

            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                Toast.makeText(this@ConsentActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                setLoading(false)
            }
        }
    }
}
