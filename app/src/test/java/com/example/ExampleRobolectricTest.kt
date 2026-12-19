package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.catalog.HadithCatalog
import com.example.domain.model.MemorizationMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `catalog exposes famous books, bundle offers, ready plans, ready collections, and whatsapp link`() {
        assertTrue(HadithCatalog.famousBooks.size >= 10)
        assertTrue(HadithCatalog.famousBooks.all { it.coverImageUrl.startsWith("https://") })
        assertTrue(HadithCatalog.famousBooks.all { it.noorBookUrl.contains("noor-book.com") })
        assertTrue(HadithCatalog.bundleOffers.size >= 5)
        assertTrue(HadithCatalog.buildBundleWhatsAppUrl("الكتب الستة").contains("201208969671"))
        assertTrue(HadithCatalog.readyPlans.size >= 5)
        assertTrue(HadithCatalog.readyCollections.size >= 5)
        assertTrue(HadithCatalog.buildWhatsAppOrderUrl("الأربعون النووية").contains("201208969671"))
        assertTrue(MemorizationMode.entries.contains(MemorizationMode.WORD_BY_WORD))
        assertEquals(4, MemorizationMode.entries.size)
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.sullam.alhafezahadeeth", context.packageName)
    }

    @Test
    fun `parseCustomHadithsJson supports fenced object array and single object`() {
        val fenced = """
            ```json
            {
              "collectionName": "أحاديث التوبة",
              "hadiths": [
                {
                  "title": "التوبة النصوح",
                  "narratorIntro": "عن أبي هريرة",
                  "textDisplay": "إِنِّي لَأَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ فِي اليَوْمِ أَكْثَرَ مِنْ سَبْعِينَ مَرَّةً",
                  "takhrij": "رواه البخاري",
                  "sourceName": "صحيح البخاري"
                }
              ]
            }
            ```
        """.trimIndent()
        val (name, list) = HadithCatalog.parseCustomHadithsJson(fenced).getOrThrow()
        assertEquals("أحاديث التوبة", name)
        assertEquals(1, list.size)
        assertEquals("التوبة النصوح", list.first().title)

        val arr = """[{"title":"نية","text":"إنما الأعمال بالنيات"}]"""
        val (_, arrList) = HadithCatalog.parseCustomHadithsJson(arr).getOrThrow()
        assertEquals(1, arrList.size)

        assertTrue(HadithCatalog.parseCustomHadithsJson("not json").isFailure)
    }

    @Test
    fun `main activity launches without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertTrue(controller.get() != null)
        controller.pause().stop().destroy()
    }
}
