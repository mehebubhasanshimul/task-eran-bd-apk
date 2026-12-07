package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberActionButton
import com.example.ui.components.CyberGlassCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.GameFinishCard
import com.example.ui.screens.GameScoreRow
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.util.SettingsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

/** Saves a finished game's best score and returns the stored best. */
private fun saveBest(settingsManager: SettingsManager, gameId: String, score: Int): Int {
    settingsManager.saveBestScore(gameId, score)
    return settingsManager.getBestScore(gameId)
}

/** Cross-shaped direction pad (up / left / down / right buttons). */
@Composable
private fun DirectionPad(
    onUp: () -> Unit,
    onDown: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
) {
    val appColors = LocalAppColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DirButton(Icons.Filled.ArrowUpward, onUp, appColors.textPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            DirButton(Icons.Filled.ArrowBack, onLeft, appColors.textPrimary)
            Spacer(modifier = Modifier.width(16.dp))
            DirButton(Icons.Filled.ArrowDownward, onDown, appColors.textPrimary)
            Spacer(modifier = Modifier.width(16.dp))
            DirButton(Icons.Filled.ArrowForward, onRight, appColors.textPrimary)
        }
    }
}

@Composable
private fun DirButton(icon: ImageVector, onClick: () -> Unit, tint: Color) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(56.dp)
            .background(NeonCyan.copy(alpha = 0.12f), CircleShape)
            .border(1.dp, NeonCyan.copy(alpha = 0.4f), CircleShape),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
    }
}

// ---------------------------------------------------------------------------
// 1. Fast Tap — 10 seconds, count taps
// ---------------------------------------------------------------------------

@Composable
fun FastTapGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    var taps by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("fast_tap")) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        running = false
        best = saveBest(settingsManager, "fast_tap", taps)
        finished = true
    }

    fun reset() {
        taps = 0
        timeLeft = 10
        running = false
        finished = false
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = taps, best = best)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "$timeLeft",
            color = NeonCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 56.sp,
        )
        Text(
            text = if (strings.languageCode == "bn") "সেকেন্ড বাকি" else "seconds left",
            color = appColors.textSecondary,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(20.dp))
        if (!finished) {
            CyberActionButton(
                text = if (running) "${strings.gameTaps}: $taps" else strings.gameStart,
                onClick = {
                    if (!running) {
                        taps = 0
                        timeLeft = 10
                        running = true
                    } else {
                        taps++
                    }
                },
                accentColor = AmberGlow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.tapToStart,
                color = appColors.textSecondary,
                fontSize = 12.sp,
            )
        } else {
            GameFinishCard(
                title = strings.gameTimeUp,
                score = taps,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Memory Match — 8 cards, 4 pairs
// ---------------------------------------------------------------------------

@Composable
fun MemoryGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }
    val symbols = listOf("★", "♥", "●", "▲")
    val cards = remember(round) { (symbols + symbols).shuffled(Random) }
    var flipped by remember(round) { mutableStateOf(setOf<Int>()) }
    var matched by remember(round) { mutableStateOf(setOf<Int>()) }
    var moves by remember(round) { mutableIntStateOf(0) }
    var pairs by remember(round) { mutableIntStateOf(0) }
    var score by remember(round) { mutableIntStateOf(0) }
    var lock by remember(round) { mutableStateOf(false) }
    var finished by remember(round) { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("memory")) }

    fun onCardClick(index: Int) {
        if (lock || finished) return
        if (index in flipped || index in matched) return
        val newFlipped = flipped + index
        flipped = newFlipped
        if (newFlipped.size == 2) {
            moves++
            lock = true
            val pair = newFlipped.toList()
            val first = pair[0]
            val second = pair[1]
            scope.launch {
                delay(700L)
                if (cards[first] == cards[second]) {
                    matched = matched + first + second
                    pairs++
                    if (pairs == 4) {
                        val finalScore = (50 - moves * 2).coerceAtLeast(4)
                        score = finalScore
                        best = saveBest(settingsManager, "memory", finalScore)
                        finished = true
                    }
                } else {
                    flipped = emptySet()
                }
                lock = false
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${strings.gameMoves}: $moves   •   ${strings.gameMatches}: $pairs/4",
            color = appColors.textSecondary,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        for (row in 0 until 4) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                for (col in 0 until 4) {
                    val index = row * 4 + col
                    val faceUp = index in flipped || index in matched
                    val isMatched = index in matched
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isMatched -> CyberEmerald.copy(alpha = 0.25f)
                                    faceUp -> NeonCyan.copy(alpha = 0.22f)
                                    else -> appColors.surface
                                },
                                RoundedCornerShape(12.dp),
                            )
                            .border(
                                1.dp,
                                if (faceUp) NeonCyan.copy(alpha = 0.6f) else appColors.border,
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { onCardClick(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (faceUp) cards[index] else "?",
                            color = if (isMatched) CyberEmerald else appColors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (finished) {
            GameFinishCard(
                title = strings.youWin,
                score = score,
                best = best,
                onPlayAgain = { round++ },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Snake — 12x12 grid, timer movement, direction buttons
// ---------------------------------------------------------------------------

private const val SNAKE_GRID = 12

private fun randomFood(snake: List<Pair<Int, Int>>): Pair<Int, Int> {
    var cell: Pair<Int, Int>
    do {
        cell = Pair(Random.nextInt(SNAKE_GRID), Random.nextInt(SNAKE_GRID))
    } while (cell in snake)
    return cell
}

@Composable
fun SnakeGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val appColors = LocalAppColors.current
    var snake by remember { mutableStateOf(listOf(Pair(6, 6), Pair(6, 5), Pair(6, 4))) }
    var direction by remember { mutableStateOf(Pair(0, 1)) }
    var food by remember { mutableStateOf(randomFood(listOf(Pair(6, 6), Pair(6, 5), Pair(6, 4)))) }
    var running by remember { mutableStateOf(false) }
    var over by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("snake")) }

    fun gameOver() {
        running = false
        over = true
        best = saveBest(settingsManager, "snake", score)
    }

    fun step() {
        if (!running || over) return
        val head = snake.first()
        val newHead = Pair(head.first + direction.first, head.second + direction.second)
        if (newHead.first !in 0 until SNAKE_GRID || newHead.second !in 0 until SNAKE_GRID) {
            gameOver()
            return
        }
        val eating = newHead == food
        val bodyToCheck = if (eating) snake else snake.dropLast(1)
        if (newHead in bodyToCheck) {
            gameOver()
            return
        }
        snake = listOf(newHead) + if (eating) snake else snake.dropLast(1)
        if (eating) {
            score++
            food = randomFood(snake)
        }
    }

    LaunchedEffect(running) {
        while (running) {
            delay(180L)
            step()
        }
    }

    fun setDirection(next: Pair<Int, Int>) {
        // Never allow an instant 180-degree reversal.
        if (direction.first == -next.first && direction.second == -next.second) return
        direction = next
    }

    fun reset() {
        snake = listOf(Pair(6, 6), Pair(6, 5), Pair(6, 4))
        direction = Pair(0, 1)
        food = randomFood(snake)
        running = false
        over = false
        score = 0
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .background(appColors.surface, RoundedCornerShape(12.dp))
                .border(1.dp, appColors.border, RoundedCornerShape(12.dp))
                .padding(4.dp),
        ) {
            for (row in 0 until SNAKE_GRID) {
                Row {
                    for (col in 0 until SNAKE_GRID) {
                        val cell = Pair(row, col)
                        val color = when {
                            cell == snake.first() -> NeonCyan
                            cell in snake -> CyberEmerald
                            cell == food -> CrimsonAlert
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(color, RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (!over) {
            if (!running) {
                CyberActionButton(
                    text = LocalAppStrings.current.gameStart,
                    onClick = { running = true },
                    accentColor = CyberEmerald,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            DirectionPad(
                onUp = { setDirection(Pair(-1, 0)) },
                onDown = { setDirection(Pair(1, 0)) },
                onLeft = { setDirection(Pair(0, -1)) },
                onRight = { setDirection(Pair(0, 1)) },
            )
        } else {
            GameFinishCard(
                title = LocalAppStrings.current.gameOver,
                score = score,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Rock Paper Scissors
// ---------------------------------------------------------------------------

@Composable
fun RpsGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    val choices = listOf(strings.gameRock, strings.gamePaper, strings.gameScissors)
    var player by remember { mutableStateOf<String?>(null) }
    var cpu by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) } // "win" / "lose" / "draw"
    var wins by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("rps")) }

    fun play(choice: String) {
        val cpuChoice = choices.random()
        player = choice
        cpu = cpuChoice
        val outcome = when {
            choice == cpuChoice -> "draw"
            (choice == strings.gameRock && cpuChoice == strings.gameScissors) ||
                (choice == strings.gamePaper && cpuChoice == strings.gameRock) ||
                (choice == strings.gameScissors && cpuChoice == strings.gamePaper) -> "win"
            else -> "lose"
        }
        result = outcome
        if (outcome == "win") {
            wins++
            best = saveBest(settingsManager, "rps", wins)
        }
    }

    fun resetRound() {
        player = null
        cpu = null
        result = null
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = wins, best = best)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${strings.gameWins}: $wins",
            color = appColors.textSecondary,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            for (choice in choices) {
                CyberActionButton(
                    text = choice,
                    onClick = { play(choice) },
                    accentColor = NeonCyan,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (result != null) {
            CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = NeonCyan) {
                Text(
                    text = "${strings.gameYourChoice}: ${player ?: ""}",
                    color = appColors.textPrimary,
                    fontSize = 15.sp,
                )
                Text(
                    text = "${strings.gameCpuChoice}: ${cpu ?: ""}",
                    color = appColors.textPrimary,
                    fontSize = 15.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (result) {
                        "win" -> strings.youWin
                        "lose" -> strings.youLose
                        else -> strings.draw
                    },
                    color = when (result) {
                        "win" -> CyberEmerald
                        "lose" -> CrimsonAlert
                        else -> AmberGlow
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            GameFinishCard(
                title = when (result) {
                    "win" -> strings.youWin
                    "lose" -> strings.youLose
                    else -> strings.draw
                },
                score = wins,
                best = best,
                onPlayAgain = { resetRound() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Lucky Dice — two dice, big numbers
// ---------------------------------------------------------------------------

@Composable
fun DiceGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    var die1 by remember { mutableIntStateOf(0) }
    var die2 by remember { mutableIntStateOf(0) }
    var rolled by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("dice")) }

    fun roll() {
        die1 = Random.nextInt(1, 7)
        die2 = Random.nextInt(1, 7)
        rolled = true
        best = saveBest(settingsManager, "dice", die1 + die2)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = if (rolled) die1 + die2 else 0, best = best)
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            for (value in listOf(die1, die2)) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(appColors.surface, RoundedCornerShape(16.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (rolled) "$value" else "?",
                        color = appColors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (rolled) {
            Text(
                text = "${strings.gameScore}: ${die1 + die2}",
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            GameFinishCard(
                title = strings.gameYourScore,
                score = die1 + die2,
                best = best,
                onPlayAgain = { rolled = false },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
                playAgainText = strings.gameRoll,
            )
        } else {
            CyberActionButton(
                text = strings.gameRoll,
                onClick = { roll() },
                accentColor = AmberGlow,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Whack-a-Mole — 3x3 grid, 30 seconds
// ---------------------------------------------------------------------------

@Composable
fun WhackGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    var mole by remember { mutableIntStateOf(-1) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("whack")) }

    // Mole hops to a random cell every ~700ms while running.
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (running && timeLeft > 0) {
            delay(700L)
            if (running) mole = Random.nextInt(9)
        }
    }

    // 30-second countdown.
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        running = false
        mole = -1
        best = saveBest(settingsManager, "whack", score)
        finished = true
    }

    fun reset() {
        mole = -1
        timeLeft = 30
        score = 0
        running = false
        finished = false
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "$timeLeft ${if (strings.languageCode == "bn") "সেকেন্ড" else "s"}",
            color = if (timeLeft <= 5) CrimsonAlert else NeonCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        for (row in 0 until 3) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    val isMole = index == mole && running
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isMole) CrimsonAlert.copy(alpha = 0.85f) else appColors.surface,
                                RoundedCornerShape(16.dp),
                            )
                            .border(1.dp, appColors.border, RoundedCornerShape(16.dp))
                            .clickable {
                                if (isMole) {
                                    score++
                                    mole = -1
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isMole) "●" else "",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 40.sp,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (!finished) {
            if (!running) {
                CyberActionButton(
                    text = strings.gameStart,
                    onClick = {
                        score = 0
                        timeLeft = 30
                        mole = Random.nextInt(9)
                        running = true
                    },
                    accentColor = CyberEmerald,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            GameFinishCard(
                title = strings.gameTimeUp,
                score = score,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Color Match — word in a (possibly different) color, 10 rounds
// ---------------------------------------------------------------------------

private data class ColorWord(val bn: String, val en: String, val color: Color)

private val COLOR_WORDS = listOf(
    ColorWord("লাল", "RED", Color(0xFFE53935)),
    ColorWord("সবুজ", "GREEN", Color(0xFF43A047)),
    ColorWord("নীল", "BLUE", Color(0xFF1E88E5)),
    ColorWord("হলুদ", "YELLOW", Color(0xFFF9A825)),
    ColorWord("গোলাপি", "PINK", Color(0xFFEC407A)),
)

@Composable
fun ColorMatchGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }
    var wordIndex by remember { mutableIntStateOf(Random.nextInt(COLOR_WORDS.size)) }
    var colorIndex by remember { mutableIntStateOf(Random.nextInt(COLOR_WORDS.size)) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) } // "correct" / "wrong"
    var finished by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("color_match")) }

    fun nextRound() {
        if (round >= 9) {
            best = saveBest(settingsManager, "color_match", score)
            finished = true
            return
        }
        round++
        wordIndex = Random.nextInt(COLOR_WORDS.size)
        colorIndex = Random.nextInt(COLOR_WORDS.size)
        feedback = null
    }

    fun answer(saidMatch: Boolean) {
        if (feedback != null || finished) return
        val actuallyMatches = wordIndex == colorIndex
        val correct = saidMatch == actuallyMatches
        if (correct) score++
        feedback = if (correct) "correct" else "wrong"
        scope.launch {
            delay(800L)
            nextRound()
        }
    }

    fun reset() {
        round = 0
        wordIndex = Random.nextInt(COLOR_WORDS.size)
        colorIndex = Random.nextInt(COLOR_WORDS.size)
        score = 0
        feedback = null
        finished = false
    }

    val word = COLOR_WORDS[wordIndex]
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${strings.gameQuestionOf} ${round + 1}/10",
            color = appColors.textSecondary,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(24.dp))
        if (!finished) {
            Text(
                text = if (strings.languageCode == "bn") word.bn else word.en,
                color = COLOR_WORDS[colorIndex].color,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (strings.languageCode == "bn") "রঙ কি শব্দের সাথে মিলছে?" else "Does the color match the word?",
                color = appColors.textSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                CyberActionButton(
                    text = strings.gameMatch,
                    onClick = { answer(true) },
                    enabled = feedback == null,
                    accentColor = CyberEmerald,
                    modifier = Modifier.weight(1f),
                )
                CyberActionButton(
                    text = strings.gameNoMatch,
                    onClick = { answer(false) },
                    enabled = feedback == null,
                    accentColor = CrimsonAlert,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (feedback != null) {
                Text(
                    text = if (feedback == "correct") strings.gameCorrect else strings.youLose,
                    color = if (feedback == "correct") CyberEmerald else CrimsonAlert,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            }
        } else {
            GameFinishCard(
                title = strings.gameTimeUp,
                score = score,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 8. Number Guess — secret 1-100
// ---------------------------------------------------------------------------

@Composable
fun NumberGuessGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    var secret by remember { mutableIntStateOf(Random.nextInt(1, 101)) }
    var input by remember { mutableStateOf("") }
    var attempts by remember { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf<String?>(null) } // "high" / "low" / "correct"
    var won by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("number_guess")) }

    fun submit() {
        if (won) return
        val guess = input.toIntOrNull() ?: return
        if (guess !in 1..100) return
        attempts++
        when {
            guess > secret -> hint = "high"
            guess < secret -> hint = "low"
            else -> {
                hint = "correct"
                won = true
                val finalScore = (20 - attempts).coerceAtLeast(1)
                score = finalScore
                best = saveBest(settingsManager, "number_guess", finalScore)
            }
        }
    }

    fun reset() {
        secret = Random.nextInt(1, 101)
        input = ""
        attempts = 0
        hint = null
        won = false
        score = 0
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${strings.gameAttempts}: $attempts",
            color = appColors.textSecondary,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(20.dp))
        if (!won) {
            OutlinedTextField(
                value = input,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() } && newValue.length <= 3) input = newValue
                },
                label = { Text(text = strings.gameEnterNumber) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            CyberActionButton(
                text = strings.gameSubmitGuess,
                onClick = { submit() },
                accentColor = NeonCyan,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (hint != null) {
                Text(
                    text = when (hint) {
                        "high" -> strings.gameTooHigh
                        "low" -> strings.gameTooLow
                        else -> strings.gameCorrect
                    },
                    color = when (hint) {
                        "high" -> AmberGlow
                        "low" -> ElectricBlue
                        else -> CyberEmerald
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            }
        } else {
            GameFinishCard(
                title = strings.youWin,
                score = score,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 9. BD Quiz — 10 questions, Bengali + English
// ---------------------------------------------------------------------------

private data class QuizQuestion(
    val bnQ: String,
    val enQ: String,
    val bnOptions: List<String>,
    val enOptions: List<String>,
    val correct: Int,
)

private val QUIZ_QUESTIONS = listOf(
    QuizQuestion(
        "বাংলাদেশের রাজধানী কোনটি?", "What is the capital of Bangladesh?",
        listOf("ঢাকা", "চট্টগ্রাম", "খুলনা", "সিলেট"),
        listOf("Dhaka", "Chattogram", "Khulna", "Sylhet"), 0,
    ),
    QuizQuestion(
        "বাংলাদেশের মুদ্রার নাম কী?", "What is the currency of Bangladesh?",
        listOf("রুপি", "টাকা", "ডলার", "দিনার"),
        listOf("Rupee", "Taka", "Dollar", "Dinar"), 1,
    ),
    QuizQuestion(
        "বাংলাদেশের জাতীয় মাছ কোনটি?", "What is the national fish of Bangladesh?",
        listOf("রুই", "কাতলা", "ইলিশ", "পাবদা"),
        listOf("Rui", "Katla", "Hilsa", "Pabda"), 2,
    ),
    QuizQuestion(
        "বাংলাদেশের জাতীয় ফুল কোনটি?", "What is the national flower of Bangladesh?",
        listOf("গোলাপ", "শাপলা", "জবা", "গাঁদা"),
        listOf("Rose", "Water Lily (Shapla)", "Hibiscus", "Marigold"), 1,
    ),
    QuizQuestion(
        "বাংলাদেশের জাতীয় ফল কোনটি?", "What is the national fruit of Bangladesh?",
        listOf("আম", "কাঁঠাল", "কলা", "লিচু"),
        listOf("Mango", "Jackfruit", "Banana", "Litchi"), 1,
    ),
    QuizQuestion(
        "বাংলাদেশ কোন সালে স্বাধীন হয়?", "In which year did Bangladesh gain independence?",
        listOf("১৯৪৭", "১৯৫২", "১৯৭১", "১৯৭২"),
        listOf("1947", "1952", "1971", "1972"), 2,
    ),
    QuizQuestion(
        "বাংলাদেশের জাতীয় সংগীতের রচয়িতা কে?", "Who wrote the national anthem of Bangladesh?",
        listOf("কাজী নজরুল ইসলাম", "রবীন্দ্রনাথ ঠাকুর", "জসীমউদ্দীন", "সুকান্ত ভট্টাচার্য"),
        listOf("Kazi Nazrul Islam", "Rabindranath Tagore", "Jasimuddin", "Sukanta Bhattacharya"), 1,
    ),
    QuizQuestion(
        "বিশ্বের দীর্ঘতম সমুদ্র সৈকত কোনটি?", "Which is the longest sea beach in the world?",
        listOf("পতেঙ্গা", "কুয়াকাটা", "কক্সবাজার", "সেন্টমার্টিন"),
        listOf("Patenga", "Kuakata", "Cox's Bazar", "Saint Martin"), 2,
    ),
    QuizQuestion(
        "বাংলাদেশের জাতীয় পশু কোনটি?", "What is the national animal of Bangladesh?",
        listOf("হাতি", "বাঘ", "হরিণ", "বানর"),
        listOf("Elephant", "Royal Bengal Tiger", "Deer", "Monkey"), 1,
    ),
    QuizQuestion(
        "বাংলাদেশে মোট কয়টি বিভাগ আছে?", "How many divisions are there in Bangladesh?",
        listOf("৬টি", "৭টি", "৮টি", "৯টি"),
        listOf("6", "7", "8", "9"), 2,
    ),
)

@Composable
fun QuizGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    val isBn = strings.languageCode == "bn"
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("quiz")) }

    val question = QUIZ_QUESTIONS[index]

    fun next() {
        if (index >= QUIZ_QUESTIONS.size - 1) {
            best = saveBest(settingsManager, "quiz", score)
            finished = true
        } else {
            index++
            selected = -1
            answered = false
        }
    }

    fun reset() {
        index = 0
        score = 0
        selected = -1
        answered = false
        finished = false
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(8.dp))
        if (!finished) {
            Text(
                text = "${strings.gameQuestionOf} ${index + 1}/${QUIZ_QUESTIONS.size}",
                color = appColors.textSecondary,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = NeonCyan) {
                Text(
                    text = if (isBn) question.bnQ else question.enQ,
                    color = appColors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            val options = if (isBn) question.bnOptions else question.enOptions
            for (optionIndex in options.indices) {
                val isSelected = selected == optionIndex
                val isCorrectOption = optionIndex == question.correct
                val bgColor = when {
                    answered && isCorrectOption -> CyberEmerald.copy(alpha = 0.25f)
                    answered && isSelected -> CrimsonAlert.copy(alpha = 0.25f)
                    isSelected -> NeonCyan.copy(alpha = 0.18f)
                    else -> appColors.surface
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor, RoundedCornerShape(12.dp))
                        .border(1.dp, appColors.border, RoundedCornerShape(12.dp))
                        .clickable {
                            if (!answered) {
                                selected = optionIndex
                                answered = true
                                if (optionIndex == question.correct) score++
                            }
                        }
                        .padding(14.dp),
                ) {
                    Text(
                        text = options[optionIndex],
                        color = appColors.textPrimary,
                        fontSize = 15.sp,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (answered) {
                Text(
                    text = if (selected == question.correct) strings.gameCorrect else strings.youLose,
                    color = if (selected == question.correct) CyberEmerald else CrimsonAlert,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
                CyberActionButton(
                    text = strings.gameNextQuestion,
                    onClick = { next() },
                    accentColor = NeonCyan,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            GameFinishCard(
                title = strings.gameYourScore,
                score = score,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 10. 2048-lite Number Merge — 4x4 grid
// ---------------------------------------------------------------------------

/** Slides one row left, merging equal neighbours. Returns merged row + gained score. */
fun slideAndMergeRow(row: List<Int>): Pair<List<Int>, Int> {
    val tiles = row.filter { it != 0 }
    val merged = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < tiles.size) {
        if (i + 1 < tiles.size && tiles[i] == tiles[i + 1]) {
            merged.add(tiles[i] * 2)
            gained += tiles[i] * 2
            i += 2
        } else {
            merged.add(tiles[i])
            i++
        }
    }
    while (merged.size < 4) merged.add(0)
    return merged to gained
}

private fun reverseRows(board: List<Int>): List<Int> {
    val out = MutableList(16) { 0 }
    for (row in 0 until 4) {
        for (col in 0 until 4) out[row * 4 + col] = board[row * 4 + (3 - col)]
    }
    return out
}

private fun transpose(board: List<Int>): List<Int> {
    val out = MutableList(16) { 0 }
    for (row in 0 until 4) {
        for (col in 0 until 4) out[col * 4 + row] = board[row * 4 + col]
    }
    return out
}

private fun moveLeft(board: List<Int>): Pair<List<Int>, Int> {
    var gained = 0
    val out = MutableList(16) { 0 }
    for (row in 0 until 4) {
        val (mergedRow, rowGained) = slideAndMergeRow(board.subList(row * 4, row * 4 + 4))
        gained += rowGained
        for (col in 0 until 4) out[row * 4 + col] = mergedRow[col]
    }
    return out to gained
}

private fun applyMove(board: List<Int>, direction: String): Pair<List<Int>, Int> {
    return when (direction) {
        "left" -> moveLeft(board)
        "right" -> {
            val (moved, gained) = moveLeft(reverseRows(board))
            reverseRows(moved) to gained
        }
        "up" -> {
            val (moved, gained) = moveLeft(transpose(board))
            transpose(moved) to gained
        }
        "down" -> {
            val (moved, gained) = moveLeft(reverseRows(transpose(board)))
            transpose(reverseRows(moved)) to gained
        }
        else -> board to 0
    }
}

private fun spawnTile(board: MutableList<Int>) {
    val empty = board.indices.filter { board[it] == 0 }
    if (empty.isEmpty()) return
    board[empty.random()] = if (Random.nextInt(10) < 9) 2 else 4
}

private fun newMergeBoard(): List<Int> {
    val board = MutableList(16) { 0 }
    spawnTile(board)
    spawnTile(board)
    return board
}

private fun canMove(board: List<Int>): Boolean {
    if (board.any { it == 0 }) return true
    for (row in 0 until 4) {
        for (col in 0 until 4) {
            val value = board[row * 4 + col]
            if (col < 3 && board[row * 4 + col + 1] == value) return true
            if (row < 3 && board[(row + 1) * 4 + col] == value) return true
        }
    }
    return false
}

private fun tileColor(value: Int): Color = when (value) {
    2 -> ElectricBlue
    4 -> NeonCyan
    8 -> CyberEmerald
    16 -> AmberGlow
    32 -> Color(0xFFF7941D)
    64 -> CrimsonAlert
    128 -> Color(0xFFE2136E)
    256 -> Color(0xFF9C27B0)
    512 -> Color(0xFF673AB7)
    1024 -> Color(0xFF00B386)
    2048 -> Color(0xFFFFD700)
    else -> Color.Transparent
}

@Composable
fun MergeGame(
    settingsManager: SettingsManager,
    onWatchRewardedAd: () -> Unit,
    isRewardedAdBusy: Boolean,
) {
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current
    var board by remember { mutableStateOf(newMergeBoard()) }
    var score by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(settingsManager.getBestScore("merge")) }

    fun move(direction: String) {
        if (over) return
        val (moved, gained) = applyMove(board, direction)
        if (moved == board) return
        val next = moved.toMutableList()
        spawnTile(next)
        board = next
        score += gained
        if (!canMove(board)) {
            over = true
            best = saveBest(settingsManager, "merge", score)
        }
    }

    fun reset() {
        board = newMergeBoard()
        score = 0
        over = false
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameScoreRow(score = score, best = best)
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .background(appColors.surface, RoundedCornerShape(12.dp))
                .border(1.dp, appColors.border, RoundedCornerShape(12.dp))
                .padding(6.dp),
        ) {
            for (row in 0 until 4) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp),
                ) {
                    for (col in 0 until 4) {
                        val value = board[row * 4 + col]
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (value == 0) appColors.background else tileColor(value).copy(alpha = 0.85f),
                                    RoundedCornerShape(10.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (value != 0) {
                                Text(
                                    text = "$value",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (value >= 1000) 18.sp else 24.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (!over) {
            DirectionPad(
                onUp = { move("up") },
                onDown = { move("down") },
                onLeft = { move("left") },
                onRight = { move("right") },
            )
            Spacer(modifier = Modifier.height(12.dp))
            CyberActionButton(
                text = strings.gameNewGame,
                onClick = { reset() },
                accentColor = NeonCyan,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            GameFinishCard(
                title = strings.gameOver,
                score = score,
                best = best,
                onPlayAgain = { reset() },
                onWatchRewardedAd = onWatchRewardedAd,
                isRewardedAdBusy = isRewardedAdBusy,
                playAgainText = strings.gameNewGame,
            )
        }
    }
}
