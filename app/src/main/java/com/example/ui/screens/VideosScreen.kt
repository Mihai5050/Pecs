package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.data.model.VideoLesson
import com.example.data.model.VideoSceneType
import com.example.data.simulation.MarketCatalog
import com.example.ui.theme.EditorialBorder
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialErrorTint
import com.example.ui.theme.EditorialGain
import com.example.ui.theme.EditorialGainTint
import com.example.ui.theme.EditorialHighlightTint
import com.example.ui.theme.EditorialPrimaryTint
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.EditorialTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.sin

@Composable
fun VideosScreen(
    profile: UserProfile,
    onQuizCompleted: (String, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val lessons = MarketCatalog.videoLessons
    var selectedIdx by remember { mutableIntStateOf(0) }
    val lesson = lessons[selectedIdx]

    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }
    var speedMultiplier by remember { mutableFloatStateOf(1f) }
    var voiceEnabled by remember { mutableStateOf(false) }

    var currentQuestionIdx by remember(lesson.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
    var showQuizSummary by remember(lesson.id) { mutableStateOf(false) }
    var lessonAwardedThisRun by remember(lesson.id) { mutableStateOf(false) }

    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.forLanguageTag("ro-RO")
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(lesson.id) {
        progress = 0f
        isPlaying = true
    }

    LaunchedEffect(isPlaying, speedMultiplier, lesson.id) {
        val tickMs = 50L
        while (isPlaying && progress < 1f) {
            delay(tickMs)
            val delta = (tickMs / 1000f) / (lesson.durationSeconds / speedMultiplier)
            progress = (progress + delta).coerceAtMost(1f)
            if (progress >= 1f) {
                isPlaying = false
            }
        }
    }

    val activeCaption = remember(lesson.id, progress) {
        lesson.captions.firstOrNull { progress >= it.startProgress && progress <= it.endProgress }
            ?: lesson.captions.last()
    }

    LaunchedEffect(voiceEnabled, activeCaption.headline, isPlaying) {
        if (voiceEnabled && ttsReady && isPlaying) {
            tts.speak("${activeCaption.headline}. ${activeCaption.subtitle}", TextToSpeech.QUEUE_FLUSH, null, activeCaption.headline)
        } else if (!voiceEnabled || !isPlaying) {
            tts.stop()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Lecții Detaliate & Studii de Caz",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${lessons.size} module complete (inclusiv Caritas & FNI), explicații aprofundate și quiz-uri cu ${lesson.quizzes.size} întrebări.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(lessons) { idx, item ->
                        val isDone = profile.completedVideoIds.contains(item.id)
                        val isSelected = idx == selectedIdx
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedIdx = idx },
                            modifier = Modifier.testTag("video_chip_${item.id}"),
                            shape = RoundedCornerShape(6.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EditorialSurface,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = EditorialBorder,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            label = {
                                Text(
                                    text = "${idx + 1}. ${item.category}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            leadingIcon = if (isDone) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Completat",
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else EditorialGain,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null
                        )
                    }
                }
            }

            item {
                VideoStagePlayer(
                    lesson = lesson,
                    progress = progress,
                    isPlaying = isPlaying,
                    speedMultiplier = speedMultiplier,
                    voiceEnabled = voiceEnabled,
                    activeHeadline = activeCaption.headline,
                    activeSubtitle = activeCaption.subtitle,
                    onTogglePlay = {
                        if (progress >= 1f) progress = 0f
                        isPlaying = !isPlaying
                    },
                    onReplay = {
                        progress = 0f
                        isPlaying = true
                    },
                    onToggleSpeed = {
                        speedMultiplier = if (speedMultiplier == 1f) 1.5f else 1f
                    },
                    onToggleVoice = {
                        voiceEnabled = !voiceEnabled
                    },
                    onSeek = { newProgress ->
                        progress = newProgress
                    }
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = EditorialPrimaryTint
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EditorialBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "PRINCIPIU & FORMULĂ CHEIE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.keyFormula,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                DetailedLessonSectionsCard(lesson = lesson)
            }

            item {
                MultiQuestionQuizCard(
                    lesson = lesson,
                    alreadyCompleted = profile.completedVideoIds.contains(lesson.id),
                    currentQuestionIdx = currentQuestionIdx,
                    selectedAnswers = selectedAnswers,
                    showSummary = showQuizSummary,
                    onSelectOption = { optionIdx ->
                        if (!selectedAnswers.containsKey(currentQuestionIdx)) {
                            selectedAnswers[currentQuestionIdx] = optionIdx
                        }
                    },
                    onNextQuestion = {
                        if (currentQuestionIdx < lesson.quizzes.lastIndex) {
                            currentQuestionIdx += 1
                        } else {
                            showQuizSummary = true
                            val correctCount = lesson.quizzes.indices.count { qIdx ->
                                selectedAnswers[qIdx] == lesson.quizzes[qIdx].correctIndex
                            }
                            val passingCount = ceil(lesson.quizzes.size * 0.75).toInt()
                            if (correctCount >= passingCount && !lessonAwardedThisRun) {
                                lessonAwardedThisRun = true
                                onQuizCompleted(lesson.id, lesson.xpReward)
                            }
                        }
                    },
                    onRetryQuiz = {
                        selectedAnswers.clear()
                        currentQuestionIdx = 0
                        showQuizSummary = false
                        lessonAwardedThisRun = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailedLessonSectionsCard(lesson: VideoLesson) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, EditorialBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = "Material detaliat lecție",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ghid Detaliat & Exemple Reale",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            lesson.detailedSections.forEach { section ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EditorialBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = section.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = EditorialHighlightTint,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, EditorialBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = "Exemplu practic",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = section.realExample,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = EditorialGainTint,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, EditorialBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                            contentDescription = "Checklist practic",
                            tint = EditorialGain,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Checklist înainte să investești",
                            style = MaterialTheme.typography.titleMedium,
                            color = EditorialGain
                        )
                    }
                    lesson.practicalChecklist.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiQuestionQuizCard(
    lesson: VideoLesson,
    alreadyCompleted: Boolean,
    currentQuestionIdx: Int,
    selectedAnswers: Map<Int, Int>,
    showSummary: Boolean,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRetryQuiz: () -> Unit
) {
    val totalQuestions = lesson.quizzes.size
    val passingScore = ceil(totalQuestions * 0.75).toInt()
    val correctCount = lesson.quizzes.indices.count { qIdx ->
        selectedAnswers[qIdx] == lesson.quizzes[qIdx].correctIndex
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, EditorialBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Quiz Lecție ($totalQuestions întrebări • +${lesson.xpReward} XP)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (alreadyCompleted || (showSummary && correctCount >= passingScore)) {
                    Surface(
                        color = EditorialGainTint,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, EditorialGain.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "COMPLETAT",
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialGain,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (!showSummary) {
                val question = lesson.quizzes[currentQuestionIdx]
                val selectedOption = selectedAnswers[currentQuestionIdx]
                val progressRatio = (currentQuestionIdx + 1).toFloat() / totalQuestions.toFloat()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Întrebarea ${currentQuestionIdx + 1} din $totalQuestions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Scor curent: $correctCount/${selectedAnswers.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EditorialGain
                    )
                }

                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Text(
                    text = question.question,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                question.options.forEachIndexed { idx, option ->
                    val isSelected = selectedOption == idx
                    val isCorrectOption = idx == question.correctIndex
                    val showReveal = selectedOption != null
                    val bg = when {
                        !showReveal -> EditorialSurface
                        isCorrectOption -> EditorialGainTint
                        isSelected && !isCorrectOption -> EditorialErrorTint
                        else -> EditorialSurface
                    }
                    val border = when {
                        !showReveal -> EditorialBorder
                        isCorrectOption -> EditorialGain
                        isSelected && !isCorrectOption -> EditorialError
                        else -> EditorialBorder
                    }

                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable(enabled = selectedOption == null) { onSelectOption(idx) }
                            .testTag("quiz_option_$idx")
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                if (selectedOption != null) {
                    val isCorrect = selectedOption == question.correctIndex
                    Surface(
                        color = if (isCorrect) EditorialGainTint else EditorialErrorTint,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCorrect) EditorialGain.copy(alpha = 0.4f) else EditorialError.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isCorrect) "Răspuns corect!" else "Răspuns incorect — iată explicația:",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCorrect) EditorialGain else EditorialError
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = if (currentQuestionIdx < totalQuestions - 1) "Întrebarea următoare" else "Vezi Rezultatul Quiz-ului",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                val passed = correctCount >= passingScore
                Surface(
                    color = if (passed) EditorialGainTint else EditorialErrorTint,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (passed) EditorialGain.copy(alpha = 0.4f) else EditorialError.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (passed) {
                                "Felicitări! Scor: $correctCount / $totalQuestions"
                            } else {
                                "Scor: $correctCount / $totalQuestions (minim $passingScore pentru promovare)"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (passed) EditorialGain else EditorialError
                        )
                        Text(
                            text = if (passed) {
                                "Ai demonstrat că stăpânești conceptele și studiile de caz din această lecție!"
                            } else {
                                "Recitește ghidul detaliat de mai sus și reia quiz-ul pentru a debloca recompensa completă."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                lesson.quizzes.forEachIndexed { idx, q ->
                    val ans = selectedAnswers[idx]
                    val ok = ans == q.correctIndex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (ok) EditorialGain else EditorialError,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${idx + 1}. ${q.question}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onRetryQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_retry_button"),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, EditorialBorder)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reia Quiz-ul")
                }
            }
        }
    }
}

@Composable
private fun VideoStagePlayer(
    lesson: VideoLesson,
    progress: Float,
    isPlaying: Boolean,
    speedMultiplier: Float,
    voiceEnabled: Boolean,
    activeHeadline: String,
    activeSubtitle: String,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onToggleSpeed: () -> Unit,
    onToggleVoice: () -> Unit,
    onSeek: (Float) -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val elapsedSec = (progress * lesson.durationSeconds).toInt()

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, EditorialBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onTogglePlay)
                    .testTag("video_player_stage")
            ) {
                AnimatedLessonCanvas(
                    sceneType = lesson.sceneType,
                    progress = progress,
                    primary = primaryColor,
                    secondary = secondaryColor,
                    tertiary = tertiaryColor,
                    danger = errorColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 20.dp, end = 20.dp, top = 46.dp, bottom = 92.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, EditorialBorder)
                    ) {
                        Text(
                            text = "${lesson.accentHexLabel} • +${lesson.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, EditorialBorder)
                    ) {
                        Text(
                            text = "${elapsedSec}s / ${lesson.durationSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                ) {
                    HorizontalDivider(thickness = 1.dp, color = EditorialBorder)
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = activeHeadline,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = primaryColor
                        )
                        Text(
                            text = activeSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = EditorialBorder)

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Slider(
                    value = progress,
                    onValueChange = onSeek,
                    colors = SliderDefaults.colors(
                        thumbColor = primaryColor,
                        activeTrackColor = primaryColor,
                        inactiveTrackColor = EditorialBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = primaryColor,
                            shape = CircleShape,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onTogglePlay)
                                .testTag("video_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pauză video" else "Redă video",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        IconButton(
                            onClick = onReplay,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Reia de la început",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, EditorialBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onToggleSpeed)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = "Viteză redare",
                                    tint = primaryColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${speedMultiplier}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleVoice,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = if (voiceEnabled) "Dezactivează vocea" else "Activează vocea",
                                tint = if (voiceEnabled) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedLessonCanvas(
    sceneType: VideoSceneType,
    progress: Float,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    danger: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val p = progress.coerceIn(0.05f, 1f)

        when (sceneType) {
            VideoSceneType.STOCK_OWNERSHIP -> {
                val barCount = 5
                val barWidth = (w * 0.55f) / barCount
                for (i in 0 until barCount) {
                    val threshold = i / barCount.toFloat()
                    val localScale = ((p - threshold * 0.5f) * 1.8f).coerceIn(0.15f, 1f)
                    val bh = h * (0.28f + i * 0.13f) * localScale
                    drawRoundRect(
                        color = if (i % 2 == 0) primary else secondary,
                        topLeft = Offset(i * (barWidth + 10.dp.toPx()), h - bh),
                        size = Size(barWidth, bh),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
                val pieRadius = minOf(w, h) * 0.28f
                val pieCenter = Offset(w * 0.82f, h * 0.45f)
                drawCircle(color = tertiary.copy(alpha = 0.2f), radius = pieRadius, center = pieCenter)
                drawArc(
                    color = primary,
                    startAngle = -90f,
                    sweepAngle = 360f * p,
                    useCenter = true,
                    topLeft = Offset(pieCenter.x - pieRadius, pieCenter.y - pieRadius),
                    size = Size(pieRadius * 2f, pieRadius * 2f)
                )
            }

            VideoSceneType.PONZI_FRAUD_TRAP -> {
                // Realistic steady index growth vs artificial straight/parabolic Ponzi line crashing off a cliff
                val realPath = Path().apply {
                    moveTo(0f, h * 0.82f)
                    lineTo(w * p, h * (0.82f - 0.36f * p))
                }
                drawPath(realPath, color = primary, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))

                val ponziPts = listOf(0.84f, 0.68f, 0.50f, 0.32f, 0.14f, 0.92f, 0.96f)
                val ponziPath = Path()
                val maxIdx = ((ponziPts.size - 1) * p).toInt().coerceAtLeast(1)
                for (i in 0..maxIdx) {
                    val x = w * (i / (ponziPts.size - 1).toFloat())
                    val y = h * ponziPts[i]
                    if (i == 0) ponziPath.moveTo(x, y) else ponziPath.lineTo(x, y)
                }
                drawPath(ponziPath, color = danger, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
            }

            VideoSceneType.COMPOUND_INTEREST -> {
                val linearPath = Path().apply {
                    moveTo(0f, h * 0.9f)
                    lineTo(w * p, h * (0.9f - 0.3f * p))
                }
                drawPath(linearPath, color = secondary.copy(alpha = 0.55f), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))

                val expPath = Path()
                val steps = 32
                val maxStep = (steps * p).toInt().coerceAtLeast(1)
                for (i in 0..maxStep) {
                    val t = i / steps.toFloat()
                    val x = w * t
                    val y = h * (0.9f - 0.82f * (t * t))
                    if (i == 0) expPath.moveTo(x, y) else expPath.lineTo(x, y)
                }
                drawPath(expPath, color = primary, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                val tipX = w * (maxStep / steps.toFloat())
                val tipY = h * (0.9f - 0.82f * ((maxStep / steps.toFloat()) * (maxStep / steps.toFloat())))
                drawCircle(color = tertiary, radius = 6.dp.toPx(), center = Offset(tipX, tipY))
            }

            VideoSceneType.INFLATION_VS_INVESTING -> {
                // Downward purchasing power curve (cash) vs upward real growth
                val cashErosion = Path().apply {
                    moveTo(0f, h * 0.45f)
                    lineTo(w * p, h * (0.45f + 0.42f * p))
                }
                drawPath(cashErosion, color = danger, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))

                val investPath = Path().apply {
                    moveTo(0f, h * 0.45f)
                    lineTo(w * p, h * (0.45f - 0.34f * p))
                }
                drawPath(investPath, color = primary, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
            }

            VideoSceneType.DIVERSIFICATION -> {
                val labelsColors = listOf(primary, secondary, tertiary, EditorialTextSecondary)
                val colW = w / 6f
                labelsColors.forEachIndexed { idx, col ->
                    val bh = h * (0.45f + 0.12f * sin((p * 6f + idx).toDouble()).toFloat())
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(idx * (colW + 12.dp.toPx()) + 16.dp.toPx(), h - bh),
                        size = Size(colW, bh),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }

            VideoSceneType.PSYCHOLOGY_FOMO -> {
                val dcaPath = Path().apply {
                    moveTo(0f, h * 0.72f)
                    lineTo(w * p, h * (0.72f - 0.38f * p))
                }
                drawPath(dcaPath, color = primary, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))

                val fomoPath = Path()
                val pts = listOf(0.75f, 0.25f, 0.15f, 0.85f, 0.65f, 0.45f)
                val seg = ((pts.size - 1) * p).toInt().coerceAtLeast(1)
                for (i in 0..seg) {
                    val x = w * (i / (pts.size - 1).toFloat())
                    val y = h * pts[i]
                    if (i == 0) fomoPath.moveTo(x, y) else fomoPath.lineTo(x, y)
                }
                drawPath(fomoPath, color = danger, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            }

            VideoSceneType.PE_VALUATION -> {
                val tilt = sin((p * 4f).toDouble()).toFloat() * 14.dp.toPx()
                drawLine(
                    color = secondary,
                    start = Offset(w * 0.15f, h * 0.5f - tilt),
                    end = Offset(w * 0.85f, h * 0.5f + tilt),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(color = tertiary, radius = 18.dp.toPx(), center = Offset(w * 0.22f, h * 0.36f - tilt))
                drawCircle(color = primary, radius = 22.dp.toPx(), center = Offset(w * 0.78f, h * 0.36f + tilt))
                drawLine(
                    color = EditorialTextSecondary.copy(alpha = 0.6f),
                    start = Offset(w * 0.5f, h * 0.5f),
                    end = Offset(w * 0.5f, h * 0.88f),
                    strokeWidth = 4.dp.toPx()
                )
            }

            VideoSceneType.DIVIDENDS_AND_BONDS -> {
                // Growing dividend payout step bars
                val barCount = 6
                val stepW = (w - 30.dp.toPx()) / barCount
                for (i in 0 until barCount) {
                    val reveal = ((p * barCount) - i).coerceIn(0.15f, 1f)
                    val bh = h * (0.24f + i * 0.11f) * reveal
                    drawRoundRect(
                        color = if (i % 2 == 0) tertiary else primary,
                        topLeft = Offset(12.dp.toPx() + i * stepW, h - bh),
                        size = Size(stepW * 0.68f, bh),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }

            VideoSceneType.RISK_STOP_LOSS -> {
                val floorY = h * 0.75f
                drawLine(color = tertiary, start = Offset(0f, floorY), end = Offset(w, floorY), strokeWidth = 2.5.dp.toPx())
                val path = Path()
                val steps = 24
                val maxStep = (steps * p).toInt().coerceAtLeast(1)
                for (i in 0..maxStep) {
                    val t = i / steps.toFloat()
                    val x = w * t
                    val y = (h * 0.55f - h * 0.3f * t + sin((t * 10f).toDouble()).toFloat() * 16.dp.toPx())
                        .coerceAtMost(floorY - 8.dp.toPx())
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = primary, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}
