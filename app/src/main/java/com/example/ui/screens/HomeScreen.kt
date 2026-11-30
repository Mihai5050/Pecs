package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppMode
import com.example.data.model.SimulationRun
import com.example.data.model.UserProfile
import com.example.data.model.calculateInvestorRank
import com.example.data.simulation.MarketCatalog
import com.example.ui.components.InvestorAvatar
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialErrorTint
import com.example.ui.theme.EditorialGain
import com.example.ui.theme.EditorialGainTint
import com.example.ui.theme.EditorialHighlight
import com.example.ui.theme.EditorialHighlightTint
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun HomeScreen(
    profile: UserProfile,
    todayDateKey: String,
    simulationHistory: List<SimulationRun>,
    onNavigateMode: (AppMode) -> Unit,
    onClaimDailyChallenge: (String, Long, Long) -> Unit,
    onOpenProfileSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rank = calculateInvestorRank(profile.xp)
    val completedToday = if (profile.dailyChallengeDate == todayDateKey) {
        profile.completedDailyIds
    } else {
        emptyList()
    }
    val dailyChallenges = MarketCatalog.dailyChallenges()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                HeroProfileCard(
                    profile = profile,
                    rankLevel = rank.level,
                    rankTitle = rank.title,
                    rankProgress = rank.progress,
                    nextLevelXp = rank.nextLevelXp,
                    onOpenProfileSettings = onOpenProfileSettings
                )
            }

            item {
                SectionHeader(
                    title = "Provocările Zilei",
                    subtitle = "${completedToday.size}/${dailyChallenges.size} completate azi • Menține seria!"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dailyChallenges.forEach { challenge ->
                        val isDone = completedToday.contains(challenge.id)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDone) {
                                    EditorialGainTint
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDone) EditorialGain.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                                    contentDescription = challenge.title,
                                    tint = if (isDone) EditorialGain else EditorialHighlight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = challenge.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = challenge.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+${challenge.xpReward} XP  •  +${challenge.coinReward} Monede",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EditorialHighlight
                                    )
                                }
                                if (isDone) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, EditorialGain.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = "COMPLET",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EditorialGain,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = {
                                            if (challenge.targetMode == AppMode.ARENA) {
                                                onClaimDailyChallenge(challenge.id, challenge.xpReward, challenge.coinReward)
                                            }
                                            onNavigateMode(challenge.targetMode)
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("daily_challenge_${challenge.id}")
                                    ) {
                                        Text("Mergi")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Cele 3 Moduri Pecunia",
                    subtitle = "Alege cum vrei să înveți și să concurezi astăzi"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModeLaunchCard(
                        icon = Icons.Rounded.PlayCircle,
                        accent = MaterialTheme.colorScheme.primary,
                        tintBg = MaterialTheme.colorScheme.surfaceVariant,
                        badgeText = "${profile.completedVideoIds.size}/${MarketCatalog.videoLessons.size} lecții",
                        title = "1. Lecții Detaliate & Quiz-uri",
                        description = "Module aprofundate (inclusiv cazurile FNI și Caritas), animații și quiz-uri cu 4 întrebări.",
                        tag = "launch_mode_videos",
                        onClick = { onNavigateMode(AppMode.VIDEOS) }
                    )
                    ModeLaunchCard(
                        icon = Icons.AutoMirrored.Rounded.ShowChart,
                        accent = EditorialGain,
                        tintBg = EditorialGainTint,
                        badgeText = "${MarketCatalog.scenarios.size} scenarii • ${profile.simulationsCompleted} jucate",
                        title = "2. Simulări Reale & Feedback",
                        description = "Tranzacționează pe 6 scenarii reale și cote Yahoo Finance. Primești explicații pe 10+ tipuri de greșeli!",
                        tag = "launch_mode_simulator",
                        onClick = { onNavigateMode(AppMode.SIMULATOR) }
                    )
                    ModeLaunchCard(
                        icon = Icons.Rounded.EmojiEvents,
                        accent = EditorialHighlight,
                        tintBg = EditorialHighlightTint,
                        badgeText = "Liga ${profile.leagueCode}",
                        title = "3. Arenă & Clasament Prieteni",
                        description = "Concurează săptămânal cu prietenii în clasamente pe XP, randament și disciplină.",
                        tag = "launch_mode_arena",
                        onClick = { onNavigateMode(AppMode.ARENA) }
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Insigne Digitale (${profile.unlockedBadges.size}/${MarketCatalog.badges.size})",
                    subtitle = "Deblochează toate trofeele prin disciplină și consecvență"
                )
                Spacer(modifier = Modifier.height(10.dp))
                val rows = MarketCatalog.badges.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { badge ->
                                val unlocked = profile.unlockedBadges.contains(badge.id)
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (unlocked) {
                                            EditorialGainTint
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) EditorialGain.copy(alpha = 0.4f)
                                        else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = if (unlocked) Icons.Rounded.Verified else Icons.Rounded.Lock,
                                                contentDescription = badge.title,
                                                tint = if (unlocked) EditorialGain else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = badge.requirementLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (unlocked) EditorialGain else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (simulationHistory.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Ultimele Simulări",
                        subtitle = "Istoricul tău salvat în Pecunia"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        simulationHistory.take(4).forEach { run ->
                            val isPos = run.returnPercent >= 0
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = run.scenarioTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Disciplină ${run.disciplineScore}/100 • +${run.xpEarned} XP",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = if (isPos) EditorialGainTint else EditorialErrorTint,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "${if (isPos) "+" else ""}${"%.1f".format(run.returnPercent)}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPos) EditorialGain else EditorialError,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroProfileCard(
    profile: UserProfile,
    rankLevel: Int,
    rankTitle: String,
    rankProgress: Float,
    nextLevelXp: Long,
    onOpenProfileSettings: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        InvestorAvatar(avatarIndex = profile.avatarIndex, size = 50.dp)
                        Column {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Nivel $rankLevel • $rankTitle",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenProfileSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_profile_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Setări profil și cont",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${profile.xp} XP total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Următorul nivel: $nextLevelXp XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { rankProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        tint = EditorialHighlight,
                        label = "${profile.streakDays} zile serie",
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        icon = Icons.Rounded.MonetizationOn,
                        tint = EditorialHighlight,
                        label = "${profile.coins} Monede",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    tint: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ModeLaunchCard(
    icon: ImageVector,
    accent: Color,
    tintBg: Color,
    badgeText: String,
    title: String,
    description: String,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = tintBg,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = tintBg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Deschide $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
