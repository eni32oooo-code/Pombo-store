package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.ui.viewmodel.StoreViewModel

@Composable
fun ArcadeScreenContainer(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212)) // Retro arcade dark atmosphere
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Arcade Header banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "Arcade Mode",
                        tint = Color(0xFF00E676)
                    )
                    Column {
                        Text(
                            text = getArcadeTitle(viewModel.activeArcadeGame),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Sandbox de Execução Seguro",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    }
                }

                // Close Arcade
                IconButton(
                    onClick = { viewModel.quitArcade() },
                    modifier = Modifier
                        .testTag("arcade_close_btn")
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Sair do Jogo",
                        tint = Color.White
                    )
                }
            }

            // Direct rendering of matching game
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (viewModel.activeArcadeGame) {
                    "ROBLOX" -> RobloxObbyGame(viewModel)
                    "MINECRAFT" -> MinecraftCraftGame(viewModel)
                    "ANGRYBIRDS2" -> AngryBirdsGame(viewModel)
                    "SUBWAYSURFERS" -> SubwaySurfersGame(viewModel)
                    else -> {
                        Text("Carregando Sandbox...", color = Color.White)
                    }
                }
            }
        }
    }
}

fun getArcadeTitle(game: String): String {
    return when (game) {
        "ROBLOX" -> "Pombo-Obby: Corrida Bloquete"
        "MINECRAFT" -> "Craft-Pix: Planejador 8-bit"
        "ANGRYBIRDS2" -> "Angry Pigeon: Estilingue Rústico"
        "SUBWAYSURFERS" -> "Pombo Runner: Metrô do Milho"
        else -> "Arcade Seguro Pombo"
    }
}

// ==========================================
// GAME 1: ROBLOX OBBY RUNNER
// ==========================================
@Composable
fun RobloxObbyGame(viewModel: StoreViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Game Board Screen Frame
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, Color(0xFFE53935), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        viewModel.jumpRobloxObby()
                    })
                },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263238))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background stars/clouds simulation in drawBehind
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw ceiling and floor safely
                    drawRect(color = Color(0xFF37474F), topLeft = Offset(0f, 0f), size = Size(w, 14f))
                    drawRect(color = Color(0xFF37474F), topLeft = Offset(0f, h - 14f), size = Size(w, 14f))

                    // Convert viewmodel coordinates (virtual 320 x 300) to actual canvas size in pixels
                    val scaleX = w / 320f
                    val scaleY = h / 300f

                    // Draw Pigeon player
                    val py = viewModel.obbyPigeonY * scaleY
                    val px = 50f * scaleX
                    val radius = 14f * scaleX

                    // Pigeon Body
                    drawCircle(color = Color(0xFF90A4AE), radius = radius, center = Offset(px, py))
                    // Beak
                    val beakPath = Path().apply {
                        moveTo(px - radius * 0.4f, py + radius * 0.2f)
                        lineTo(px - radius * 1.3f, py)
                        lineTo(px - radius * 0.4f, py - radius * 0.4f)
                        close()
                    }
                    drawPath(beakPath, color = Color(0xFFFFEB3B))
                    // Yellow Eye
                    drawCircle(color = Color(0xFFFF9800), radius = radius * 0.3f, center = Offset(px - radius * 0.2f, py - radius * 0.3f))
                    drawCircle(color = Color.Black, radius = radius * 0.12f, center = Offset(px - radius * 0.2f, py - radius * 0.3f))

                    // Draw obstacles
                    for (block in viewModel.obbyObstacles.values) {
                        val bx = block.x * scaleX
                        val bWidth = block.width * scaleX
                        val bGapY = block.gapY * scaleY
                        val bGapSize = block.gapSize * scaleY

                        // Top pillar
                        drawRect(
                            color = Color(0xFFE53935),
                            topLeft = Offset(bx, 14f),
                            size = Size(bWidth, bGapY - 14f)
                        )
                        // Bottom pillar
                        drawRect(
                            color = Color(0xFFE53935),
                            topLeft = Offset(bx, bGapY + bGapSize),
                            size = Size(bWidth, h - 14f - (bGapY + bGapSize))
                        )
                    }
                }

                // SCORE OVERLAY
                Text(
                    text = "SCORE: ${viewModel.obbyScore}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp)
                )

                // GAME OVER STATE INTERACTIVE
                if (viewModel.obbyGameState == "GAMEOVER") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.75f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("GAME OVER", color = Color(0xFFE53935), fontWeight = FontWeight.Black, fontSize = 28.sp)
                            Text("Seu Score: ${viewModel.obbyScore} pts", color = Color.White, fontSize = 16.sp)
                            Button(
                                onClick = { viewModel.jumpRobloxObby() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Retry")
                                    Text("Refazer Percurso", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // WIN STATE
                if (viewModel.obbyGameState == "WIN") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Winner", tint = Color(0xFFFFB300), modifier = Modifier.size(56.dp))
                            Text("PÉ DESCALÇO COMPLETO!", color = Color(0xFF4CAF50), fontWeight = FontWeight.Black, fontSize = 24.sp)
                            Text("Você passou a barreira dos 150m!", color = Color.White, fontSize = 14.sp)
                            Button(
                                onClick = { viewModel.initRobloxObby() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                            ) {
                                Text("Jogar Novamente", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // READY STATE INTRO
                if (viewModel.obbyGameState == "READY") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "[ Toque para Saltar e Desviar! ]",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Tap controller button for high accessibility
        Button(
            onClick = { viewModel.jumpRobloxObby() },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("jump_roblox_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Pular")
                Text("SALTAR POMBOLINHO", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// ==========================================
// GAME 2: MINECRAFT VOXEL PIXEL ART CANVAS
// ==========================================
@Composable
fun MinecraftCraftGame(viewModel: StoreViewModel) {
    val colors = listOf(
        Color(0xFF37474F) to "Apagador",
        Color(0xFF8D6E63) to "Terra",
        Color(0xFF757575) to "Pedra",
        Color(0xFF4CAF50) to "Grama",
        Color(0xFF90A4AE) to "Pombo",
        Color(0xFFFFEE58) to "Ouro",
        Color(0xFFEF5350) to "Lava",
        Color(0xFF7E57C2) to "Portal"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Grid view
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, Color(0xFF4CAF50), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272C))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .aspectRatio(1.0f)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { offset ->
                                val cellSizeX = size.width / 10f
                                val cellSizeY = size.height / 10f
                                val gridX = (offset.x / cellSizeX).toInt().coerceIn(0, 9)
                                val gridY = (offset.y / cellSizeY).toInt().coerceIn(0, 9)
                                viewModel.setVoxelCell(gridX, gridY)
                            })
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val cellSizeX = w / 10f
                    val cellSizeY = h / 10f

                    // Draw grid blocks
                    for (x in 0 until 10) {
                        for (y in 0 until 10) {
                            val colorIdx = viewModel.voxelPaintGrid["$x,$y"] ?: 0
                            val rectColor = if (colorIdx == 0) Color.Transparent else colors[colorIdx].first

                            // Draw filled block
                            drawRect(
                                color = rectColor,
                                topLeft = Offset(x * cellSizeX + 1.5f, y * cellSizeY + 1.5f),
                                size = Size(cellSizeX - 3f, cellSizeY - 3f)
                            )

                            // Outline border
                            drawRect(
                                color = Color.White.copy(alpha = 0.08f),
                                topLeft = Offset(x * cellSizeX, y * cellSizeY),
                                size = Size(cellSizeX, cellSizeY),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f)
                            )
                        }
                    }
                }
            }
        }

        // Color selector palettes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bloco Ativo:", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(colors[viewModel.activeVoxelColorIndex].second, color = colors[viewModel.activeVoxelColorIndex].first, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            TextButton(
                onClick = { viewModel.clearMinecraftGrid() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Limpar", modifier = Modifier.size(14.dp))
                    Text("Zerar Grid", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Color grids choices
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            colors.forEachIndexed { idx, pair ->
                IconButton(
                    onClick = { viewModel.activeVoxelColorIndex = idx },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = if (viewModel.activeVoxelColorIndex == idx) 2.dp else 0.dp,
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .background(pair.first)
                        .testTag("color_btn_$idx")
                ) {
                    if (idx == 0) {
                        Icon(Icons.Default.DoNotDisturb, contentDescription = "Apagar", tint = Color.Red, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// GAME 3: ANGRY BIRDS SLINGSHOT SHOOTER
// ==========================================
@Composable
fun AngryBirdsGame(viewModel: StoreViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Slingshot physics canvas board frame
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { },
                        onDragEnd = {
                            viewModel.launchAngryBird()
                        },
                        onDragCancel = {
                            viewModel.launchAngryBird()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            // Pass dragging offsets
                            val relativeX = change.position.x - (size.width / 320f * viewModel.angrySlingOriginX)
                            val relativeY = change.position.y - (size.height / 280f * viewModel.angrySlingOriginY)
                            // Scale down to virtual sizes
                            val scaledX = relativeX / (size.width / 320f)
                            val scaledY = relativeY / (size.height / 280f)
                            viewModel.dragAngryBird(scaledX, scaledY)
                        }
                    )
                },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF3E2723)) // Earth brown background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val scaleX = w / 320f
                    val scaleY = h / 280f

                    // Draw grass ground representing physical safety
                    drawRect(color = Color(0xFF4CAF50), topLeft = Offset(0f, 260f * scaleY), size = Size(w, h - 260f * scaleY))

                    // Draw Slingshot base structure (Y-shaped stick)
                    val sx = viewModel.angrySlingOriginX * scaleX
                    val sy = viewModel.angrySlingOriginY * scaleY
                    drawRect(
                        color = Color(0xFF8D6E63),
                        topLeft = Offset(sx - 3.dp.toPx(), sy),
                        size = Size(6.dp.toPx(), 50.dp.toPx())
                    )
                    // Rubber bands
                    if (viewModel.angryBirdState == "DRAGGING") {
                        val bx = viewModel.angryBirdX * scaleX
                        val by = viewModel.angryBirdY * scaleY
                        drawLine(color = Color.Black, start = Offset(sx - 10f, sy - 8f), end = Offset(bx, by), strokeWidth = 3f)
                        drawLine(color = Color.Black, start = Offset(sx + 10f, sy - 8f), end = Offset(bx, by), strokeWidth = 3f)
                    }

                    // Draw Target Green Pig (Porquinho)
                    if (!viewModel.angryPigIsHit) {
                        val tx = viewModel.angryTargetPigX * scaleX
                        val ty = viewModel.angryTargetPigY * scaleY
                        val tr = viewModel.angryTargetPigRadius * scaleX

                        // Pig body
                        drawCircle(color = Color(0xFF4CAF50), radius = tr, center = Offset(tx, ty))
                        // Pig snout (focinha)
                        drawCircle(color = Color(0xFF81C784), radius = tr * 0.4f, center = Offset(tx - tr * 0.1f, ty + tr * 0.1f))
                        drawCircle(color = Color.Black, radius = 2f, center = Offset(tx - tr * 0.18f, ty + tr * 0.1f))
                        drawCircle(color = Color.Black, radius = 2f, center = Offset(tx - tr * 0.02f, ty + tr * 0.1f))
                        // Eyes
                        drawCircle(color = Color.White, radius = tr * 0.22f, center = Offset(tx - tr * 0.35f, ty - tr * 0.3f))
                        drawCircle(color = Color.White, radius = tr * 0.22f, center = Offset(tx + tr * 0.2f, ty - tr * 0.3f))
                        drawCircle(color = Color.Black, radius = tr * 0.08f, center = Offset(tx - tr * 0.35f, ty - tr * 0.3f))
                        drawCircle(color = Color.Black, radius = tr * 0.08f, center = Offset(tx + tr * 0.2f, ty - tr * 0.3f))
                    } else {
                        // Smoke animation coordinates which dissipates
                        val tx = viewModel.angryTargetPigX * scaleX
                        val ty = viewModel.angryTargetPigY * scaleY
                        drawCircle(color = Color.White.copy(alpha = 0.6f), radius = 35f, center = Offset(tx, ty))
                        drawCircle(color = Color.White.copy(alpha = 0.4f), radius = 22f, center = Offset(tx + 12f, ty - 8f))
                    }

                    // Draw Launching Bird (Pombinho estilingue!)
                    val bx = viewModel.angryBirdX * scaleX
                    val by = viewModel.angryBirdY * scaleY
                    val br = 12f * scaleX

                    drawCircle(color = Color(0xFF90A4AE), radius = br, center = Offset(bx, by))
                    drawCircle(color = Color(0xFFFF9800), radius = br * 0.3f, center = Offset(bx + br * 0.35f, by - br * 0.3f)) // Orange pupil
                    drawCircle(color = Color.Black, radius = 2f, center = Offset(bx + br * 0.4f, by - br * 0.3f))
                    // Beak
                    val beakPath = Path().apply {
                        moveTo(bx + br * 0.5f, by)
                        lineTo(bx + br * 1.3f, by + br * 0.1f)
                        lineTo(bx + br * 0.5f, by + br * 0.4f)
                        close()
                    }
                    drawPath(beakPath, color = Color(0xFFFFEB3B))
                }

                // SCORE OVERLAY
                Text(
                    text = "ACERTOS: ${viewModel.angryScore}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp)
                )

                if (viewModel.angryBirdState == "DRAGGING") {
                    Text(
                        text = "SOLTE PARA ARREMESSAR",
                        color = Color(0xFFFFB300),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 20.dp)
                    )
                } else if (viewModel.angryBirdState == "READY") {
                    Text(
                        text = "Arraste o Pombo para trás no estilingue!",
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 20.dp)
                    )
                }
            }
        }

        // Direct reset controls
        Button(
            onClick = { viewModel.initAngryBirds() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("angry_reset_btn")
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Zerar")
                Text("REINICIAR ALVOS", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// GAME 4: SUBWAY SURFERS MULTI LANE RUNNER
// ==========================================
@Composable
fun SubwaySurfersGame(viewModel: StoreViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Rail Runner frame
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, Color(0xFF26C6DA), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263238))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val scaleX = w / 320f
                    val scaleY = h / 310f

                    // Draw 3 train tracks (lines dividing coordinates)
                    val lane0CenterX = 53.33f * scaleX
                    val lane1CenterX = 160f * scaleX
                    val lane2CenterX = 266.66f * scaleX

                    // Rails vertical lines dark grey
                    drawLine(color = Color(0xFF37474F), start = Offset(106.66f * scaleX, 0f), end = Offset(106.66f * scaleX, h), strokeWidth = 4f)
                    drawLine(color = Color(0xFF37474F), start = Offset(213.33f * scaleX, 0f), end = Offset(213.33f * scaleX, h), strokeWidth = 4f)

                    // Draw active lane indicator under player feet
                    val activeCenterX = when (viewModel.runnerPigeonLane) {
                        0 -> lane0CenterX
                        2 -> lane2CenterX
                        else -> lane1CenterX
                    }
                    drawOval(
                        color = Color(0xFF00E676).copy(alpha = 0.25f),
                        topLeft = Offset(activeCenterX - 24f * scaleX, 255f * scaleY),
                        size = Size(48f * scaleX, 12f * scaleY)
                    )

                    // Draw Coin items (Yellow corn)
                    for (coin in viewModel.runnerMoedas.values) {
                        val cx = when (coin.lane) {
                            0 -> lane0CenterX
                            2 -> lane2CenterX
                            else -> lane1CenterX
                        }
                        val cy = coin.y * scaleY
                        // Draw shiny yellow kernel
                        drawCircle(color = Color(0xFFFFEB3B), radius = 10f * scaleX, center = Offset(cx, cy))
                        drawCircle(color = Color(0xFFFFB300), radius = 6f * scaleX, center = Offset(cx, cy))
                    }

                    // Draw Obstacles (Red block signs)
                    for (obs in viewModel.runnerObstacles.values) {
                        val ox = when (obs.lane) {
                            0 -> lane0CenterX
                            2 -> lane2CenterX
                            else -> lane1CenterX
                        }
                        val oy = obs.y * scaleY
                        val sizeW = 28f * scaleX
                        val sizeH = 18f * scaleY

                        // Draw barricade barrier
                        drawRect(
                            color = Color(0xFFEF5350),
                            topLeft = Offset(ox - sizeW / 2, oy - sizeH / 2),
                            size = Size(sizeW, sizeH)
                        )
                        // Safety yellow stripes on barricade
                        drawLine(
                            color = Color(0xFFFFEB3B),
                            start = Offset(ox - sizeW / 2, oy - sizeH / 2),
                            end = Offset(ox + sizeW / 2, oy + sizeH / 2),
                            strokeWidth = 3f
                        )
                    }

                    // Draw Player Pigeon (located around Y = 240)
                    val px = activeCenterX
                    val py = 245f * scaleY
                    val pr = 14f * scaleX

                    // Pigeon body details
                    drawCircle(color = Color(0xFF90A4AE), radius = pr, center = Offset(px, py))
                    // Orange pupil looking down
                    drawCircle(color = Color(0xFFFF9800), radius = pr * 0.3f, center = Offset(px, py - pr * 0.3f))
                    drawCircle(color = Color.Black, radius = 2f, center = Offset(px, py - pr * 0.25f))
                    // Cap/Hair Skate Look: orange Mohawk look
                    drawOval(
                        color = Color(0xFFFF5722),
                        topLeft = Offset(px - pr * 0.6f, py - pr * 1.3f),
                        size = Size(pr * 1.2f, pr * 0.5f)
                    )
                }

                // SCORE PANEL
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PONTOS: ${viewModel.runnerScore}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Grass, contentDescription = "Corn Count", tint = Color(0xFFFFEB3B), modifier = Modifier.size(16.dp))
                        Text("Milhos", color = Color(0xFFFFEB3B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // READY TUTORIAL OVERLAY
                if (viewModel.runnerState == "READY") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "[ Toque nos botões laterais para correr e desviar! ]",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // CRASHED STATE OVERLAY
                if (viewModel.runnerState == "CRASHED") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Pombo Colidiu! \uD83D\uDCA3", color = Color(0xFFEF5350), fontWeight = FontWeight.Black, fontSize = 26.sp)
                            Text("Total Conquistado: ${viewModel.runnerScore} pts", color = Color.White, fontSize = 15.sp)
                            Button(
                                onClick = { viewModel.moveRunnerLane(0) }, // Trigger restart via action
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26C6DA))
                            ) {
                                Text("Recomeçar Corrida", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Lane controllers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { viewModel.moveRunnerLane(-1) },
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .testTag("lane_left_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26C6DA))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Mover Esquerda")
                    Text("ESQUERDA", fontWeight = FontWeight.ExtraBold)
                }
            }

            Button(
                onClick = { viewModel.moveRunnerLane(1) },
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .testTag("lane_right_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26C6DA))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("DIREITA", fontWeight = FontWeight.ExtraBold)
                    Icon(Icons.Default.ArrowForward, contentDescription = "Mover Direita")
                }
            }
        }
    }
}
