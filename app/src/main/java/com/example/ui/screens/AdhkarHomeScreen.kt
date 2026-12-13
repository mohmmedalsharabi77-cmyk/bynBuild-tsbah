package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.models.DhikrCategory
import com.example.data.models.DhikrEntity
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LuxuryCard
import com.example.viewmodel.AdhkarTabFilter
import com.example.viewmodel.AdhkarUiState

@Composable
fun AdhkarHomeScreen(
    state: AdhkarUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onTabChange: (AdhkarTabFilter) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenSmartLists: () -> Unit,
    onToggleFavorite: (DhikrEntity) -> Unit,
    onStartInTasbih: (DhikrEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    IslamicGeometricBackground(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "مكتبة الأذكار والورد اليومي",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("ابحث عن ذكر أو دعاء أو مصدر...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = "بحث")
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(imageVector = Icons.Filled.Close, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adhkar_search_field")
                    )
                }

                // Category filter chips when searching
                if (state.searchQuery.isNotBlank() || state.searchCategoryFilter != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.searchCategoryFilter == null,
                                onClick = { onCategoryFilterChange(null) },
                                label = { Text("الكل") }
                            )
                            DhikrCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = state.searchCategoryFilter == cat.id,
                                    onClick = { onCategoryFilterChange(cat.id) },
                                    label = { Text(cat.titleAr) }
                                )
                            }
                        }
                    }

                    if (state.searchResults.isEmpty()) {
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "لا توجد نتائج مطابقة لبحثك",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    } else {
                        items(state.searchResults, key = { it.id }) { dhikr ->
                            CompactDhikrItemCard(
                                dhikr = dhikr,
                                onToggleFavorite = { onToggleFavorite(dhikr) },
                                onStartTasbih = { onStartInTasbih(dhikr) }
                            )
                        }
                    }
                } else {
                    // Tabs: Categories / Favorites / Recently Used
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdhkarTabFilter.entries.forEach { tab ->
                                FilterChip(
                                    selected = state.selectedTab == tab,
                                    onClick = { onTabChange(tab) },
                                    label = { Text(tab.labelAr) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("adhkar_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Smart Lists Card Banner
                    item {
                        LuxuryCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adhkar_smart_lists_banner"),
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            onClick = onOpenSmartLists
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PlaylistAddCheck,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "قوائم المسبحة الذكية (${state.smartLists.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "اختر أذكاراً مخصصة ورتب وردك اليومي بانتقال تلقائي",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null
                                )
                            }
                        }
                    }

                    when (state.selectedTab) {
                        AdhkarTabFilter.CATEGORIES -> {
                            items(state.categoriesSummary, key = { it.category.id }) { summary ->
                                LuxuryCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("category_card_${summary.category.id}"),
                                    onClick = { onOpenCategory(summary.category.id) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIcon(summary.category),
                                                    contentDescription = summary.category.titleAr,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = summary.category.titleAr,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = summary.category.subtitleAr,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text(
                                                    text = "${summary.totalItems} أذكار",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            if (summary.completedTodayItems > 0) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "مكتمل: ${summary.completedTodayItems}/${summary.totalItems}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AdhkarTabFilter.FAVORITES -> {
                            if (state.favorites.isEmpty()) {
                                item {
                                    EmptyAdhkarTabMessage(
                                        icon = Icons.Filled.FavoriteBorder,
                                        title = "قائمة المفضلة فارغة",
                                        subtitle = "اضغط على رمز القلب بجانب أي ذكر لحفظه والوصول إليه بسرعة."
                                    )
                                }
                            } else {
                                items(state.favorites, key = { it.id }) { dhikr ->
                                    CompactDhikrItemCard(
                                        dhikr = dhikr,
                                        onToggleFavorite = { onToggleFavorite(dhikr) },
                                        onStartTasbih = { onStartInTasbih(dhikr) }
                                    )
                                }
                            }
                        }

                        AdhkarTabFilter.RECENT -> {
                            if (state.recentlyUsed.isEmpty()) {
                                item {
                                    EmptyAdhkarTabMessage(
                                        icon = Icons.Filled.RadioButtonChecked,
                                        title = "لا توجد أذكار مستخدمة مؤخراً",
                                        subtitle = "ستظهر هنا آخر الأذكار التي سبّحت بها أو قرأتها."
                                    )
                                }
                            } else {
                                items(state.recentlyUsed, key = { it.id }) { dhikr ->
                                    CompactDhikrItemCard(
                                        dhikr = dhikr,
                                        onToggleFavorite = { onToggleFavorite(dhikr) },
                                        onStartTasbih = { onStartInTasbih(dhikr) }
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

@Composable
private fun CompactDhikrItemCard(
    dhikr: DhikrEntity,
    onToggleFavorite: () -> Unit,
    onStartTasbih: () -> Unit
) {
    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dhikr.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${DhikrCategory.fromId(dhikr.categoryId).titleAr} • ${dhikr.source}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (dhikr.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (dhikr.isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                        tint = if (dhikr.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dhikr.arabicText,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التكرار: ${dhikr.targetCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onStartTasbih) {
                    Text("بدء التسبيح بهذا الذكر")
                }
            }
        }
    }
}

@Composable
private fun EmptyAdhkarTabMessage(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun categoryIcon(category: DhikrCategory): ImageVector = when (category) {
    DhikrCategory.ISTIGHFAR -> Icons.Filled.Spa
    DhikrCategory.TASBIH -> Icons.Filled.RadioButtonChecked
    DhikrCategory.MORNING -> Icons.Filled.WbSunny
    DhikrCategory.EVENING -> Icons.Filled.NightsStay
    DhikrCategory.AFTER_PRAYER -> Icons.Filled.Mosque
    DhikrCategory.SLEEP -> Icons.Filled.Bedtime
    DhikrCategory.WAKE_UP -> Icons.Filled.WbTwilight
    DhikrCategory.FOOD -> Icons.Filled.Restaurant
    DhikrCategory.HOME -> Icons.Filled.Home
    DhikrCategory.TRAVEL -> Icons.Filled.FlightTakeoff
}
