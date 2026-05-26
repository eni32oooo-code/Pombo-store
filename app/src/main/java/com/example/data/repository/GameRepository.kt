package com.example.data.repository

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.GameDao
import com.example.data.local.SecurityLogDao
import com.example.data.model.GameEntity
import com.example.data.model.SecurityLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameRepository(private val context: Context) {

    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java, "pombo_store_database"
    ).fallbackToDestructiveMigration().build()

    private val gameDao: GameDao = db.gameDao()
    private val securityLogDao: SecurityLogDao = db.securityLogDao()

    val allGames: Flow<List<GameEntity>> = gameDao.getAllGames()
    val recentLogs: Flow<List<SecurityLogEntity>> = securityLogDao.getRecentLogs()

    fun getGameFlow(id: String): Flow<GameEntity?> = gameDao.getGameByIdFlow(id)

    suspend fun initDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        val existing = gameDao.getAllGames().first()
        if (existing.isEmpty()) {
            val defaultGames = listOf(
                GameEntity(
                    id = "roblox",
                    title = "Roblox",
                    category = "Aventura & Criativo",
                    rating = 4.5f,
                    downloads = "500M+",
                    size = "155 MB",
                    tagline = "Crie, jogue e imagine mundos infinitos.",
                    description = "Roblox é o universo virtual definitivo que permite que você jogue, crie e compartilhe experiências com amigos. Junte-se a milhões de pessoas e explore uma variedade infinita de mundos imersivos criados por uma comunidade global! No Pombo Store, as permissões de rede são rigidamente protegidas para sua segurança.",
                    safetyScore = 98,
                    pigeonMessage = "Coo! Analisei todos os pacotes UDP deste jogo. O Roblox é incrivelmente seguro aqui. Experimente o simulador de Pombo-Obby!",
                    status = "IDLE",
                    downloadProgress = 0f
                ),
                GameEntity(
                    id = "minecraft",
                    title = "Minecraft",
                    category = "Construção & Sobrevivência",
                    rating = 4.8f,
                    downloads = "100M+",
                    size = "650 MB",
                    tagline = "Explore mundos aleatórios e construa o que imaginar.",
                    description = "Explore mundos infinitos e construa desde a mais simples das cabanas até o mais suntuoso dos castelos. Jogue no modo criativo com recursos ilimitados ou explore as profundezas do mundo no modo sobrevivência, fabricando armas para se defender. Use nosso simulador de voxel em pixel art para desenhar suas criações!",
                    safetyScore = 100,
                    pigeonMessage = "Coo! Executável 100% livre de malware ou scripts ocultos. Sinta-se à vontade para minerar e craftar pixel arts raras na tela do jogo!",
                    status = "IDLE",
                    downloadProgress = 0f
                ),
                GameEntity(
                    id = "angrybirds2",
                    title = "Angry Birds 2",
                    category = "Arcade & Quebra-cabeça",
                    rating = 4.6f,
                    downloads = "100M+",
                    size = "240 MB",
                    tagline = "Os passarinhos mais famosos estão de volta em nova aventura.",
                    description = "Os pássaros mais bravos do mundo retornaram em Angry Birds 2! Escolha o bicho que você vai arremessar no estilingue, destrua as fortalezas dos porquinhos verdes e vença chefes épicos. Aproveite a física calibrada e jogue o clássico 'Pombo Launcher' integrado para diversão livre de vírus.",
                    safetyScore = 99,
                    pigeonMessage = "Coo! Verifiquei a assinatura criptográfica dos dados de física. Jogo limpo e pronto para decolar em nosso estilingue!",
                    status = "IDLE",
                    downloadProgress = 0f
                ),
                GameEntity(
                    id = "subwaysurfers",
                    title = "Subway Surfers",
                    category = "Corrida Infinita",
                    rating = 4.7f,
                    downloads = "1B+",
                    size = "120 MB",
                    tagline = "Desvie dos trens na corrida mais colorida do celular.",
                    description = "Ajude Jake, Tricky e Fresh a escapar de um inspetor emburrado e de seu cachorro no metrô! Corra sobre trilhos de trens, salte pontes de ferro e pegue moedas. No Pombo Store, nós adicionamos estabilidade extra para evitar qualquer anúncio que roube dados.",
                    safetyScore = 97,
                    pigeonMessage = "Coo! Scanner de anúncios suspeitos ativado. Todos os rastreadores foram zerados pela asas de proteção do Pombo!",
                    status = "IDLE",
                    downloadProgress = 0f
                ),
                GameEntity(
                    id = "brawlstars",
                    title = "Brawl Stars",
                    category = "Ação & Multiplayer",
                    rating = 4.7f,
                    downloads = "100M+",
                    size = "380 MB",
                    tagline = "Batalhas multiplayer 3v3 ultra-frenéticas.",
                    description = "Batalhas multijogador em ritmo acelerado com diversos modos de jogo. Desbloqueie brawlers lendários e melhore seus atributos. No simulador Pombo Store, garantimos segurança e zero lag para que a sua diversão seja sempre de altíssimo nível.",
                    safetyScore = 99,
                    pigeonMessage = "Coo! Servidores de segurança autenticados. A segurança nas redes do Brawl é certificada pela patrulha aérea pombal!",
                    status = "IDLE",
                    downloadProgress = 0f
                )
            )
            gameDao.insertGames(defaultGames)

            // Insert initial security logs
            insertLog("system", "Pombo Store", "Scanner de Segurança do Pombo ativado com sucesso.", true)
            insertLog("system", "Pombo Store", "Banco de dados de vírus e assinaturas atualizado hoje.", true)
        }
    }

    suspend fun insertLog(gameId: String, gameTitle: String, checkName: String, isSafe: Boolean, detail: String = "") {
        securityLogDao.insertLog(
            SecurityLogEntity(
                gameId = gameId,
                gameTitle = gameTitle,
                timestamp = System.currentTimeMillis(),
                checkName = checkName,
                isSafe = isSafe,
                detail = detail
            )
        )
    }

    suspend fun updateHighScore(gameId: String, score: Int) = withContext(Dispatchers.IO) {
        val game = gameDao.getGameById(gameId)
        if (game != null && score > game.arcadeHighScore) {
            gameDao.updateHighScore(gameId, score)
            insertLog(
                gameId,
                game.title,
                "Novo Recorde Arcade!",
                true,
                "O usuário atingiu o recorde de $score pontos no sandbox seguro!"
            )
        }
    }

    suspend fun toggleFavorite(gameId: String, current: Boolean) = withContext(Dispatchers.IO) {
        gameDao.updateFavorite(gameId, !current)
    }

    fun startSimulatedDownload(gameId: String) = flow {
        val game = gameDao.getGameById(gameId) ?: return@flow
        
        emit(DownloadProgressUpdate(gameId, "DOWNLOADING", 0.05f, "Iniciando download seguro..."))
        insertLog(gameId, game.title, "Início do Download", true, "Requisição de download criptografada HTTPS iniciada.")
        delay(800)

        val steps = listOf(
            "Conectando ao CDN Pombo Seguro..." to 0.15f,
            "Recebendo pacotes encadeados (15.2 MB/s)..." to 0.35f,
            "Baixando dados binários adicionais..." to 0.55f,
            "Download completo. Finalizando escrita..." to 0.75f
        )

        for ((msg, progress) in steps) {
            emit(DownloadProgressUpdate(gameId, "DOWNLOADING", progress, msg))
            delay(1000)
        }

        // Change status to SCANNING
        emit(DownloadProgressUpdate(gameId, "SCANNING", 0.80f, "Iniciando varredura antivírus..."))
        insertLog(gameId, game.title, "Scan de Malware", true, "Análise heurística de vírus concluída. Zero ameaças detectadas.")
        delay(1200)

        emit(DownloadProgressUpdate(gameId, "SCANNING", 0.90f, "Verificando assinatura criptográfica integrada..."))
        insertLog(gameId, game.title, "Assinatura Integrada", true, "Chave de assinatura SHA-256 bate perfeitamente com a fonte.")
        delay(1000)

        // EXTRACTING
        emit(DownloadProgressUpdate(gameId, "EXTRACTING", 0.95f, "Extraindo ativos e alocando memória restrita..."))
        insertLog(gameId, game.title, "Isolamento Sandbox", true, "Diretório virtual seguro (Sandbox) criado no banco de dados.")
        delay(1000)

        // INSTALLED
        emit(DownloadProgressUpdate(gameId, "INSTALLED", 1.0f, "Pronto para jogar com segurança! Coo!"))
        insertLog(gameId, game.title, "Instalação Segura Concluída", true, "O aplicativo foi empacotado e selado com o selo Pombo Seguro.")
        
        // Save state to room database
        val updatedGame = game.copy(
            status = "INSTALLED",
            downloadProgress = 1.0f,
            localDownloadCount = game.localDownloadCount + 1
        )
        gameDao.updateGame(updatedGame)
    }

    suspend fun resetGameStatus(gameId: String) = withContext(Dispatchers.IO) {
        val game = gameDao.getGameById(gameId)
        if (game != null) {
            gameDao.updateGame(game.copy(status = "IDLE", downloadProgress = 0f))
            insertLog(gameId, game.title, "Status Reiniciado", true, "Instalação reiniciada para nova verificação.")
        }
    }
}

data class DownloadProgressUpdate(
    val gameId: String,
    val status: String,
    val progress: Float,
    val message: String
)
