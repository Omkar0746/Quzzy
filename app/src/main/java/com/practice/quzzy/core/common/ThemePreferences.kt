package com.practice.quzzy.core.common

import android.content.Context
import androidx.core.content.edit
import com.practice.quzzy.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromName(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _recentAdminIds = MutableStateFlow<List<String>>(emptyList())
    val recentAdminIds: StateFlow<List<String>> = _recentAdminIds.asStateFlow()

    private var activeUserId: String = ""

    fun bindUserForRecents(userId: String) {
        activeUserId = userId.trim()
        _recentAdminIds.value = readRecentAdminIds(activeUserId)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit { putString(KEY_THEME_MODE, mode.name) }
        _themeMode.value = mode
    }

    fun toggleLightDark(isCurrentlyDark: Boolean) {
        setThemeMode(if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    fun addRecentAdminId(adminId: String) {
        val normalized = adminId.trim().uppercase()
        if (normalized.isBlank()) return
        val updated = (listOf(normalized) + _recentAdminIds.value.filterNot { it == normalized })
            .take(MAX_RECENT_ADMIN_IDS)
        prefs.edit { putString(recentsKey(activeUserId), updated.joinToString(",")) }
        _recentAdminIds.value = updated
    }

    fun removeRecentAdminId(adminId: String) {
        val updated = _recentAdminIds.value.filterNot { it == adminId }
        prefs.edit { putString(recentsKey(activeUserId), updated.joinToString(",")) }
        _recentAdminIds.value = updated
    }

    fun clearRecentAdminIds() {
        prefs.edit { remove(recentsKey(activeUserId)) }
        _recentAdminIds.value = emptyList()
    }

    private fun readRecentAdminIds(userId: String): List<String> {
        if (userId.isBlank()) return emptyList()
        return prefs.getString(recentsKey(userId), "")
            .orEmpty()
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(MAX_RECENT_ADMIN_IDS)
    }

    private fun recentsKey(userId: String): String =
        if (userId.isBlank()) KEY_RECENT_ADMINS else "${KEY_RECENT_ADMINS}_$userId"

    private companion object {
        const val PREFS_NAME = "quzzy_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_RECENT_ADMINS = "recent_admin_ids"
        const val MAX_RECENT_ADMIN_IDS = 5
    }
}
