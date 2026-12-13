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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.models.DhikrCategory
import com.example.data.models.DhikrEntity
import com.example.ui.components.GoldDivider
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.dhikrTextStyle
import com.example.utils.HijriDateUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhkarDetailScreen(
    category: DhikrCategory,
    items: List<DhikrEntity>,
    onBack: () -> Unit,
    onToggleFavorite: (DhikrEntity) -> Unit,
    onCountTap: (DhikrEntity) -> Unit,
    onResetItemToday: (DhikrEntity) -> Unit,
    onStartInTasbih: (DhikrEntity) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val fontScale = LocalFontScale.current
    val today = HijriDateUtils.todayDateKey()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = category.titleAr,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = category.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("adhkar_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        IslamicGeometricBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(items, key = { _, item -> item.id }) { index, dhikr ->
                        val todayCount = if (dhikr.lastCompletedDate == today) dhikr.completedTodayCount else 0
                        val isCompleted = todayCount >= dhikr.targetCount
                        val progress = (todayCount.toFloat() / dhikr.targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                        LuxuryCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dhikr_card_${dhikr.id}"),
                            borderColor = if (isCompleted) {
                                SuccessGreen.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                            }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Header row: Title, Completion badge, Favorite
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (isCompleted) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "مكتمل",
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Text(
                                            text = dhikr.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (todayCount > 0) {
                                            IconButton(onClick = { onResetItemToday(dhikr) }) {
                                                Icon(
                                                    imageVector = Icons.Filled.Refresh,
                                                    contentDescription = "إعادة تعيين عداد اليوم",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onToggleFavorite(dhikr) },
                                            modifier = Modifier.testTag("fav_button_${dhikr.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (dhikr.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                contentDescription = if (dhikr.isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                                                tint = if (dhikr.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Full Arabic Dhikr text
                                Text(
                                    text = dhikr.arabicText,
                                    style = dhikrTextStyle(fontScale),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                GoldDivider(modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))

                                // Source and grading
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = dhikr.authenticityGrade,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "المصدر: ${dhikr.source}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (dhikr.virtue.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "الفضل: ${dhikr.virtue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Repeat progress
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "التكرار: $todayCount / ${dhikr.targetCount}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isCompleted) SuccessGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (index < items.lastIndex) {
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    listState.animateScrollToItem(index + 1)
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("الذكر التالي")
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (isCompleted) SuccessGreen else MaterialTheme.colorScheme.primary,
                                    strokeCap = StrokeCap.Round
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Action buttons: Count tap + Start Tasbih
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { onCountTap(dhikr) },
                                        enabled = !isCompleted,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("dhikr_count_button_${dhikr.id}"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isCompleted) "تم الإكمال" else "تسجيل تكرار (+١)")
                                    }

                                    OutlinedButton(
                                        onClick = { onStartInTasbih(dhikr) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("dhikr_start_tasbih_${dhikr.id}"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RadioButtonChecked,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("بدء التسبيح")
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
