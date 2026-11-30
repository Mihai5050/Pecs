package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyLeaderboardEntry
import com.example.ui.components.InvestorAvatar
import com.example.ui.theme.EditorialGain
import com.example.ui.theme.EditorialHighlight
import com.example.ui.theme.EditorialHighlightTint
import com.example.ui.theme.EditorialPrimaryTint
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.UiState

@Composable
fun ArenaScreen(
    profile: UserProfile,
    currentWeekKey: String,
    leaderboardState: UiState<List<WeeklyLeaderboardEntry>>,
    onUpdateLeagueCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var scopeTab by remember { mutableIntStateOf(0) } // 0 = Friend League, 1 = Global Weekly
    var leagueDraft by remember(profile.leagueCode) { mutableStateOf(profile.leagueCode) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arena_duel),
                        contentDescription = "Arena săptămânală Pecunia",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x88141514))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "SĂPTĂMÂNA $currentWeekKey • LIGA PECUNIA",
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialHighlightTint
                        )
                        Text(
                            text = "Clasament Săptămânal cu Prietenii",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                    }
                }
            }

            // Creative idea: Private Friend/Class League Code + Challenge Share
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = "Ligă prieteni",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "Liga Ta de Prieteni",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Folosește același cod cu prietenii tăi pentru a concura în clasamentul vostru privat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = leagueDraft,
                                onValueChange = { input ->
                                    leagueDraft = input.uppercase().filter { it.isLetterOrDigit() }.take(12)
                                },
                                label = { Text("Cod Ligă") },
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("league_code_input")
                            )
                            Button(
                                onClick = {
                                    if (leagueDraft.isNotBlank()) {
                                        onUpdateLeagueCode(leagueDraft)
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_league_button")
                            ) {
                                Text("Intră")
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                val shareText = "Hai în liga mea ${profile.leagueCode} pe Pecunia! Învățăm investițiile pe date reale și concurăm pe XP săptămâna $currentWeekKey!"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Provoacă un prieten"))
                            },
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("invite_friend_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Distribuie cod ligă", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Provoacă un prieten (Cod: ${profile.leagueCode})")
                        }
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val segColors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveContainerColor = MaterialTheme.colorScheme.surface,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveBorderColor = MaterialTheme.colorScheme.outline
                    )
                    SegmentedButton(
                        selected = scopeTab == 0,
                        onClick = { scopeTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2, baseShape = RoundedCornerShape(6.dp)),
                        colors = segColors,
                        modifier = Modifier.testTag("arena_tab_friends")
                    ) {
                        Text("Liga ${profile.leagueCode}")
                    }
                    SegmentedButton(
                        selected = scopeTab == 1,
                        onClick = { scopeTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2, baseShape = RoundedCornerShape(6.dp)),
                        colors = segColors,
                        modifier = Modifier.testTag("arena_tab_global")
                    ) {
                        Text("Global Săptămânal")
                    }
                }
            }

            when (leaderboardState) {
                UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = leaderboardState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val entries = if (scopeTab == 0) {
                        leaderboardState.data.filter { it.leagueCode.equals(profile.leagueCode, ignoreCase = true) }
                    } else {
                        leaderboardState.data
                    }

                    if (entries.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = EditorialHighlight,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Niciun jucător încă în această ligă săptămâna aceasta.",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Invită prietenii folosind codul ${profile.leagueCode}!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(entries, key = { _, item -> item.userId }) { index, entry ->
                            val isMe = entry.userId == profile.userId
                            val rankPos = index + 1
                            val medalColor = when (rankPos) {
                                1 -> EditorialHighlight
                                2 -> MaterialTheme.colorScheme.primary
                                3 -> EditorialGain
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMe) {
                                        EditorialPrimaryTint
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "#$rankPos",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = medalColor,
                                        modifier = Modifier.width(34.dp)
                                    )
                                    InvestorAvatar(avatarIndex = entry.avatarIndex, size = 42.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isMe) "${entry.displayName} (Tu)" else entry.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Liga ${entry.leagueCode} • Randament ${if (entry.bestReturnPercent >= 0) "+" else ""}${"%.1f".format(entry.bestReturnPercent)}% • Disc. ${entry.disciplineScore}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = EditorialHighlightTint,
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, EditorialHighlight.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = "${entry.weeklyXp} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EditorialHighlight,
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
