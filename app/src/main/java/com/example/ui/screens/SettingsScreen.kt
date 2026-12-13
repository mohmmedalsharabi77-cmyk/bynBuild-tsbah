package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.models.AppColorPalette
import com.example.data.models.FontScaleOption
import com.example.data.models.TasbihSoundOption
import com.example.data.models.ThemeMode
import com.example.data.models.VibrationIntensity
import com.example.settings.UserSettings
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LuxuryCard
import kotlinx.coroutines.flow.Flow

@Composable
fun SettingsScreen(
    settings: UserSettings,
    toastMessages: Flow<String>,
    onThemeModeChange: (ThemeMode) -> Unit,
    onColorPaletteChange: (AppColorPalette) -> Unit,
    onFontScaleChange: (FontScaleOption) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onVibrationIntensityChange: (VibrationIntensity) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onSoundOptionChange: (TasbihSoundOption) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onUserNameChange: (String) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onResetAllData: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let(onExportBackup)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onImportBackup)
    }

    LaunchedEffect(toastMessages) {
        toastMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        IslamicGeometricBackground(
            modifier = Modifier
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
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "الإعدادات والتخصيص",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Theme Mode
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "المظهر (الوضع الفاتح والداكن)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemeMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = settings.themeMode == mode,
                                            onClick = { onThemeModeChange(mode) },
                                            label = { Text(mode.labelAr) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("theme_mode_${mode.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Primary Color Palette
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "اللون الأساسي للتطبيق",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AppColorPalette.entries.forEach { palette ->
                                        val isSelected = settings.colorPalette == palette
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onColorPaletteChange(palette) }
                                                .padding(8.dp)
                                                .testTag("palette_${palette.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(palette.primaryHex))
                                                    .border(
                                                        width = if (isSelected) 3.dp else 1.dp,
                                                        color = if (isSelected) Color(palette.secondaryHex) else Color.Transparent,
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = palette.labelAr,
                                                        tint = Color.White
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = palette.labelAr,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Font Size Scale
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "حجم الخط",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FontScaleOption.entries.forEach { option ->
                                        FilterChip(
                                            selected = settings.fontScale == option,
                                            onClick = { onFontScaleChange(option) },
                                            label = { Text(option.labelAr) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Vibration & Sound toggles
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "الاهتزاز عند التسبيح",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "اهتزاز لطيف مع كل ضغطة وعند إتمام الهدف",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.vibrationEnabled,
                                        onCheckedChange = onVibrationChange,
                                        modifier = Modifier.testTag("settings_vibration_switch")
                                    )
                                }
                                AnimatedVisibility(visible = settings.vibrationEnabled) {
                                    Column(modifier = Modifier.padding(top = 8.dp)) {
                                        Text(
                                            text = "شدة الاهتزاز",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            VibrationIntensity.entries.forEach { level ->
                                                FilterChip(
                                                    selected = settings.vibrationIntensity == level,
                                                    onClick = { onVibrationIntensityChange(level) },
                                                    label = { Text(level.labelAr) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("vibration_intensity_${level.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "صوت المسبحة",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "نغمة هادئة عند التسبيح وإتمام الهدف",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.soundEnabled,
                                        onCheckedChange = onSoundChange,
                                        modifier = Modifier.testTag("settings_sound_switch")
                                    )
                                }
                                AnimatedVisibility(visible = settings.soundEnabled) {
                                    Column(modifier = Modifier.padding(top = 8.dp)) {
                                        Text(
                                            text = "نوع صوت التسبيح",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            TasbihSoundOption.entries.forEach { soundOpt ->
                                                FilterChip(
                                                    selected = settings.soundOption == soundOpt,
                                                    onClick = { onSoundOptionChange(soundOpt) },
                                                    label = { Text(soundOpt.labelAr) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("sound_option_${soundOpt.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Daily Goal & User Name & Reminders
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                SettingsActionRow(
                                    icon = Icons.Filled.TrackChanges,
                                    title = "تحديد الهدف اليومي",
                                    subtitle = "الهدف الحالي: ${settings.dailyGoal} ذكراً يومياً",
                                    onClick = { showGoalDialog = true },
                                    testTag = "settings_daily_goal"
                                )
                                SettingsActionRow(
                                    icon = Icons.Filled.Person,
                                    title = "الاسم الشخصي للترحيب",
                                    subtitle = if (settings.userName.isBlank()) "غير محدد" else settings.userName,
                                    onClick = { showNameDialog = true }
                                )
                                SettingsActionRow(
                                    icon = Icons.Filled.NotificationsActive,
                                    title = "نظام التذكيرات اليومية",
                                    subtitle = "أذكار الصباح والمساء وورد الاستغفار والنغمة",
                                    onClick = onOpenReminders,
                                    testTag = "settings_open_reminders"
                                )
                            }
                        }
                    }

                    // Backup, Restore & Reset
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                SettingsActionRow(
                                    icon = Icons.Filled.Backup,
                                    title = "نسخ احتياطي للبيانات",
                                    subtitle = "حفظ الإحصائيات والمفضلة والقوائم في ملف JSON",
                                    onClick = { exportLauncher.launch("tasbih_adhkar_backup.json") },
                                    testTag = "settings_export_backup"
                                )
                                SettingsActionRow(
                                    icon = Icons.Filled.Restore,
                                    title = "استعادة من نسخة احتياطية",
                                    subtitle = "استرجاع بياناتك من ملف سابق",
                                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                    testTag = "settings_import_backup"
                                )
                                SettingsActionRow(
                                    icon = Icons.Filled.DeleteForever,
                                    title = "إعادة ضبط البيانات",
                                    subtitle = "مسح الإحصائيات والعدادات والبدء من جديد",
                                    tint = MaterialTheme.colorScheme.error,
                                    onClick = { showResetConfirmDialog = true },
                                    testTag = "settings_reset_all"
                                )
                            }
                        }
                    }

                    // About Page
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                SettingsActionRow(
                                    icon = Icons.Filled.Info,
                                    title = "حول التطبيق",
                                    subtitle = "مسبحة الاستغفار والأذكار • الإصدار ١.٠",
                                    onClick = onOpenAbout,
                                    testTag = "settings_open_about"
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showGoalDialog) {
        var goalText by remember { mutableStateOf(settings.dailyGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("الهدف اليومي") },
            text = {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter { c -> c.isDigit() } },
                    label = { Text("عدد التسبيحات اليومي") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val value = goalText.toIntOrNull()
                    if (value != null && value >= 10) {
                        onDailyGoalChange(value)
                        showGoalDialog = false
                    }
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showNameDialog) {
        var nameText by remember { mutableStateOf(settings.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("الاسم الشخصي") },
            text = {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("اسمك للترحيب في الرئيسية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUserNameChange(nameText)
                    showNameDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("تأكيد إعادة الضبط") },
            text = { Text("سيتم حذف جميع الإحصائيات والعدادات والقوائم الشخصية نهائياً. هل أنت متأكد؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("نعم، إعادة الضبط")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
