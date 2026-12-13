package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.models.DhikrEntity
import com.example.data.models.SmartListWithItems
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LuxuryCard
import com.example.ui.components.TasbihBeadsRing
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.dhikrTextStyle
import com.example.viewmodel.TasbihEvent
import com.example.viewmodel.TasbihUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    state: TasbihUiState,
    smartLists: List<SmartListWithItems>,
    events: Flow<TasbihEvent>,
    onTap: () -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onSelectDhikr: (DhikrEntity) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onToggleVibration: () -> Unit,
    onToggleSound: () -> Unit,
    onStartSmartList: (Long) -> Unit,
    onExitSmartList: () -> Unit,
    onRestartSmartList: () -> Unit,
    onNavigateToSmartLists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontScale = LocalFontScale.current
    var tapAnimTrigger by remember { mutableIntStateOf(0) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showDhikrPickerSheet by remember { mutableStateOf(false) }
    var celebrationText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(events) {
        events.collect { event ->
            celebrationText = when (event) {
                is TasbihEvent.GoalCompleted -> "تقبل الله! أتممت ${event.target} من ${event.dhikrTitle}"
                is TasbihEvent.SmartItemAdvanced -> "تم الانتقال تلقائياً للذكر التالي في القائمة"
                is TasbihEvent.SmartListCompleted -> "ما شاء الله! أتممت قائمة «${event.listName}» (الدورة ${event.cycles})"
            }
        }
    }

    LaunchedEffect(celebrationText) {
        if (celebrationText != null) {
            delay(3200L)
            celebrationText = null
        }
    }

    IslamicGeometricBackground(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top quick status & Smart Mode bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "اليوم: ${state.todayTotalTasbih}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(
                            onClick = onToggleVibration,
                            modifier = Modifier.testTag("tasbih_vibration_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = if (state.vibrationEnabled) "إيقاف الاهتزاز" else "تشغيل الاهتزاز",
                                tint = if (state.vibrationEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                }
                            )
                        }
                        FilledTonalIconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("tasbih_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (state.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (state.soundEnabled) "إيقاف الصوت" else "تشغيل الصوت",
                                tint = if (state.soundEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                }
                            )
                        }
                    }
                }

                // Smart list active progress bar
                if (state.isSmartMode && state.smartList != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlaylistPlay,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${state.smartList.list.name} (${state.smartItemIndex + 1}/${state.smartList.orderedItems.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row {
                                    TextButton(onClick = onRestartSmartList) {
                                        Text("إعادة")
                                    }
                                    IconButton(onClick = onExitSmartList) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "الخروج من القائمة الذكية"
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { state.smartListProgressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "نسبة إنجاز القائمة: ${(state.smartListProgressFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Current Dhikr Display Card above counter
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showDhikrPickerSheet = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.activeDhikr?.title ?: "اذكر الله",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.activeDhikr?.arabicText ?: "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
                            style = dhikrTextStyle(fontScale),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("tasbih_current_dhikr_text")
                        )
                    }
                }

                // Celebration Toast/Banner
                AnimatedVisibility(
                    visible = celebrationText != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = celebrationText.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main 3D-feel Tasbih Circle & Counter
                TasbihBeadsRing(
                    count = state.currentCount,
                    target = state.targetCount,
                    tapTrigger = tapAnimTrigger,
                    onTap = {
                        tapAnimTrigger++
                        onTap()
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Target selector chips (33, 100, 500, 1000, Custom)
                if (!state.isSmartMode) {
                    val presetTargets = listOf(33, 100, 500, 1000)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        presetTargets.forEach { preset ->
                            FilterChip(
                                selected = state.targetCount == preset,
                                onClick = { onSelectTarget(preset) },
                                label = { Text("$preset") },
                                modifier = Modifier.testTag("target_chip_$preset")
                            )
                        }
                        val isCustom = state.targetCount !in presetTargets
                        FilterChip(
                            selected = isCustom,
                            onClick = { showCustomTargetDialog = true },
                            label = {
                                Text(if (isCustom) "مخصص (${state.targetCount})" else "مخصص")
                            },
                            modifier = Modifier.testTag("target_chip_custom")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Controls: Undo, Change Dhikr, Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onUndo,
                        enabled = state.canUndo,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tasbih_undo_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تراجع")
                    }

                    Button(
                        onClick = { showDhikrPickerSheet = true },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("tasbih_change_dhikr_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تغيير الذكر")
                    }

                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        enabled = state.currentCount > 0 || state.isSmartMode,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tasbih_reset_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تصفير")
                    }
                }
            }
        }
    }

    // Reset Confirmation Dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("تأكيد إعادة التصفير") },
            text = { Text("هل تريد تصفير العداد الحالي والبدء من الصفر؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onReset()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("نعم، تصفير")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Custom Target Dialog
    if (showCustomTargetDialog) {
        var customInput by remember { mutableStateOf(state.targetCount.toString()) }
        var inputError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("تحديد هدف مخصص") },
            text = {
                Column {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = {
                            customInput = it.filter { ch -> ch.isDigit() }
                            inputError = false
                        },
                        label = { Text("العدد المطلوب") },
                        singleLine = true,
                        isError = inputError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (inputError) {
                        Text(
                            text = "أدخل عدداً صحيحاً أكبر من الصفر",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = customInput.toIntOrNull()
                    if (parsed != null && parsed in 1..100000) {
                        onSelectTarget(parsed)
                        showCustomTargetDialog = false
                    } else {
                        inputError = true
                    }
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Change Dhikr / Smart Lists Modal Bottom Sheet
    if (showDhikrPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDhikrPickerSheet = false }
        ) {
            var sheetTab by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Smart Lists
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = sheetTab == 0,
                        onClick = { sheetTab = 0 },
                        label = { Text("الأذكار السريعة") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = sheetTab == 1,
                        onClick = { sheetTab = 1 },
                        label = { Text("قوائم المسبحة الذكية") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (sheetTab == 0) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(state.allAdhkar, key = { it.id }) { dhikr ->
                            LuxuryCard(
                                onClick = {
                                    onSelectDhikr(dhikr)
                                    showDhikrPickerSheet = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dhikr.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = dhikr.arabicText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "${dhikr.targetCount}×",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(smartLists, key = { it.list.id }) { sw ->
                            LuxuryCard(
                                onClick = {
                                    onStartSmartList(sw.list.id)
                                    showDhikrPickerSheet = false
                                }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = sw.list.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (sw.list.description.isNotBlank()) {
                                        Text(
                                            text = sw.list.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "عدد الأذكار: ${sw.orderedItems.size} • الإنجاز: ${(sw.progressFraction * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = {
                                    showDhikrPickerSheet = false
                                    onNavigateToSmartLists()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("إدارة وإنشاء قوائم جديدة")
                            }
                        }
                    }
                }
            }
        }
    }
}
