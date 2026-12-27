package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.DailyQuotaStateEntity
import com.example.data.OlympiadPaperEntity
import com.example.data.OlympiadSubject
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.EnglishRose
import com.example.ui.theme.GkAmber
import com.example.ui.theme.MathEmerald
import com.example.ui.theme.OlympiadGold
import com.example.ui.theme.ScienceCyan
import com.example.ui.theme.SocialTeal
import java.util.Calendar

fun subjectAccentColor(code: String): Color = when (code.uppercase()) {
    "NSO" -> ScienceCyan
    "IMO" -> OlympiadGold
    "IEO" -> EnglishRose
    "NCO" -> CyberViolet
    "IGKO" -> GkAmber
    "ISSO" -> SocialTeal
    else -> OlympiadGold
}

fun subjectIcon(code: String): ImageVector = when (code.uppercase()) {
    "NSO" -> Icons.Default.Science
    "IMO" -> Icons.Default.Calculate
    "IEO" -> Icons.Default.MenuBook
    "NCO" -> Icons.Default.Computer
    "IGKO" -> Icons.Default.Public
    "ISSO" -> Icons.Default.AccountBalance
    else -> Icons.Default.EmojiEvents
}

fun hoursMinutesUntilMidnight(): String {
    val now = Calendar.getInstance()
    val hoursLeft = 23 - now.get(Calendar.HOUR_OF_DAY)
    val minutesLeft = 59 - now.get(Calendar.MINUTE)
    return "${hoursLeft}h ${minutesLeft}m"
}

@Composable
fun OlympiadHeroIllustrationBanner(
    quotaState: DailyQuotaStateEntity,
    onOpenUnlimitedPlan: () -> Unit,
    onSimulateNextDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canUnlock = quotaState.canUnlockFreePaperToday
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_quota_banner"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E1B4B),
                            Color(0xFF172554)
                        )
                    )
                )
        ) {
            // Decorative vector canvas with atomic orbitals, geometric hexagon & glowing stars
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                val w = size.width
                val h = size.height
                val centerRight = Offset(w * 0.86f, h * 0.42f)

                // Outer glowing rings
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.14f),
                    radius = h * 0.62f,
                    center = centerRight,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                    radius = h * 0.42f,
                    center = centerRight,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Geometric hexagon inside
                val radius = h * 0.26f
                val hexPath = Path().apply {
                    for (i in 0..5) {
                        val angleRad = Math.toRadians((60 * i - 30).toDouble())
                        val px = centerRight.x + (radius * kotlin.math.cos(angleRad)).toFloat()
                        val py = centerRight.y + (radius * kotlin.math.sin(angleRad)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = hexPath,
                    color = Color(0xFFF59E0B).copy(alpha = 0.22f),
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // Orbital nodes
                drawCircle(
                    color = Color(0xFFF59E0B).copy(alpha = 0.7f),
                    radius = 5.dp.toPx(),
                    center = Offset(centerRight.x - radius, centerRight.y)
                )
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.8f),
                    radius = 6.dp.toPx(),
                    center = Offset(centerRight.x + radius * 0.7f, centerRight.y - radius * 0.8f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = OlympiadGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, OlympiadGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Olympiad Badge",
                                tint = OlympiadGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "FREE PLAN • 1 PAPER / DAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ScienceCyan.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Study Streak",
                                tint = OlympiadGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${quotaState.streakDays}d Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SOF Olympiad Scholar Prep",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Master NSO, IMO, IEO, NCO, IGKO & ISSO with full mock papers, 3x Achievers Section HOTS & instant OMR evaluation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Daily 1 Free Paper Status Box
                Surface(
                    color = if (canUnlock) Color(0xFF064E3B).copy(alpha = 0.75f) else Color(0xFF451A03).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (canUnlock) MathEmerald.copy(alpha = 0.6f) else OlympiadGold.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (canUnlock) Icons.Default.CheckCircle else Icons.Default.LockClock,
                                    contentDescription = "Daily Paper Quota Status",
                                    tint = if (canUnlock) MathEmerald else OlympiadGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (canUnlock) {
                                            "Today's Free Paper Credit: 1 / 1 Available"
                                        } else {
                                            "Today's Free Paper Used (0 / 1 Left)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (canUnlock) {
                                            "Tap any locked SOF paper below to unlock & practice it free today!"
                                        } else {
                                            "Next free paper in ${hoursMinutesUntilMidnight()} • Previously unlocked papers stay free forever."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE2E8F0)
                                    )
                                }
                            }
                        }

                        if (!canUnlock) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onOpenUnlimitedPlan,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OlympiadGold,
                                        contentColor = Color(0xFF1C1300)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("banner_unlimited_plan_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Unlimited • $10/mo (Soon)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                OutlinedButton(
                                    onClick = onSimulateNextDay,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.testTag("simulate_next_day_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Simulate Next Day",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Next Day",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Coming soon Unlimited Plan teaser strip
                Surface(
                    onClick = onOpenUnlimitedPlan,
                    color = Color(0xFF1E293B).copy(alpha = 0.9f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ScienceCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("coming_soon_teaser_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(OlympiadGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Unlimited Plan",
                                    tint = OlympiadGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "COMING SOON • UNLIMITED SCHOLAR PLAN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScienceCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Unlimited Daily SOF Papers & Level-2 HOTS for $10 / month",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                        Surface(
                            color = OlympiadGold,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "$10/mo",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF1C1300),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyQuotaLimitDialog(
    requestedPaper: OlympiadPaperEntity,
    quotaState: DailyQuotaStateEntity,
    onDismiss: () -> Unit,
    onViewUnlimitedPlan: () -> Unit,
    onSimulateNextDay: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_quota_limit_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(OlympiadGold.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LockClock,
                        contentDescription = "Daily Limit Reached",
                        tint = OlympiadGold,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = OlympiadGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "1 FREE PAPER PER DAY USED (1/1)",
                        style = MaterialTheme.typography.labelSmall,
                        color = OlympiadGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Daily Free Paper Limit Reached",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You've already unlocked your 1 free SOF Olympiad paper for today" +
                        (quotaState.unlockedPaperTitleToday?.let { " (\"$it\")" } ?: "") +
                        ". You can continue practicing unlocked papers as many times as you like!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Coming soon Unlimited Plan card inside modal
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OlympiadGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "COMING SOON • UNLIMITED",
                                style = MaterialTheme.typography.labelSmall,
                                color = ScienceCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = OlympiadGold,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "$10 / month",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1C1300),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Unlock '${requestedPaper.title}' & Unlimited Daily Papers",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Unlimited SOF NSO, IMO, IEO, NCO, IGKO & ISSO papers\n• Level-2 HOTS Achievers Drills & All-India Rank Predictor\n• Next free paper resets automatically in ${hoursMinutesUntilMidnight()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onViewUnlimitedPlan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OlympiadGold,
                        contentColor = Color(0xFF1C1300)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("modal_view_unlimited_button")
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Explore $10/mo Unlimited Plan",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onSimulateNextDay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("modal_simulate_next_day_button")
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Simulate Next Day (Reset 1/1 Free Credit)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("modal_close_button")
                ) {
                    Text("Back to Unlocked Papers")
                }
            }
        }
    }
}
