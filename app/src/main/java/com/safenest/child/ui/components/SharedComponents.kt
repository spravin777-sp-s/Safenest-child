package com.safenest.child.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.child.presentation.models.TimelineItem
import com.safenest.child.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LoadingSkeleton() {
  Box(
    modifier = Modifier.fillMaxSize().background(Background),
    contentAlignment = Alignment.Center
  ) {
    IosLoadingSpinner(color = Primary)
  }
}

@Composable
fun ErrorRetry(message: String, onRetry: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxSize().background(Background).padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Text(message, color = DangerRed)
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = onRetry) { Text("Retry") }
  }
}

@Composable
fun TimelineItemCard(item: TimelineItem) {
  val format = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

  val icon = when (item.type) {
    "app" -> "📱"
    "location" -> "📍"
    "message" -> "💬"
    "call" -> "📞"
    "web" -> "🌐"
    "alert" -> "🔔"
    else -> "📋"
  }

  val color = when (item.type) {
    "app" -> PurpleAI
    "location" -> SuccessGreen
    "message" -> Primary
    "call" -> AccentBlue
    "web" -> AccentTeal
    "alert" -> WarningAmber
    else -> TextSecondary
  }

  GlassCard(
    padding = 14.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Text(icon, fontSize = 18.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          item.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = TextPrimary
        )
        Text(
          item.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary
        )
      }
      Text(
        format.format(Date(item.timestamp)),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.outline
      )
    }
  }
}

@Composable
fun ConfirmDialog(
  title: String,
  message: String,
  confirmText: String,
  confirmColor: Color = Primary,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, color = TextPrimary) },
    text = { Text(message, color = TextSecondary) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = confirmColor)
      ) {
        Text(confirmText)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    }
  )
}

@Composable
fun AlertInputDialog(
  value: String,
  onValueChange: (String) -> Unit,
  onSend: () -> Unit,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Send Alert to Child") },
    text = {
      OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Message") },
        modifier = Modifier.fillMaxWidth()
      )
    },
    confirmButton = {
      Button(
        onClick = onSend,
        enabled = value.isNotBlank()
      ) {
        Text("Send")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    }
  )
}

@Composable
fun AnimateFadeInUp(
  index: Int,
  content: @Composable () -> Unit
) {
  val alpha = remember { Animatable(0f) }
  val translateY = remember { Animatable(35f) }

  LaunchedEffect(Unit) {
    delay((index * 50L).coerceAtMost(300L)) // 50ms stagger step, capped at 300ms delay max
    launch {
      alpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
      )
    }
    launch {
      translateY.animateTo(
        targetValue = 0f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioLowBouncy,
          stiffness = Spring.StiffnessLow
        )
      )
    }
  }

  Box(
    modifier = Modifier
      .graphicsLayer {
        this.alpha = alpha.value
        this.translationY = translateY.value
      }
  ) {
    content()
  }
}
