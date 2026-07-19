package com.safenest.child.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SafeNestShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Named radius constants for direct use
val RadiusSmall = 8.dp
val RadiusMedium = 16.dp
val RadiusLarge = 24.dp
val RadiusPill = 100.dp