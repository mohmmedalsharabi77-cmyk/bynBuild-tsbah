package com.example.data.models

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlinx.serialization.Serializable

enum class DhikrCategory(
    val id: String,
    val titleAr: String,
    val subtitleAr: String
) {
    ISTIGHFAR("istighfar", "الاستغفار", "أذكار التوبة وطلب المغفرة"),
    TASBIH("tasbih", "التسبيح والتحميد والتكبير", "الباقيات الصالحات والأذكار المطلقة"),
    MORNING("morning", "أذكار الصباح", "حصن المسلم في أول النهار"),
    EVENING("evening", "أذكار المساء", "حصن المسلم عند المساء"),
    AFTER_PRAYER("after_prayer", "أذكار بعد الصلاة", "الأذكار المسنونة دبر كل صلاة"),
    SLEEP("sleep", "أذكار النوم", "الأذكار المشروعة عند النوم"),
    WAKE_UP("wake_up", "أذكار الاستيقاظ", "ذكر الله عند الاستيقاظ من النوم"),
    FOOD("food", "أذكار الطعام", "آداب وأذكار الأكل والشرب"),
    HOME("home", "أذكار المنزل", "دخول المنزل والخروج منه"),
    TRAVEL("travel", "أذكار السفر", "دعاء الركوب والسفر والعودة");

    companion object {
        fun fromId(id: String): DhikrCategory =
            entries.firstOrNull { it.id == id } ?: ISTIGHFAR
    }
}

@Entity(tableName = "adhkar")
@Serializable
data class DhikrEntity(
    @PrimaryKey val id: Int,
    val categoryId: String,
    val title: String,
    val arabicText: String,
    val targetCount: Int,
    val source: String,
    val authenticityGrade: String,
    val virtue: String = "",
    val isFavorite: Boolean = false,
    val isIstighfar: Boolean = false,
    val completedTodayCount: Int = 0,
    val lastCompletedDate: String = "",
    val totalCountAllTime: Long = 0L,
    val lastUsedAt: Long = 0L,
    val sortOrder: Int = 0
)

@Entity(tableName = "daily_stats")
@Serializable
data class DailyStatEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val totalTasbih: Long = 0L,
    val totalIstighfar: Long = 0L,
    val completedGoals: Int = 0,
    val dailyGoalTarget: Int = 100
)

@Entity(tableName = "smart_lists")
@Serializable
data class SmartListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val currentItemIndex: Int = 0,
    val currentItemProgress: Int = 0,
    val completedCycles: Int = 0
)

@Entity(
    tableName = "smart_list_items",
    foreignKeys = [
        ForeignKey(
            entity = SmartListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["listId"])]
)
@Serializable
data class SmartListItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val listId: Long,
    val dhikrId: Int,
    val dhikrTextSnapshot: String,
    val targetCount: Int,
    val completedCount: Int = 0,
    val sortOrder: Int = 0
)

data class SmartListWithItems(
    @Embedded val list: SmartListEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "listId"
    )
    val items: List<SmartListItemEntity>
) {
    val orderedItems: List<SmartListItemEntity>
        get() = items.sortedBy { it.sortOrder }

    val totalTarget: Int
        get() = items.sumOf { it.targetCount }.coerceAtLeast(1)

    val totalCompleted: Int
        get() = items.sumOf { it.completedCount.coerceAtMost(it.targetCount) }

    val progressFraction: Float
        get() = if (items.isEmpty()) 0f else (totalCompleted.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
}

@Entity(tableName = "reminders")
@Serializable
data class ReminderEntity(
    @PrimaryKey val id: String, // "morning", "evening", "istighfar"
    val title: String,
    val message: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = false,
    val soundUri: String = "" // Empty means system default notification sound
)

enum class ThemeMode(val id: String, val labelAr: String) {
    SYSTEM("system", "تلقائي (حسب النظام)"),
    LIGHT("light", "الوضع الفاتح"),
    DARK("dark", "الوضع الداكن");

    companion object {
        fun fromId(id: String): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class AppColorPalette(
    val id: String,
    val labelAr: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    EMERALD("emerald", "الأخضر الزمردي", 0xFF0E4D3B, 0xFFC89D3C),
    ROYAL_SAPPHIRE("sapphire", "الأزرق الملكي", 0xFF163A5F, 0xFFD4AF37),
    MADINAH_TEAL("teal", "الأخضر المكي", 0xFF0D5C5B, 0xFFD2A44D),
    DESERT_BRONZE("bronze", "البرونزي الدافئ", 0xFF5D3A24, 0xFFC89D3C);

    companion object {
        fun fromId(id: String): AppColorPalette = entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

enum class FontScaleOption(val id: String, val labelAr: String, val scale: Float) {
    SMALL("small", "صغير", 0.9f),
    MEDIUM("medium", "متوسط", 1.0f),
    LARGE("large", "كبير", 1.15f),
    EXTRA_LARGE("xlarge", "كبير جداً", 1.3f);

    companion object {
        fun fromId(id: String): FontScaleOption = entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

enum class TasbihSoundOption(val id: String, val labelAr: String) {
    WOOD("wood", "خرز خشبي"),
    CRYSTAL("crystal", "نغمة بلورية"),
    SOFT("soft", "نقرة هادئة");

    companion object {
        fun fromId(id: String): TasbihSoundOption = entries.firstOrNull { it.id == id } ?: WOOD
    }
}

enum class VibrationIntensity(
    val id: String,
    val labelAr: String,
    val durationMs: Long,
    val amplitude: Int,
    val primitiveScale: Float
) {
    LIGHT("light", "خفيف", 14L, 70, 0.35f),
    MEDIUM("medium", "متوسط", 26L, 150, 0.68f),
    STRONG("strong", "قوي", 44L, 245, 1.0f);

    companion object {
        fun fromId(id: String): VibrationIntensity = entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long,
    val dailyStats: List<DailyStatEntity>,
    val favoriteDhikrIds: List<Int>,
    val dhikrTotalCounts: Map<Int, Long>,
    val smartLists: List<BackupSmartList>,
    val reminders: List<ReminderEntity>,
    val dailyGoal: Int,
    val currentTasbihDhikrId: Int,
    val currentTasbihCount: Int,
    val currentTasbihTarget: Int
)

@Serializable
data class BackupSmartList(
    val name: String,
    val description: String,
    val currentItemIndex: Int,
    val completedCycles: Int,
    val items: List<BackupSmartListItem>
)

@Serializable
data class BackupSmartListItem(
    val dhikrId: Int,
    val dhikrTextSnapshot: String,
    val targetCount: Int,
    val completedCount: Int,
    val sortOrder: Int
)
