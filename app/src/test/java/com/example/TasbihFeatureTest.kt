package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.repository.DhikrRepository
import com.example.data.repository.SmartTasbihRepository
import com.example.data.repository.StatsRepository
import com.example.settings.SettingsDataStore
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.TasbihAdhkarTheme
import com.example.utils.FeedbackHelper
import com.example.viewmodel.DashboardUiState
import com.example.viewmodel.TasbihEvent
import com.example.viewmodel.TasbihUiState
import com.example.viewmodel.TasbihViewModel
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TasbihFeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `database seeds adhkar, reminders, and initial smart list`() = runTest {
        AppDatabase.seedIfEmpty(db)
        val adhkar = db.dhikrDao().getAllAdhkar().first()
        val reminders = db.reminderDao().getAllReminders().first()
        val smartLists = db.smartListDao().getAllSmartLists().first()

        assertTrue(adhkar.size >= 40)
        assertEquals(3, reminders.size)
        assertEquals(1, smartLists.size)
        assertEquals(4, smartLists.first().orderedItems.size)
    }

    @Test
    fun `stats repository increments and decrements today totals accurately`() = runTest {
        val statsRepo = StatsRepository(db.dailyStatDao())
        statsRepo.incrementToday(isIstighfar = true, dailyGoalTarget = 100)
        statsRepo.incrementToday(isIstighfar = false, dailyGoalTarget = 100)
        statsRepo.incrementToday(isIstighfar = true, dailyGoalTarget = 100, goalCompletedNow = true)

        val todayStat = statsRepo.observeTodayStat().first()!!
        assertEquals(3L, todayStat.totalTasbih)
        assertEquals(2L, todayStat.totalIstighfar)
        assertEquals(1, todayStat.completedGoals)

        statsRepo.decrementToday(isIstighfar = true)
        val afterUndo = statsRepo.observeTodayStat().first()!!
        assertEquals(2L, afterUndo.totalTasbih)
        assertEquals(1L, afterUndo.totalIstighfar)
    }

    @Test
    fun `tasbih screen renders counter and triggers tap callback`() {
        var tapCount = 0
        composeRule.setContent {
            TasbihAdhkarTheme {
                TasbihScreen(
                    state = TasbihUiState(
                        currentCount = 7,
                        targetCount = 33,
                        todayTotalTasbih = 15L
                    ),
                    smartLists = emptyList(),
                    events = emptyFlow<TasbihEvent>(),
                    onTap = { tapCount++ },
                    onUndo = {},
                    onReset = {},
                    onSelectDhikr = {},
                    onSelectTarget = {},
                    onToggleVibration = {},
                    onToggleSound = {},
                    onStartSmartList = {},
                    onExitSmartList = {},
                    onRestartSmartList = {},
                    onNavigateToSmartLists = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tasbih_tap_circle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("7").assertIsDisplayed()
        composeRule.onNodeWithTag("tasbih_tap_circle").performClick()
        assertEquals(1, tapCount)
    }

    @Test
    fun `dashboard screen displays stats and primary action`() {
        var openedTasbih = false
        composeRule.setContent {
            TasbihAdhkarTheme {
                DashboardScreen(
                    state = DashboardUiState(
                        todayTasbih = 45,
                        todayIstighfar = 20,
                        dailyGoal = 100,
                        dailyProgress = 0.45f,
                        totalAllTimeTasbih = 320,
                        encouragementTitle = "أنت على الطريق المبارك",
                        encouragementBody = "واصل الذكر"
                    ),
                    onOpenTasbih = { openedTasbih = true },
                    onOpenMorningAdhkar = {},
                    onOpenEveningAdhkar = {},
                    onOpenSmartLists = {},
                    onResumeDhikr = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("45").assertIsDisplayed()
        composeRule.onNodeWithText("20").assertIsDisplayed()
        composeRule.onNode(androidx.compose.ui.test.hasScrollToNodeAction())
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("dashboard_open_tasbih_button"))
        composeRule.onNodeWithTag("dashboard_open_tasbih_button").performClick()
        assertEquals(true, openedTasbih)
    }

    @Test
    fun `settings screen shows vibration intensity and sound style controls when enabled`() {
        var selectedIntensity: com.example.data.models.VibrationIntensity? = null
        var selectedSound: com.example.data.models.TasbihSoundOption? = null

        composeRule.setContent {
            TasbihAdhkarTheme {
                com.example.ui.screens.SettingsScreen(
                    settings = com.example.settings.UserSettings(
                        vibrationEnabled = true,
                        soundEnabled = true
                    ),
                    toastMessages = emptyFlow(),
                    onThemeModeChange = {},
                    onColorPaletteChange = {},
                    onFontScaleChange = {},
                    onVibrationChange = {},
                    onVibrationIntensityChange = { selectedIntensity = it },
                    onSoundChange = {},
                    onSoundOptionChange = { selectedSound = it },
                    onDailyGoalChange = {},
                    onUserNameChange = {},
                    onExportBackup = {},
                    onImportBackup = {},
                    onResetAllData = {},
                    onOpenReminders = {},
                    onOpenAbout = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNode(androidx.compose.ui.test.hasScrollToNodeAction())
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("vibration_intensity_strong"))
        composeRule.onNodeWithTag("vibration_intensity_strong").performClick()
        composeRule.onNode(androidx.compose.ui.test.hasScrollToNodeAction())
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("sound_option_crystal"))
        composeRule.onNodeWithTag("sound_option_crystal").performClick()

        assertEquals(com.example.data.models.VibrationIntensity.STRONG, selectedIntensity)
        assertEquals(com.example.data.models.TasbihSoundOption.CRYSTAL, selectedSound)
    }

    @Test
    fun `feedback helper handles tap and goal reached without crashing`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val helper = FeedbackHelper(context)
        helper.onTasbihTap(
            vibrationEnabled = true,
            vibrationIntensity = com.example.data.models.VibrationIntensity.STRONG,
            soundEnabled = true,
            soundOption = com.example.data.models.TasbihSoundOption.WOOD
        )
        helper.onGoalReached(
            vibrationEnabled = true,
            vibrationIntensity = com.example.data.models.VibrationIntensity.MEDIUM,
            soundEnabled = true
        )
        helper.release()
    }

    private fun assertTrue(condition: Boolean) {
        org.junit.Assert.assertTrue(condition)
    }
}
