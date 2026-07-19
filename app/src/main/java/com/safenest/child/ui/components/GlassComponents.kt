package com.safenest.child.ui.components



import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.composed
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.HazeStyle

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.safenest.child.ui.theme.*

val GlassBackground = Color(0x0A000000)
val GlassBorder = Color(0x1F000000)
val GlassCardShape = RoundedCornerShape(32.dp)

val LocalHazeState = compositionLocalOf<HazeState?> { null }

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassWrapper(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val hazeState = remember { HazeState() }
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass")
    
    val anim1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob1"
    )
    val anim2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob2"
    )
    val anim3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob3"
    )

    val overscrollEffect = androidx.compose.foundation.gestures.ScrollableDefaults.overscrollEffect()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .overscroll(overscrollEffect)
    ) {
        // Group the background elements and apply haze to them
        Box(modifier = Modifier.matchParentSize().haze(hazeState)) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                if (width == 0f || height == 0f) return@Canvas

                // iOS 27 Neon Blob 1: Deep Indigo / Violet
                val x1 = width * (0.2f + 0.6f * anim1)
                val y1 = height * (0.2f + 0.6f * anim2)
                val r1 = width * (0.6f + 0.2f * anim3)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF5E5CE6).copy(alpha = 0.7f),
                        0.5f to Color(0xFF5E5CE6).copy(alpha = 0.3f),
                        1.0f to Color.Transparent,
                        center = Offset(x1, y1),
                        radius = r1
                    ),
                    center = Offset(x1, y1),
                    radius = r1
                )

                // iOS 27 Neon Blob 2: Vibrant Cyan / Mint
                val x2 = width * (0.8f - 0.6f * anim2)
                val y2 = height * (0.3f + 0.5f * anim3)
                val r2 = width * (0.55f + 0.15f * anim1)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF00C7BE).copy(alpha = 0.6f),
                        0.6f to Color(0xFF00C7BE).copy(alpha = 0.2f),
                        1.0f to Color.Transparent,
                        center = Offset(x2, y2),
                        radius = r2
                    ),
                    center = Offset(x2, y2),
                    radius = r2
                )

                // iOS 27 Neon Blob 3: Hot Pink / Magenta
                val x3 = width * (0.5f + 0.4f * Math.sin(anim3.toDouble() * 2 * Math.PI).toFloat())
                val y3 = height * (0.8f - 0.6f * anim1)
                val r3 = width * (0.65f - 0.1f * anim2)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFFF375F).copy(alpha = 0.55f),
                        0.5f to Color(0xFFFF375F).copy(alpha = 0.25f),
                        1.0f to Color.Transparent,
                        center = Offset(x3, y3),
                        radius = r3
                    ),
                    center = Offset(x3, y3),
                    radius = r3
                )
                
                // iOS 27 Neon Blob 4: Bright Orange / Yellow for contrast
                val x4 = width * (0.3f + 0.5f * anim3)
                val y4 = height * (0.6f + 0.3f * anim2)
                val r4 = width * (0.45f + 0.1f * anim1)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFFF9F0A).copy(alpha = 0.45f),
                        0.6f to Color(0xFFFF9F0A).copy(alpha = 0.15f),
                        1.0f to Color.Transparent,
                        center = Offset(x4, y4),
                        radius = r4
                    ),
                    center = Offset(x4, y4),
                    radius = r4
                )

                // Blob 5: Electric Purple
                val x5 = width * (0.7f - 0.4f * anim1)
                val y5 = height * (0.7f + 0.3f * Math.cos(anim2.toDouble() * 2 * Math.PI).toFloat())
                val r5 = width * (0.5f + 0.2f * anim3)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFBF5AF2).copy(alpha = 0.5f),
                        0.6f to Color(0xFFBF5AF2).copy(alpha = 0.2f),
                        1.0f to Color.Transparent,
                        center = Offset(x5, y5),
                        radius = r5
                    ),
                    center = Offset(x5, y5),
                    radius = r5
                )

                // Blob 6: Bright Lime
                val x6 = width * (0.2f + 0.3f * anim2)
                val y6 = height * (0.5f - 0.4f * Math.sin(anim1.toDouble() * Math.PI).toFloat())
                val r6 = width * (0.4f + 0.15f * anim2)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF34C759).copy(alpha = 0.4f),
                        0.6f to Color(0xFF34C759).copy(alpha = 0.15f),
                        1.0f to Color.Transparent,
                        center = Offset(x6, y6),
                        radius = r6
                    ),
                    center = Offset(x6, y6),
                    radius = r6
                )
            }

            // iOS 27 Frosted glass tint/overlay sheet (Darker in dark mode for OLED)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isSystemInDarkTheme()) {
                                listOf(Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.3f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.4f))
                            }
                        )
                    )
            )
        }

        // Foreground content (cards that will blur the background)
        CompositionLocalProvider(
            LocalHazeState provides hazeState,
            androidx.compose.foundation.LocalOverscrollConfiguration provides null
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                content = content
            )
        }
    }
}

@Composable
fun IosLoadingSpinner(
    modifier: Modifier = Modifier,
    color: Color = Primary,
    size: Dp = 24.dp
) {
    val transition = rememberInfiniteTransition(label = "spinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = this.size.minDimension / 2
            val strokeWidth = 2.5f.dp.toPx()
            val lineLength = radius * 0.4f

            for (i in 0 until 8) {
                val angle = i * 45f
                val angleRad = Math.toRadians(angle.toDouble())
                val cos = Math.cos(angleRad).toFloat()
                val sin = Math.sin(angleRad).toFloat()

                val start = Offset(
                    x = center.x + (radius - lineLength) * cos,
                    y = center.y + (radius - lineLength) * sin
                )
                val end = Offset(
                    x = center.x + radius * cos,
                    y = center.y + radius * sin
                )

                // Create rotating trail effect
                val alpha = (1f - (i * 0.1f)).coerceIn(0.15f, 1.0f)

                drawLine(
                    color = color.copy(alpha = alpha),
                    start = start,
                    end = end,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

data class LiquidGlassConfig(
    val cornerRadius: Dp = 28.dp,
    val tint: Color = Color.White,
    val tintOpacity: Float = 0.08f,
    val isInteractive: Boolean = true,
    val glowColor: Color = Color.Transparent,
    val glowRadius: Dp = 0.dp
) {
    companion object {
        val card = LiquidGlassConfig()
        val pill = LiquidGlassConfig(cornerRadius = 999.dp, tintOpacity = 0.10f)
        val navBar = LiquidGlassConfig(
            cornerRadius = 32.dp,
            tintOpacity = 0.04f, // more transparent/liquid
            glowColor = Color(0x66FFFFFF), // glowing borders
            glowRadius = 12.dp
        )
    }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  padding: Dp = 20.dp,
  config: LiquidGlassConfig = LiquidGlassConfig.card,
  customShape: androidx.compose.ui.graphics.Shape? = null,
  customBorder: Brush? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val isDark = androidx.compose.foundation.isSystemInDarkTheme()
  val hazeState = LocalHazeState.current
  
  // Base glass colors
  val baseColors = if (isDark) {
      listOf(Color(0x33FFFFFF), Color(0x11FFFFFF), Color(0x05FFFFFF))
  } else {
      listOf(Color(0xEEFFFFFF), Color(0x88FFFFFF), Color(0x44FFFFFF))
  }
  
  val baseGradient = Brush.linearGradient(
      colors = baseColors,
      start = Offset(0f, 0f),
      end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )

  // Specular stroke
  val specularGradient = customBorder ?: Brush.linearGradient(
      colors = listOf(
          Color.White.copy(alpha = 0.9f),
          Color.White.copy(alpha = 0.35f),
          Color.Transparent,
          Color.Transparent,
          Color.White.copy(alpha = 0.4f)
      ),
      start = Offset(0f, 0f),
      end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
      targetValue = if (isPressed && config.isInteractive && onClick != null) 0.85f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "glass_card_scale"
  )

  val shape = customShape ?: RoundedCornerShape(config.cornerRadius)

  val outerModifier = modifier
      .graphicsLayer { 
          clip = true
          this.shape = shape 
          scaleX = scale
          scaleY = scale
      }
      .let {
          if (onClick != null) {
              it.clickable(
                  interactionSource = interactionSource,
                  indication = null, // Custom scale replaces ripple for a premium feel
                  onClick = onClick
              )
          } else it
      }

  Box(modifier = outerModifier) {
      // Separate blur layer prevents stretch effect from splitting the layer
      if (hazeState != null) {
          Box(
              modifier = Modifier
                  .matchParentSize()
                  .hazeChild(state = hazeState, shape = shape)
          )
      }

      // Tint and border layer
      Box(
          modifier = Modifier
              .matchParentSize()
              .clip(shape)
              .background(baseGradient)
              .background(config.tint.copy(alpha = config.tintOpacity))
              .border(1.dp, specularGradient, shape)
      )

      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(padding),
          content = content
      )
  }
}

@Composable
fun GlassStatCard(
  modifier: Modifier = Modifier,
  icon: ImageVector,
  value: String,
  label: String,
  color: Color,
  onClick: () -> Unit = {}
) {
  GlassCard(
    modifier = modifier,
    onClick = onClick,
    padding = 16.dp
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(
            brush = Brush.linearGradient(
              colors = listOf(color.copy(alpha = 0.4f), color.copy(alpha = 0.1f)),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.6f), Color.Transparent),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = RoundedCornerShape(16.dp)
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          icon,
          contentDescription = null,
          tint = color,
          modifier = Modifier.size(24.dp)
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
fun GlassStatusCard(
  childName: String,
  isOnline: Boolean,
  lastSeen: Long,
  address: String,
  batteryLevel: Int,
  batteryCharging: Boolean,
  networkType: String,
  currentApp: String,
  onTap: () -> Unit = {}
) {
  GlassCard(onClick = onTap, padding = 20.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Online indicator
      Box(
        modifier = Modifier
          .size(12.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(if (isOnline) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          childName,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          if (isOnline) "Online" else "Offline",
          style = MaterialTheme.typography.bodyMedium,
          color = if (isOnline) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      // Battery indicator
      BatteryIndicator(level = batteryLevel, charging = batteryCharging)
    }

    if (address.isNotEmpty()) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        address,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      InfoChip(icon = "📱", text = currentApp.substringAfterLast('.').take(15))
      InfoChip(icon = if (networkType == "wifi") "📶" else "📡", text = networkType.uppercase())
    }
  }
}

@Composable
fun BatteryIndicator(level: Int, charging: Boolean) {
  val color = when {
    level <= 20 -> RedDanger
    level <= 50 -> OrangeWarning
    else -> GreenSuccess
  }
  Row(verticalAlignment = Alignment.CenterVertically) {
    if (charging) {
      Text("⚡", fontSize = 14.sp)
    }
    Text(
      "$level%",
      style = MaterialTheme.typography.labelLarge,
      color = color,
      fontWeight = FontWeight.SemiBold
    )
  }
}

@Composable
fun InfoChip(icon: String, text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .clip(RoundedCornerShape(12.dp))
      .background(GlassBackground)
      .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Text(icon, fontSize = 12.sp)
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun GlassBottomNavItem(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  badge: Int = 0,
  onClick: () -> Unit
) {
  val contentColor = if (selected) BluePrimary else Color.Black.copy(alpha = 0.8f)

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
      targetValue = if (isPressed) 0.85f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessLow),
      label = "nav_item_scale"
  )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .graphicsLayer {
          scaleX = scale
          scaleY = scale
      }
      .clip(RoundedCornerShape(16.dp))
      .background(
        brush = if (selected) {
          Brush.linearGradient(
            colors = listOf(BluePrimary.copy(alpha = 0.3f), BluePrimary.copy(alpha = 0.05f)),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
          )
        } else {
          Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
        }
      )
      .then(
        if (selected) {
          Modifier.border(
            width = 1.dp,
            brush = Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.5f), Color.Transparent),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = RoundedCornerShape(16.dp)
          )
        } else Modifier
      )
      .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick
      )
      .padding(horizontal = 6.dp, vertical = 4.dp)
  ) {
    Box {
      Icon(
        icon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(18.dp)
      )
      if (badge > 0) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 4.dp, y = (-4).dp)
            .size(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(RedDanger),
          contentAlignment = Alignment.Center
        ) {
          Text(
            if (badge > 9) "9+" else "$badge",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontSize = 7.sp
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      label,
      style = MaterialTheme.typography.labelSmall,
      fontSize = 10.sp,
      color = contentColor,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
    )
  }
}

@Composable
fun GlassCommandCard(
  icon: ImageVector,
  title: String,
  description: String,
  modifier: Modifier = Modifier,
  color: Color = BluePrimary,
  isLoading: Boolean = false,
  onClick: () -> Unit
) {
  GlassCard(
    modifier = modifier,
    onClick = if (!isLoading) onClick else null,
    padding = 16.dp
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(
            brush = Brush.linearGradient(
              colors = listOf(color.copy(alpha = 0.4f), color.copy(alpha = 0.1f)),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.6f), Color.Transparent),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = RoundedCornerShape(20.dp)
          ),
        contentAlignment = Alignment.Center
      ) {
        if (isLoading) {
          IosLoadingSpinner(
            modifier = Modifier.size(24.dp),
            color = color
          )
        } else {
          Icon(
            icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(28.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2
      )
    }
  }
}

@Composable
fun GlassAlertCard(
  severity: String,
  title: String,
  description: String,
  timestamp: String,
  sourceApp: String = "",
  onClick: () -> Unit = {}
) {
  val borderColor = when (severity) {
    "critical" -> RedDanger
    "warning" -> OrangeWarning
    else -> BluePrimary
  }

  GlassCard(
    onClick = onClick,
    padding = 16.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(RoundedCornerShape(5.dp))
          .background(borderColor)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          if (sourceApp.isNotEmpty()) {
            Text(
              sourceApp,
              style = MaterialTheme.typography.labelSmall,
              color = TealInfo
            )
          }
          Text(
            timestamp,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
fun GlassLogEntry(
  category: String,
  title: String,
  description: String,
  severity: String,
  timestamp: String,
  sourceApp: String = "",
  onClick: () -> Unit = {}
) {
  val categoryColor = when (category) {
    "location" -> GreenSuccess
    "messages" -> BluePrimary
    "calls" -> IndigoAnalytics
    "apps" -> PurpleAI
    "web" -> TealInfo
    "device" -> OrangeWarning
    "alerts" -> RedDanger
    "sos" -> RedDanger
    else -> MaterialTheme.colorScheme.onSurfaceVariant
  }

  val categoryIcon = when (category) {
    "location" -> "📍"
    "messages" -> "💬"
    "calls" -> "📞"
    "apps" -> "📱"
    "web" -> "🌐"
    "device" -> "⚙️"
    "alerts" -> "🔔"
    "sos" -> "🚨"
    else -> "📋"
  }

  GlassCard(
    onClick = onClick,
    padding = 14.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            brush = Brush.linearGradient(
              colors = listOf(categoryColor.copy(alpha = 0.4f), categoryColor.copy(alpha = 0.1f)),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.6f), Color.Transparent),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = RoundedCornerShape(12.dp)
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(categoryIcon, fontSize = 18.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          if (severity == "critical" || severity == "warning") {
            Box(
              modifier = Modifier
                .padding(start = 8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                  if (severity == "critical") RedDanger.copy(alpha = 0.15f)
                  else OrangeWarning.copy(alpha = 0.15f)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                severity.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (severity == "critical") RedDanger else OrangeWarning,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          if (sourceApp.isNotEmpty()) {
            Text(
              sourceApp,
              style = MaterialTheme.typography.labelSmall,
              color = categoryColor.copy(alpha = 0.7f)
            )
          }
          Text(
            timestamp,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
          )
        }
      }
    }
  }
}

