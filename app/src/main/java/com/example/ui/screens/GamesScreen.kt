package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.BannerAd
import com.example.ui.components.AnimatedGradientText
import com.example.ui.components.CyberActionButton
import com.example.ui.components.CyberGlassCard
import com.example.ui.games.ColorMatchGame
import com.example.ui.games.DiceGame
import com.example.ui.games.FastTapGame
import com.example.ui.games.MemoryGame
import com.example.ui.games.MergeGame
import com.example.ui.games.NumberGuessGame
import com.example.ui.games.QuizGame
import com.example.ui.games.RpsGame
import com.example.ui.games.SnakeGame
import com.example.ui.games.WhackGame
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.viewmodel.MainUiState
import com.example.util.SettingsManager

/**
 * Games screen: a grid of 10 fully offline time-pass games.
 * Games give LOCAL game points only — they never touch the real
 * balance/stats. After a game finishes, a "Watch Ad & Earn" card reuses
 * the existing rewarded-ad flow (wired by MainActivity).
 */
private data class GameInfo(
    val id: String,
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val accent: Color,
)

@Composable
fun GamesScreen(
    uiState: MainUiState,
    onWatchRewardedAd: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context.applicationContext) }
    var selectedGameId by remember { mutableStateOf<String?>(null) }

    val games = listOf(
        GameInfo("fast_tap", strings.gameFastTap, strings.gameFastTapDesc, Icons.Filled.Timer, AmberGlow),
        GameInfo("memory", strings.gameMemory, strings.gameMemoryDesc, Icons.Filled.GridView, NeonCyan),
        GameInfo("snake", strings.gameSnake, strings.gameSnakeDesc, Icons.Filled.SportsEsports, CyberEmerald),
        GameInfo("rps", strings.gameRps, strings.gameRpsDesc, Icons.Filled.Casino, ElectricBlue),
        GameInfo("dice", strings.gameDice, strings.gameDiceDesc, Icons.Filled.Casino, AmberGlow),
        GameInfo("whack", strings.gameWhack, strings.gameWhackDesc, Icons.Filled.Star, CrimsonAlert),
        GameInfo("color_match", strings.gameColorMatch, strings.gameColorMatchDesc, Icons.Filled.Palette, NeonCyan),
        GameInfo("number_guess", strings.gameNumberGuess, strings.gameNumberGuessDesc, Icons.Filled.Quiz, ElectricBlue),
        GameInfo("quiz", strings.gameQuiz, strings.gameQuizDesc, Icons.Filled.Quiz, CyberEmerald),
        GameInfo("merge", strings.gameMerge, strings.gameMergeDesc, Icons.Filled.GridView, AmberGlow),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        AnimatedGradientText(text = strings.gamesTitle, fontSizeSp = 22)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.gamesSubtitle,
            color = appColors.textSecondary,
            fontSize = 12.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.gamePointsNote,
            color = appColors.textSecondary,
            fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (selectedGameId == null) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(games) { game ->
                    GameCard(
                        game = game,
                        best = settingsManager.getBestScore(game.id),
                        onClick = { selectedGameId = game.id },
                    )
                }
            }
        } else {
            val game = games.first { it.id == selectedGameId }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedGameId = null }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = null,
                            tint = appColors.textPrimary,
                        )
                    }
                    Text(
                        text = game.title,
                        color = appColors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                key(selectedGameId) {
                    when (selectedGameId) {
                        "fast_tap" -> FastTapGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "memory" -> MemoryGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "snake" -> SnakeGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "rps" -> RpsGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "dice" -> DiceGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "whack" -> WhackGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "color_match" -> ColorMatchGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "number_guess" -> NumberGuessGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "quiz" -> QuizGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                        "merge" -> MergeGame(settingsManager, onWatchRewardedAd, uiState.isRewardedAdBusy)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        BannerAd(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun GameCard(
    game: GameInfo,
    best: Int,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowAccent = game.accent,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(game.accent.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = game.icon,
                contentDescription = null,
                tint = game.accent,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = game.title,
            color = appColors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = game.desc,
            color = appColors.textSecondary,
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = game.accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = strings.gameTapToPlay,
                color = game.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        if (best > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${strings.gameBest}: $best",
                color = appColors.textSecondary,
                fontSize = 11.sp,
            )
        }
    }
}

/** Score + best-score row shown at the top of every game. */
@Composable
fun GameScoreRow(score: Int, best: Int) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Text(
            text = "${strings.gameScore}: $score",
            color = NeonCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        Text(
            text = "${strings.gameBest}: $best",
            color = appColors.textSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
    }
}

/** "Watch Ad & Earn" card — reuses the existing rewarded-ad flow. */
@Composable
fun WatchAdCard(
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowAccent = CyberEmerald,
    ) {
        CyberActionButton(
            text = strings.watchAdToEarn + " ৳1.00",
            onClick = onWatchRewardedAd,
            isLoading = isRewardedAdBusy,
            accentColor = CyberEmerald,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = strings.gamePointsNote,
            color = appColors.textSecondary,
            fontSize = 11.sp,
        )
    }
}

/** Result card shown when a game finishes: score, best, Play Again, ad card. */
@Composable
fun GameFinishCard(
    title: String,
    score: Int,
    best: Int,
    onPlayAgain: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
    playAgainText: String? = null,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowAccent = NeonCyan,
    ) {
        Text(
            text = title,
            color = appColors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${strings.gameYourScore}: $score",
            color = NeonCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        Text(
            text = "${strings.gameBest}: $best",
            color = appColors.textSecondary,
            fontSize = 14.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        CyberActionButton(
            text = playAgainText ?: strings.playAgain,
            onClick = onPlayAgain,
            accentColor = NeonCyan,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        WatchAdCard(
            onWatchRewardedAd = onWatchRewardedAd,
            isRewardedAdBusy = isRewardedAdBusy,
        )
    }
}
