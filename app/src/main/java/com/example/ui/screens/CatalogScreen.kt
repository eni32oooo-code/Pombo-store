package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.ui.components.PomboMascot
import com.example.ui.viewmodel.StoreViewModel

@Composable
fun CatalogScreen(
    viewModel: StoreViewModel,
    games: List<GameEntity>,
    modifier: Modifier = Modifier
) {
    val categories = listOf("Todos", "Aventura & Criativo", "Construção & Sobrevivência", "Arcade & Quebra-cabeça", "Corrida Infinita", "Ação & Multiplayer")

    // Filter games locally based on search query or category selections
    val filteredGames = games.filter { game ->
        val matchesSearch = game.title.contains(viewModel.searchQuery, ignoreCase = true) ||
                game.category.contains(viewModel.searchQuery, ignoreCase = true)
        val matchesCategory = viewModel.selectedCategoryFilter == "Todos" || game.category == viewModel.selectedCategoryFilter
        matchesSearch && matchesCategory
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        // Pombo Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Pombo Store \uD83D\uDC23",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Downloads de Jogos 100% Seguros",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Scan Center mini badge button
                    IconButton(
                        onClick = { viewModel.navigateToSecurity() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .testTag("security_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Menu de Segurança",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Modern search input field
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = { Text("Buscar jogos populares (ex: Roblox, Minecraft)...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search Icon") },
                    trailingIcon = {
                        if (viewModel.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("search_field"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }
        }

        // Welcome mascot coo coo tips
        PomboMascot(
            message = "Olá! Eu sou o Pombo Auditor. Todos os jogos nessa loja passam por rígidos processos de isolamento para excluir vírus ou adwares. Escolha o seu!",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )

        // Filters horizontal row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val selected = viewModel.selectedCategoryFilter == category
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.selectedCategoryFilter = category },
                    label = { Text(text = category, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("filter_$category")
                )
            }
        }

        if (filteredGames.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "Search Off",
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Nenhum jogo encontrado",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tente digitar outra palavra ou mude o filtro.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            // Games Catalog Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredGames, key = { it.id }) { game ->
                    GameCatalogCard(
                        game = game,
                        onClick = { viewModel.navigateToDetail(game.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(game.id, game.isFavorite) }
                    )
                }
            }
        }
    }
}

@Composable
fun GameCatalogCard(
    game: GameEntity,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (game.status == "INSTALLED") MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else Color.Transparent,
                RoundedCornerShape(16.dp)
            )
            .testTag("game_card_${game.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header visual pattern representing game art
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp)
                    .background(getVectorBackgroundBrush(game.id)),
                contentAlignment = Alignment.Center
            ) {
                // Render stylized games via Canvas vectors
                GameVectorGraphic(gameId = game.id, modifier = Modifier.size(60.dp))

                // Corner indicators (Installed / Safety Score)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Protected shield badge
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Score Seguro",
                                tint = Color(0xFF66BB6A),
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "${game.safetyScore}%",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Favorite button
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (game.isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (game.isFavorite) Color(0xFFFFEB3B) else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // If installed, overlay clean tag
                if (game.status == "INSTALLED") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Instalado",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Info Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = game.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.category,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Estrela",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = game.rating.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = game.downloads + " baixados",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun GameVectorGraphic(gameId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (gameId) {
            "roblox" -> {
                // Red angular Roblox O character block
                drawRect(
                    color = Color(0xFFE53935),
                    topLeft = Offset(w * 0.15f, h * 0.15f),
                    size = Size(w * 0.7f, h * 0.7f)
                )
                // Middle safe cutout tilted
                drawRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.38f, h * 0.38f),
                    size = Size(w * 0.24f, h * 0.24f)
                )
            }
            "minecraft" -> {
                // Isometric-style Dirt and Grass Block
                val greenPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.85f, h * 0.3f)
                    lineTo(w * 0.5f, h * 0.5f)
                    lineTo(w * 0.15f, h * 0.3f)
                    close()
                }
                drawPath(greenPath, color = Color(0xFF4CAF50)) // grass top

                val sideDarkPath = Path().apply {
                    moveTo(w * 0.15f, h * 0.3f)
                    lineTo(w * 0.5f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.9f)
                    lineTo(w * 0.15f, h * 0.7f)
                    close()
                }
                drawPath(sideDarkPath, color = Color(0xFF5D4037)) // dirt side dark

                val sideLightPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.5f)
                    lineTo(w * 0.85f, h * 0.3f)
                    lineTo(w * 0.85f, h * 0.7f)
                    lineTo(w * 0.5f, h * 0.9f)
                    close()
                }
                drawPath(sideLightPath, color = Color(0xFF7D5648)) // dirt side light
            }
            "angrybirds2" -> {
                // Red round Angry Bird design
                drawCircle(
                    color = Color(0xFFD32F2F), // Red body
                    radius = w * 0.42f,
                    center = Offset(w * 0.5f, h * 0.55f)
                )
                // White belly
                drawOval(
                    color = Color.White,
                    topLeft = Offset(w * 0.32f, h * 0.65f),
                    size = Size(w * 0.36f, h * 0.25f)
                )
                // Eyebrows: Angry bold V shape
                val eyebrowPath = Path().apply {
                    moveTo(w * 0.25f, h * 0.35f)
                    lineTo(w * 0.5f, h * 0.45f)
                    lineTo(w * 0.75f, h * 0.35f)
                    lineTo(w * 0.65f, h * 0.31f)
                    lineTo(w * 0.5f, h * 0.38f)
                    lineTo(w * 0.35f, h * 0.31f)
                    close()
                }
                drawPath(eyebrowPath, color = Color.Black)

                // White big eyes
                drawCircle(color = Color.White, radius = w * 0.12f, center = Offset(w * 0.38f, h * 0.44f))
                drawCircle(color = Color.White, radius = w * 0.12f, center = Offset(w * 0.62f, h * 0.44f))
                // Pupils
                drawCircle(color = Color.Black, radius = w * 0.04f, center = Offset(w * 0.41f, h * 0.44f))
                drawCircle(color = Color.Black, radius = w * 0.04f, center = Offset(w * 0.59f, h * 0.44f))

                // Yellow beak
                val beakPath = Path().apply {
                    moveTo(w * 0.42f, h * 0.48f)
                    lineTo(w * 0.58f, h * 0.48f)
                    lineTo(w * 0.5f, h * 0.62f)
                    close()
                }
                drawPath(beakPath, color = Color(0xFFFFEB3B))
            }
            "subwaysurfers" -> {
                // Subway graffiti spray can or skate visual
                drawRoundRect(
                    color = Color(0xFFEF5350), // Cap
                    topLeft = Offset(w * 0.38f, h * 0.15f),
                    size = Size(w * 0.24f, h * 0.15f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF26C6DA), // spray body
                    topLeft = Offset(w * 0.25f, h * 0.3f),
                    size = Size(w * 0.5f, h * 0.55f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
                // Subway arrow detail yellow
                drawCircle(
                    color = Color(0xFFFFCA28),
                    radius = w * 0.14f,
                    center = Offset(w * 0.5f, h * 0.58f)
                )
            }
            "brawlstars" -> {
                // Blue star crest badge
                drawCircle(
                    color = Color(0xFFFF9800), // Orange frame
                    radius = w * 0.44f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                // Yellow Inner Star
                val starPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.16f)
                    lineTo(w * 0.6f, h * 0.38f)
                    lineTo(w * 0.84f, h * 0.38f)
                    lineTo(w * 0.65f, h * 0.52f)
                    lineTo(w * 0.72f, h * 0.78f)
                    lineTo(w * 0.5f, h * 0.62f)
                    lineTo(w * 0.28f, h * 0.78f)
                    lineTo(w * 0.35f, h * 0.52f)
                    lineTo(w * 0.16f, h * 0.38f)
                    lineTo(w * 0.4f, h * 0.38f)
                    close()
                }
                drawPath(starPath, color = Color(0xFFFFEB3B))
                // Angry eyes bandage on star center
                drawRect(
                    color = Color(0xFF37474F),
                    topLeft = Offset(w * 0.35f, h * 0.46f),
                    size = Size(w * 0.3f, h * 0.08f)
                )
            }
            else -> {
                // Draw a beautiful default gamepad bodies
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.2f, h * 0.36f),
                    size = Size(w * 0.6f, h * 0.28f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
                // dpad crossed line
                drawCircle(color = Color(0xFF37474F), radius = w * 0.06f, center = Offset(w * 0.38f, h * 0.5f))
                // buttons
                drawCircle(color = Color(0xFFE53935), radius = w * 0.04f, center = Offset(w * 0.62f, h * 0.5f))
            }
        }
    }
}

fun getVectorBackgroundBrush(gameId: String): Brush {
    return when (gameId) {
        "roblox" -> Brush.radialGradient(
            colors = listOf(Color(0xFFFF8A80), Color(0xFFC62828))
        )
        "minecraft" -> Brush.radialGradient(
            colors = listOf(Color(0xFF81C784), Color(0xFF2E7D32))
        )
        "angrybirds2" -> Brush.radialGradient(
            colors = listOf(Color(0xFFFF8A80), Color(0xFFE53935))
        )
        "subwaysurfers" -> Brush.radialGradient(
            colors = listOf(Color(0xFF80DEEA), Color(0xFF00838F))
        )
        "brawlstars" -> Brush.radialGradient(
            colors = listOf(Color(0xFFFFD54F), Color(0xFFEF6C00))
        )
        else -> Brush.radialGradient(
            colors = listOf(Color(0xFFECEFF1), Color(0xFF90A4AE))
        )
    }
}
