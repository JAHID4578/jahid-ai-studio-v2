package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.StudioProject
import com.example.ui.theme.ThemeMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jahid_ai_studio_preferences"
)

data class StoredStudioPreferences(
    val themeMode: ThemeMode = ThemeMode.NIGHT,
    val favoritePromptIds: Set<String> = emptySet(),
    val projects: List<StudioProject> = emptyList(),
    val defaultAspectRatio: String = "4:5",
    val showStudioGrid: Boolean = true,
    val developerPhotoUri: String? = null,
    val languageOverride: String? = null, // null = follow Admin defaultLanguage
)

class StudioPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.studioDataStore

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val projectListType = Types.newParameterizedType(
        List::class.java,
        StudioProject::class.java,
    )
    private val projectListAdapter = moshi.adapter<List<StudioProject>>(projectListType)

    val preferencesFlow: Flow<StoredStudioPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val rawProjects = prefs[KEY_PROJECTS_JSON]
            val parsedProjects = if (!rawProjects.isNullOrBlank()) {
                runCatching { projectListAdapter.fromJson(rawProjects) }
                    .getOrNull()
                    .orEmpty()
                    .sortedByDescending { it.createdAtMillis }
            } else {
                emptyList()
            }

            StoredStudioPreferences(
                themeMode = ThemeMode.fromStorage(prefs[KEY_THEME_MODE]),
                favoritePromptIds = prefs[KEY_FAVORITE_PROMPTS].orEmpty(),
                projects = parsedProjects,
                defaultAspectRatio = prefs[KEY_DEFAULT_RATIO] ?: "4:5",
                showStudioGrid = prefs[KEY_SHOW_GRID] ?: true,
                developerPhotoUri = prefs[KEY_DEVELOPER_PHOTO_URI]?.takeIf { it.isNotBlank() },
                languageOverride = prefs[KEY_LANGUAGE_OVERRIDE]?.takeIf { it == "en" || it == "bn" },
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.storageKey
        }
    }

    suspend fun toggleFavoritePrompt(promptId: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_PROMPTS].orEmpty().toMutableSet()
            if (!current.add(promptId)) {
                current.remove(promptId)
            }
            prefs[KEY_FAVORITE_PROMPTS] = current
        }
    }

    suspend fun saveProject(project: StudioProject) {
        dataStore.edit { prefs ->
            val current = decodeProjects(prefs[KEY_PROJECTS_JSON]).toMutableList()
            val existingIndex = current.indexOfFirst { it.id == project.id }
            if (existingIndex >= 0) {
                current[existingIndex] = project
            } else {
                current.add(0, project)
            }
            prefs[KEY_PROJECTS_JSON] = projectListAdapter.toJson(current.sortedByDescending { it.createdAtMillis })
        }
    }

    suspend fun deleteProject(projectId: String) {
        dataStore.edit { prefs ->
            val updated = decodeProjects(prefs[KEY_PROJECTS_JSON])
                .filterNot { it.id == projectId }
            prefs[KEY_PROJECTS_JSON] = projectListAdapter.toJson(updated)
        }
    }

    suspend fun setDefaultAspectRatio(ratio: String) {
        dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_RATIO] = ratio
        }
    }

    suspend fun setShowStudioGrid(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_SHOW_GRID] = enabled
        }
    }

    suspend fun setDeveloperPhotoUri(uriString: String?) {
        dataStore.edit { prefs ->
            if (uriString.isNullOrBlank()) {
                prefs.remove(KEY_DEVELOPER_PHOTO_URI)
            } else {
                prefs[KEY_DEVELOPER_PHOTO_URI] = uriString
            }
        }
    }

    suspend fun setLanguageOverride(lang: String?) {
        dataStore.edit { prefs ->
            if (lang == "en" || lang == "bn") {
                prefs[KEY_LANGUAGE_OVERRIDE] = lang
            } else {
                prefs.remove(KEY_LANGUAGE_OVERRIDE)
            }
        }
    }

    suspend fun resetSettings() {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = ThemeMode.NIGHT.storageKey
            prefs[KEY_DEFAULT_RATIO] = "4:5"
            prefs[KEY_SHOW_GRID] = true
        }
    }

    private fun decodeProjects(json: String?): List<StudioProject> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching { projectListAdapter.fromJson(json) }.getOrNull().orEmpty()
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_FAVORITE_PROMPTS = stringSetPreferencesKey("favorite_prompt_ids")
        val KEY_PROJECTS_JSON = stringPreferencesKey("studio_projects_json")
        val KEY_DEFAULT_RATIO = stringPreferencesKey("default_aspect_ratio")
        val KEY_SHOW_GRID = booleanPreferencesKey("show_studio_grid")
        val KEY_DEVELOPER_PHOTO_URI = stringPreferencesKey("developer_photo_uri")
        val KEY_LANGUAGE_OVERRIDE = stringPreferencesKey("language_override")
    }
}
