package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.ui.components.PomboMascot
import com.example.ui.viewmodel.StoreViewModel

@Composable
fun DetailScreen(
    viewModel: StoreViewModel,
    game: GameEntity,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Retrieve live download statistics from viewmodel for this game
    val progress = viewModel.downloadPercentages[game.id] ?: 0f
    val message = viewModel.downloadMessages[game.id] ?: "Clique em Baixar para iniciar a verificação."

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Custom App top navigation bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { viewModel.navigateToHome() },
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar ao Catálogo"
                        )
                    }
                    Text(
                        text = game.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleFavorite(game.id, game.isFavorite) }
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Favoritar",
                        tint = if (game.isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Visual game banner with Canvas graphic item
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(getVectorBackgroundBrush(game.id)),
                    contentAlignment = Alignment.Center
                ) {
                    GameVectorGraphic(gameId = game.id, modifier = Modifier.size(95.dp))
                }
            }

            // Specs Row (Downloads, Size, Rating, Safety)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpecItem(
                        icon = Icons.Default.Download,
                        title = "Downloads",
                        value = game.downloads,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Divider(modifier = Modifier.width(1.dp).height(24.dp))
                    SpecItem(
                        icon = Icons.Default.SdCard,
                        title = "Tamanho",
                        value = game.size,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Divider(modifier = Modifier.width(1.dp).height(24.dp))
                    SpecItem(
                        icon = Icons.Default.Star,
                        title = "Avaliação",
                        value = game.rating.toString(),
                        tint = Color(0xFFFFB300)
                    )
                    Divider(modifier = Modifier.width(1.dp).height(24.dp))
                    SpecItem(
                        icon = Icons.Default.Shield,
                        title = "Segurança",
                        value = "${game.safetyScore}%",
                        tint = Color(0xFF4CAF50)
                    )
                }
            }

            // Pigeon auditor active review
            PomboMascot(
                message = game.pigeonMessage,
                speechBubbleColor = MaterialTheme.colorScheme.secondaryContainer,
                textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.fillMaxWidth()
            )

            // Game Action / Download Panel
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Instalação Sandbox e Isolamento",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Status: " + getReadableStatus(game.status),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }

                        // Reset button if already installed, to download again
                        if (game.status == "INSTALLED") {
                            TextButton(
                                onClick = { viewModel.resetGameStatus(game.id) },
                                modifier = Modifier.testTag("reset_status_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", modifier = Modifier.size(14.dp))
                                    Text("Reinstalar", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Progress bar
                    if (game.status == "DOWNLOADING" || game.status == "SCANNING" || game.status == "EXTRACTING") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = progress,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = message,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Main trigger buttons
                    when (game.status) {
                        "IDLE" -> {
                            Button(
                                onClick = { viewModel.startDownload(game.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("action_download_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = "Selo Seguro")
                                    Text("Baixar Seguro & Rápido", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        "DOWNLOADING", "SCANNING", "EXTRACTING" -> {
                            Button(
                                onClick = { },
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Processando Sandbox...", fontWeight = FontWeight.Bold)
                            }
                        }
                        "INSTALLED" -> {
                            // Launch game!
                            Button(
                                onClick = { viewModel.startArcadeCompanion(game.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("action_play_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Jogar")
                                    Text("Jogar Companion Seguro", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Score highscore badge
                    if (game.arcadeHighScore > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = "Troféu", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                                    Text("Seu Recorde neste Companion:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                Text("${game.arcadeHighScore} pts", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))
                            }
                        }
                    }
                }
            }

            // Description Details
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Sobre o Jogo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = game.tagline,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    lineHeight = 18.sp
                )
                Text(
                    text = game.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    lineHeight = 18.sp
                )
            }

            // Check security attributes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Camadas de Blindagem Pombo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SecurityCheckItem(title = "Heurística Antivírus Premium", desc = "Varredura ativa buscando scripts suspeitos e ransomware.")
                SecurityCheckItem(title = "Controle Securizado de Internet (No-Interferência)", desc = "Garantia de que os servidores locais não vazam dados privados.")
                SecurityCheckItem(title = "Remoção Ativa de Adware", desc = "Filtro integrado para cessar spam e popups estressantes.")
                SecurityCheckItem(title = "Sandbox Local Exclusivo", desc = "Isolamento computacional completo em sistema de banco integrado.")
            }
        }
    }
}

@Composable
fun SpecItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.width(68.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = title,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SecurityCheckItem(title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Verificado",
            tint = Color(0xFF4CAF50),
            modifier = Modifier.size(16.dp).offset(y = 2.dp)
        )
        Column {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(text = desc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), lineHeight = 13.sp)
        }
    }
}

fun getReadableStatus(status: String): String {
    return when (status) {
        "IDLE" -> "Disponível para Download"
        "DOWNLOADING" -> "Baixando Pacotes..."
        "SCANNING" -> "Escaneando Vírus / Adwares..."
        "EXTRACTING" -> "Instalando Sandbox..."
        "INSTALLED" -> "Instalado com Segurança"
        else -> status
    }
}
