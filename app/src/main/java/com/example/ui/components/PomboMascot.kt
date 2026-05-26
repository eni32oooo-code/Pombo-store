package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PomboMascot(
    message: String,
    modifier: Modifier = Modifier,
    speechBubbleColor: Color = MaterialTheme.colorScheme.primaryContainer,
    textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    var cooState by remember { mutableStateOf(false) }
    
    // Tap to flap wings / bounce animation
    val bounceFactor by animateFloatAsState(
        targetValue = if (cooState) -15f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow),
        finishedListener = { cooState = false }
    )

    val eyeScale by animateFloatAsState(
        targetValue = if (cooState) 0.1f else 1f,
        animationSpec = tween(durationMillis = 150)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { cooState = true }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pixel or detailed vector Pigeon character
        Box(
            modifier = Modifier
                .size(75.dp)
                .offset(y = bounceFactor.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Body: Blue-Gray oval representing a beautiful pigeon
                drawOval(
                    color = Color(0xFF90A4AE),
                    topLeft = Offset(w * 0.15f, h * 0.35f),
                    size = Size(w * 0.65f, h * 0.55f)
                )

                // Neck Ring: Iridescent green/purple collar (classic pigeon look!)
                drawOval(
                    color = Color(0xFF26A69A), // Teal/green
                    topLeft = Offset(w * 0.28f, h * 0.28f),
                    size = Size(w * 0.44f, h * 0.14f)
                )

                // Head: Round blue-gray
                drawOval(
                    color = Color(0xFF78909c),
                    topLeft = Offset(w * 0.3f, h * 0.1f),
                    size = Size(w * 0.4f, h * 0.35f)
                )

                // Eyes: Large, safety-inspecting orange/white eyes
                drawCircle(
                    color = Color(0xFFFF9800), // Safety Orange iris
                    radius = w * 0.08f,
                    center = Offset(w * 0.42f, h * 0.22f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.05f,
                    center = Offset(w * 0.42f, h * 0.22f)
                )
                // Pupil
                drawCircle(
                    color = Color.Black,
                    radius = w * 0.03f * eyeScale,
                    center = Offset(w * 0.44f, h * 0.22f)
                )

                // Beak: Yellow triangle
                val beakPath = Path().apply {
                    moveTo(w * 0.38f, h * 0.28f)
                    lineTo(w * 0.22f, h * 0.32f)
                    lineTo(w * 0.38f, h * 0.36f)
                    close()
                }
                drawPath(beakPath, color = Color(0xFFFFEB3B))

                // Wing: Soft darker slate on side
                drawOval(
                    color = Color(0xFF546E7A),
                    topLeft = Offset(w * 0.25f, h * 0.48f),
                    size = Size(w * 0.35f, h * 0.28f)
                )

                // Feet: Two little pink bird feet
                drawRect(
                    color = Color(0xFFE91E63),
                    topLeft = Offset(w * 0.38f, h * 0.88f),
                    size = Size(w * 0.04f, h * 0.08f)
                )
                drawRect(
                    color = Color(0xFFE91E63),
                    topLeft = Offset(w * 0.54f, h * 0.88f),
                    size = Size(w * 0.04f, h * 0.08f)
                )
            }
        }

        // Animated bubble dialog box wrapping the safe cooing message
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(speechBubbleColor)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Pombo Seguro \uD83D\uDC23",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (speechBubbleColor == MaterialTheme.colorScheme.primaryContainer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = message,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = textColor,
                    lineHeight = 17.sp
                )
            }
        }
    }
}
