package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.GameEntity
import com.example.data.model.SecurityLogEntity
import com.example.data.repository.GameRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)

    // Games catalog stream
    val games: StateFlow<List<GameEntity>> = repository.allGames
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Security logs stream
    val securityLogs: StateFlow<List<SecurityLogEntity>> = repository.recentLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Selected screen navigation state: "HOME", "DETAIL", "SECURITY_CENTER"
    var currentScreen by mutableStateOf("HOME")
    var selectedGameId by mutableStateOf<String?>(null)

    // Observed details of a selected game
    val selectedGame: StateFlow<GameEntity?> = snapshotFlow { selectedGameId }
        .flatMapLatest { id: String? ->
            if (id != null) repository.getGameFlow(id) else flowOf<GameEntity?>(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Interactive Download states mapped by GameId to show concurrent download visualizers
    var downloadMessages = mutableStateMapOf<String, String>()
    var downloadPercentages = mutableStateMapOf<String, Float>()

    // Current active download job reference to prevent double calls & allow canceling
    private val downloadJobs = mutableMapOf<String, Job>()

    // Search query for UI filter
    var searchQuery by mutableStateOf("")
    var selectedCategoryFilter by mutableStateOf("Todos")

    init {
        viewModelScope.launch {
            repository.initDatabaseIfNeeded()
        }
    }

    fun navigateToDetail(gameId: String) {
        selectedGameId = gameId
        currentScreen = "DETAIL"
    }

    fun navigateToHome() {
        selectedGameId = null
        currentScreen = "HOME"
    }

    fun navigateToSecurity() {
        currentScreen = "SECURITY_CENTER"
    }

    fun toggleFavorite(gameId: String, current: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(gameId, current)
        }
    }

    fun startDownload(gameId: String) {
        if (downloadJobs[gameId]?.isActive == true) return

        val job = viewModelScope.launch {
            repository.startSimulatedDownload(gameId)
                .catch { e ->
                    downloadMessages[gameId] = "Erro no download: ${e.localizedMessage}"
                }
                .collect { update ->
                    downloadPercentages[gameId] = update.progress
                    downloadMessages[gameId] = update.message
                }
        }
        downloadJobs[gameId] = job
    }

    fun resetGameStatus(gameId: String) {
        viewModelScope.launch {
            downloadJobs[gameId]?.cancel()
            downloadPercentages.remove(gameId)
            downloadMessages.remove(gameId)
            repository.resetGameStatus(gameId)
        }
    }

    // ==========================================
    // ARCADE GAME ENGINES (FOR SECURE COMPANIONS)
    // ==========================================

    // Active companion play state: "NONE", "ROBLOX", "MINECRAFT", "ANGRYBIRDS2", "SUBWAYSURFERS"
    var activeArcadeGame by mutableStateOf("NONE")

    fun startArcadeCompanion(gameId: String) {
        activeArcadeGame = gameId.uppercase()
        when (gameId) {
            "roblox" -> initRobloxObby()
            "minecraft" -> initMinecraftCraft()
            "angrybirds2" -> initAngryBirds()
            "subwaysurfers" -> initSubwaySurfers()
        }
    }

    fun quitArcade() {
        activeArcadeGame = "NONE"
        stopGameLoops()
    }

    private var gameLoopJob: Job? = null

    private fun stopGameLoops() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    // --- GAME 1: ROBLOX COMBO OBBY ---
    var obbyGameState by mutableStateOf("READY") // READY, PLAYING, GAMEOVER, WIN
    var obbyScore by mutableStateOf(0)
    var obbyPigeonY by mutableStateOf(150f)
    var obbyPigeonVelocityY by mutableStateOf(0f)
    val obbyObstacles = mutableStateMapOf<Int, ObbyBlock>() // id -> block
    private var obbyBlockIdCounter = 0
    private val obbyCeiling = 300f
    private val obbyPigeonX = 50f
    private val obbyPigeonRadius = 14f

    data class ObbyBlock(val id: Int, var x: Float, val gapY: Float, val gapSize: Float, val width: Float = 25f)

    fun initRobloxObby() {
        stopGameLoops()
        obbyGameState = "READY"
        obbyScore = 0
        obbyPigeonY = 150f
        obbyPigeonVelocityY = 0f
        obbyObstacles.clear()
        obbyBlockIdCounter = 0
    }

    fun jumpRobloxObby() {
        if (obbyGameState == "READY") {
            obbyGameState = "PLAYING"
            startGameLoopRoblox()
        }
        if (obbyGameState == "PLAYING") {
            obbyPigeonVelocityY = -6.5f // Jump up speed
        } else if (obbyGameState == "GAMEOVER" || obbyGameState == "WIN") {
            initRobloxObby()
            obbyGameState = "PLAYING"
            startGameLoopRoblox()
        }
    }

    private fun startGameLoopRoblox() {
        stopGameLoops()
        gameLoopJob = viewModelScope.launch {
            var frameCount = 0
            while (obbyGameState == "PLAYING") {
                delay(16) // ~60 fps
                frameCount++

                // Apply Gravity
                obbyPigeonVelocityY += 0.28f
                obbyPigeonY += obbyPigeonVelocityY

                // Cap screen boundaries
                if (obbyPigeonY < 10f) {
                    obbyPigeonY = 10f
                    obbyPigeonVelocityY = 0f
                }
                if (obbyPigeonY > obbyCeiling - 10f) {
                    // Fell down! Game over.
                    gameOverObby()
                }

                // Spawn Obstacles
                if (frameCount % 90 == 0) {
                    val gapY = (50..200).random().toFloat()
                    val gapSize = (85..110).random().toFloat()
                    obbyObstacles[obbyBlockIdCounter] = ObbyBlock(
                        id = obbyBlockIdCounter,
                        x = 320f,
                        gapY = gapY,
                        gapSize = gapSize
                    )
                    obbyBlockIdCounter++
                }

                // Move and collide check
                val keysToRemove = mutableListOf<Int>()
                for ((id, block) in obbyObstacles) {
                    block.x -= 2.6f + (obbyScore / 8) // Accelerate speed slowly

                    if (block.x < -30f) {
                        keysToRemove.add(id)
                        obbyScore += 10
                        if (obbyScore >= 150) {
                            obbyGameState = "WIN"
                            saveArcadeScore("roblox", obbyScore)
                        }
                    }

                    // Collision check
                    val isNearX = obbyPigeonX + obbyPigeonRadius > block.x && obbyPigeonX - obbyPigeonRadius < block.x + block.width
                    if (isNearX) {
                        val isInsideGap = obbyPigeonY - obbyPigeonRadius > block.gapY && obbyPigeonY + obbyPigeonRadius < block.gapY + block.gapSize
                        if (!isInsideGap) {
                            gameOverObby()
                        }
                    }
                }

                keysToRemove.forEach { obbyObstacles.remove(it) }
            }
        }
    }

    private fun gameOverObby() {
        obbyGameState = "GAMEOVER"
        saveArcadeScore("roblox", obbyScore)
        stopGameLoops()
    }

    // --- GAME 2: MINECRAFT CRAFT CANVAS ---
    val voxelGridSize = 10
    val voxelPaintGrid = mutableStateMapOf<String, Int>() // "x,y" -> colorIndex
    var activeVoxelColorIndex by mutableStateOf(1) // Active color (1 to 7)

    fun initMinecraftCraft() {
        stopGameLoops()
        // Prefill grid with a simple heart or pigeon design, or leave it blank
        for (x in 0 until voxelGridSize) {
            for (y in 0 until voxelGridSize) {
                voxelPaintGrid["$x,$y"] = 0
            }
        }
        // Base land
        for (x in 0 until voxelGridSize) {
            voxelPaintGrid["$x,9"] = 3 // green
            voxelPaintGrid["$x,8"] = 3 // green
        }
        // Easy starter pigeon structure in center
        voxelPaintGrid["4,5"] = 4 // Blue Grey
        voxelPaintGrid["5,5"] = 4
        voxelPaintGrid["4,6"] = 4
        voxelPaintGrid["5,6"] = 4
        voxelPaintGrid["6,6"] = 5 // yellow beak
    }

    fun setVoxelCell(x: Int, y: Int) {
        val key = "$x,$y"
        voxelPaintGrid[key] = activeVoxelColorIndex
        // For Minecraft block-building simulation: paint adds items.
        // Grant micro milestones scores!
        val filledCount = voxelPaintGrid.values.count { it > 0 }
        saveArcadeScore("minecraft", filledCount * 5)
    }

    fun clearMinecraftGrid() {
        for (x in 0 until voxelGridSize) {
            for (y in 0 until voxelGridSize) {
                voxelPaintGrid["$x,$y"] = 0
            }
        }
    }

    // --- GAME 3: ANGRY BIRDS SLINGSHOT ---
    var angryBirdState by mutableStateOf("READY") // READY, DRAGGING, FLYING, RETURNING, SCORED
    var angryScore by mutableStateOf(0)
    var angrySlingOriginX by mutableStateOf(60f)
    var angrySlingOriginY by mutableStateOf(210f)
    var angryBirdX by mutableStateOf(60f)
    var angryBirdY by mutableStateOf(210f)
    var angryBirdVelX by mutableStateOf(0f)
    var angryBirdVelY by mutableStateOf(0f)

    var angryTargetPigX by mutableStateOf(240f)
    var angryTargetPigY by mutableStateOf(150f)
    var angryTargetPigRadius by mutableStateOf(18f)
    var angryPigIsHit by mutableStateOf(false)

    fun initAngryBirds() {
        stopGameLoops()
        angryBirdState = "READY"
        resetAngryBirdPhysics()
        angryPigIsHit = false
        angryScore = 0
    }

    private fun resetAngryBirdPhysics() {
        angryBirdX = angrySlingOriginX
        angryBirdY = angrySlingOriginY
        angryBirdVelX = 0f
        angryBirdVelY = 0f
    }

    fun dragAngryBird(offsetX: Float, offsetY: Float) {
        if (angryBirdState == "READY" || angryBirdState == "DRAGGING") {
            angryBirdState = "DRAGGING"
            // Cap drag length
            val rawDx = offsetX
            val rawDy = offsetY
            val dist = kotlin.math.sqrt(rawDx * rawDx + rawDy * rawDy)
            val maxDrag = 65f
            if (dist > maxDrag) {
                angryBirdX = angrySlingOriginX + (rawDx / dist) * maxDrag
                angryBirdY = angrySlingOriginY + (rawDy / dist) * maxDrag
            } else {
                angryBirdX = angrySlingOriginX + rawDx
                angryBirdY = angrySlingOriginY + rawDy
            }
        }
    }

    fun launchAngryBird() {
        if (angryBirdState == "DRAGGING") {
            angryBirdState = "FLYING"
            // Launch vector is opposite of drag direction
            val dx = angrySlingOriginX - angryBirdX
            val dy = angrySlingOriginY - angryBirdY
            angryBirdVelX = dx * 0.22f
            angryBirdVelY = dy * 0.22f
            startAngryPhysicsLoop()
        }
    }

    private fun startAngryPhysicsLoop() {
        stopGameLoops()
        gameLoopJob = viewModelScope.launch {
            while (angryBirdState == "FLYING") {
                delay(18)

                // Drag dynamics
                angryBirdX += angryBirdVelX
                angryBirdY += angryBirdVelY

                // Gravity pull
                angryBirdVelY += 0.22f

                // Pig hit check (distance check)
                val distPigX = angryBirdX - angryTargetPigX
                val distPigY = angryBirdY - angryTargetPigY
                val distPig = kotlin.math.sqrt(distPigX * distPigX + distPigY * distPigY)
                if (distPig < (14f + angryTargetPigRadius) && !angryPigIsHit) {
                    angryPigIsHit = true
                    angryScore += 50
                    saveArcadeScore("angrybirds2", angryScore)
                    angryBirdVelX *= 0.4f // slow down bird on impact
                }

                // Bounce boundaries or ground check
                if (angryBirdY > 280f || angryBirdX > 320f || angryBirdX < 0f) {
                    angryBirdState = "RETURNING"
                    delay(800)
                    resetAngryBirdPhysics()
                    // Respawn target if hit
                    if (angryPigIsHit) {
                        angryTargetPigX = (150..270).random().toFloat()
                        angryTargetPigY = (80..200).random().toFloat()
                        angryPigIsHit = false
                    }
                    angryBirdState = "READY"
                }
            }
        }
    }

    // --- GAME 4: SUBWAY SURFERS LITE ---
    var runnerState by mutableStateOf("READY") // READY, RUNNING, CRASHED
    var runnerScore by mutableStateOf(0)
    var runnerPigeonLane by mutableStateOf(1) // 0, 1, 2
    val runnerObstacles = mutableStateMapOf<Int, RunnerItem>() // id -> Obstacle
    val runnerMoedas = mutableStateMapOf<Int, RunnerItem>() // id -> Moeda
    private var runnerIdCounter = 0

    data class RunnerItem(val id: Int, val lane: Int, var y: Float, val isObstacle: Boolean)

    fun initSubwaySurfers() {
        stopGameLoops()
        runnerState = "READY"
        runnerScore = 0
        runnerPigeonLane = 1
        runnerObstacles.clear()
        runnerMoedas.clear()
        runnerIdCounter = 0
    }

    fun moveRunnerLane(direction: Int) { // -1 for left, 1 for right
        if (runnerState == "READY") {
            runnerState = "RUNNING"
            startRunnerLoop()
        }
        if (runnerState == "RUNNING") {
            val newLane = runnerPigeonLane + direction
            if (newLane in 0..2) {
                runnerPigeonLane = newLane
            }
        } else if (runnerState == "CRASHED") {
            initSubwaySurfers()
            runnerState = "RUNNING"
            startRunnerLoop()
        }
    }

    private fun startRunnerLoop() {
        stopGameLoops()
        gameLoopJob = viewModelScope.launch {
            var ticks = 0
            while (runnerState == "RUNNING") {
                delay(20)
                ticks++

                // Score increment for running
                if (ticks % 5 == 0) {
                    runnerScore++
                }

                // Spawn obstacles (Obstaculos)
                if (ticks % 60 == 0) {
                    val obsLane = (0..2).random()
                    runnerObstacles[runnerIdCounter] = RunnerItem(runnerIdCounter, obsLane, -20f, true)
                    runnerIdCounter++
                }

                // Spawn Corn Coins (Moedas de Milho)
                if (ticks % 40 == 0) {
                    val moedaLane = (0..2).random()
                    // Don't spawn coin on top of obstacle
                    val hasObs = runnerObstacles.values.any { it.lane == moedaLane && it.y < 30f }
                    if (!hasObs) {
                        runnerMoedas[runnerIdCounter] = RunnerItem(runnerIdCounter, moedaLane, -20f, false)
                        runnerIdCounter++
                    }
                }

                // Move items and check collision
                val keysToRemoveObs = mutableListOf<Int>()
                for ((id, item) in runnerObstacles) {
                    item.y += 3.2f + (runnerScore / 100f) // faster speed over score

                    if (item.y > 310f) {
                        keysToRemoveObs.add(id)
                    }

                    // Collision check
                    // Player is vertically located around Y = 240..260f
                    val isCollidingY = item.y in 230f..265f
                    if (isCollidingY && item.lane == runnerPigeonLane) {
                        runnerState = "CRASHED"
                        saveArcadeScore("subwaysurfers", runnerScore)
                        stopGameLoops()
                    }
                }
                keysToRemoveObs.forEach { runnerObstacles.remove(it) }

                val keysToRemoveMoedas = mutableListOf<Int>()
                for ((id, item) in runnerMoedas) {
                    item.y += 3.2f + (runnerScore / 100f)

                    if (item.y > 310f) {
                        keysToRemoveMoedas.add(id)
                    }

                    // Coin collect check
                    val isCollectingY = item.y in 220f..265f
                    if (isCollectingY && item.lane == runnerPigeonLane) {
                        keysToRemoveMoedas.add(id)
                        runnerScore += 15
                    }
                }
                keysToRemoveMoedas.forEach { runnerMoedas.remove(it) }
            }
        }
    }

    private fun saveArcadeScore(gameId: String, score: Int) {
        viewModelScope.launch {
            repository.updateHighScore(gameId, score)
        }
    }

    override fun onCleared() {
        stopGameLoops()
        super.onCleared()
    }
}
