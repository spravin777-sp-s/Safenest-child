package com.safenest.child.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.child.ui.theme.AccentBlue
import com.safenest.child.ui.theme.DangerRed
import com.safenest.child.ui.theme.PrimaryContainer
import com.safenest.child.ui.theme.SuccessGreen
import com.safenest.child.ui.theme.Surface2
import com.safenest.child.ui.theme.TextPrimary
import com.safenest.child.ui.theme.TextSecondary
import com.safenest.child.ui.theme.WarningAmber

sealed class CommandState {
    data object Idle : CommandState()
    data class Sending(val commandName: String = "command") : CommandState()
    data class Waiting(val commandName: String = "command") : CommandState()
    data class Done(val message: String = "Command executed successfully") : CommandState()
    data class Failed(val error: String = "Command failed") : CommandState()
}

@Composable
fun CommandStatusBanner(
    state: CommandState,
    mediaUrl: String? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVisible = state !is CommandState.Idle

    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val backgroundColor: androidx.compose.ui.graphics.Color
        val icon: ImageVector?
        val statusText: String
        val statusColor: androidx.compose.ui.graphics.Color
        val showProgress: Boolean

        when (state) {
            is CommandState.Idle -> {
                backgroundColor = Surface2
                icon = null
                statusText = ""
                statusColor = TextSecondary
                showProgress = false
            }
            is CommandState.Sending -> {
                backgroundColor = AccentBlue.copy(alpha = 0.12f)
                icon = Icons.Filled.Send
                statusText = "Sending ${state.commandName}…"
                statusColor = AccentBlue
                showProgress = true
            }
            is CommandState.Waiting -> {
                backgroundColor = WarningAmber.copy(alpha = 0.12f)
                icon = Icons.Filled.HourglassEmpty
                statusText = "Waiting for ${state.commandName} response…"
                statusColor = WarningAmber
                showProgress = true
            }
            is CommandState.Done -> {
                backgroundColor = SuccessGreen.copy(alpha = 0.12f)
                icon = Icons.Filled.CheckCircle
                statusText = state.message
                statusColor = SuccessGreen
                showProgress = false
            }
            is CommandState.Failed -> {
                backgroundColor = DangerRed.copy(alpha = 0.12f)
                icon = Icons.Filled.Error
                statusText = state.error
                statusColor = DangerRed
                showProgress = false
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(backgroundColor)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (showProgress) {
                    IosLoadingSpinner(
                        modifier = Modifier.size(18.dp),
                        color = statusColor
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusText,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (mediaUrl != null && state is CommandState.Done) {
                        Text(
                            text = "Media available",
                            color = AccentBlue,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clickable { /* handled externally */ }
                        )
                    }
                }
            }

            if (state is CommandState.Done || state is CommandState.Failed) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
