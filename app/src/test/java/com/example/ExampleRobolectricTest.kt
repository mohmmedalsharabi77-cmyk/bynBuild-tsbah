package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.DhikrSeedData
import com.example.data.models.DhikrCategory
import com.example.utils.HijriDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches localized Arabic title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("مسبحة الاستغفار والأذكار", appName)
    }

    @Test
    fun `seed data covers all 10 dhikr categories with authentic sources`() {
        val adhkar = DhikrSeedData.getInitialAdhkar()
        val seededCategories = adhkar.map { it.categoryId }.toSet()

        DhikrCategory.entries.forEach { category ->
            assertTrue("Missing category ${category.id}", seededCategories.contains(category.id))
        }

        adhkar.forEach { dhikr ->
            assertTrue("Empty text for dhikr ${dhikr.id}", dhikr.arabicText.isNotBlank())
            assertTrue("Empty source for dhikr ${dhikr.id}", dhikr.source.isNotBlank())
            assertTrue("Invalid targetCount for dhikr ${dhikr.id}", dhikr.targetCount >= 1)
        }
    }

    @Test
    fun `hijri and gregorian date helpers return non-empty strings`() {
        val hijri = HijriDateUtils.getHijriDateAr()
        val gregorian = HijriDateUtils.getGregorianDateAr()
        val key = HijriDateUtils.todayDateKey()

        assertTrue(hijri.contains("هـ"))
        assertFalse(gregorian.isBlank())
        assertTrue(Regex("\\d{4}-\\d{2}-\\d{2}").matches(key))
    }
}
