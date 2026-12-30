package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.data.model.PromptAudience
import com.example.data.model.PromptCategory
import com.example.data.repository.StudioCatalog
import com.example.ui.theme.ThemeMode
import com.example.util.OpenLinkResult
import com.example.util.PromptActionsHelper
import com.example.viewmodel.StudioUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudioCatalogAndStateTest {

    @Test
    fun `both boys and girls cover all required categories with non-empty full prompts`() {
        val requiredCategories = PromptCategory.entries.filter { it != PromptCategory.ALL }
        val prompts = StudioCatalog.curatedPrompts

        val ids = prompts.map { it.id }
        assertEquals("Prompt IDs must be unique", ids.size, ids.toSet().size)

        for (audience in PromptAudience.entries) {
            val byAudience = prompts.filter { it.audience == audience }
            for (category in requiredCategories) {
                val matching = byAudience.filter { it.category == category }
                assertTrue("Missing prompt for $audience / $category", matching.isNotEmpty())
                matching.forEach { item ->
                    assertTrue("Prompt text must be complete for ${item.id}", item.promptText.length > 60)
                    assertTrue("Preview drawable resource must be valid for ${item.id}", item.previewRes != 0)
                }
            }
        }
    }

    @Test
    fun `theme mode storage round trips night day and system`() {
        assertEquals(ThemeMode.NIGHT, ThemeMode.fromStorage("night"))
        assertEquals(ThemeMode.DAY, ThemeMode.fromStorage("day"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("system"))
        assertEquals(ThemeMode.NIGHT, ThemeMode.fromStorage(null))
        assertEquals(ThemeMode.NIGHT, ThemeMode.fromStorage("unknown"))
    }

    @Test
    fun `ui state filters prompts by audience category search and favourites`() {
        val sampleFav = StudioCatalog.curatedPrompts.first {
            it.audience == PromptAudience.GIRLS && it.category == PromptCategory.WEDDING
        }

        val state = StudioUiState(
            isLoading = false,
            favoritePromptIds = setOf(sampleFav.id),
            selectedPromptAudience = PromptAudience.GIRLS,
            selectedPromptCategory = PromptCategory.WEDDING,
            showFavoritesOnly = true,
            promptSearchQuery = "bridal",
        )

        val filtered = state.filteredLibraryPrompts
        assertEquals(1, filtered.size)
        assertEquals(sampleFav.id, filtered.first().id)

        val mismatchState = state.copy(selectedPromptAudience = PromptAudience.BOYS)
        assertTrue(mismatchState.filteredLibraryPrompts.isEmpty())

        val homeMatch = StudioUiState(homeSearchQuery = "saree")
        assertFalse(homeMatch.homeFilteredPrompts.isEmpty())
        assertTrue(homeMatch.homeFilteredPrompts.all { it.audience == PromptAudience.GIRLS })
    }

    @Test
    fun `unconfigured social links return UNCONFIGURED instead of opening invented urls`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(OpenLinkResult.UNCONFIGURED, PromptActionsHelper.openConfiguredUrl(context, AppConfig.YOUTUBE_URL))
        assertEquals(OpenLinkResult.UNCONFIGURED, PromptActionsHelper.openConfiguredUrl(context, AppConfig.FACEBOOK_URL))
        assertEquals(OpenLinkResult.UNCONFIGURED, PromptActionsHelper.openConfiguredUrl(context, AppConfig.TIKTOK_URL))
        assertEquals(OpenLinkResult.UNCONFIGURED, PromptActionsHelper.openConfiguredUrl(context, AppConfig.TELEGRAM_CHANNEL_URL))
        assertEquals(OpenLinkResult.UNCONFIGURED, PromptActionsHelper.openConfiguredUrl(context, AppConfig.TELEGRAM_SUPPORT_URL))
        assertEquals(OpenLinkResult.UNCONFIGURED, PromptActionsHelper.openConfiguredUrl(context, "   "))
    }

    @Test
    fun `bengali developer identity button label is loaded from resources`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ডেভলপার পরিচয়", context.getString(R.string.developer_identity_button))
    }
}
