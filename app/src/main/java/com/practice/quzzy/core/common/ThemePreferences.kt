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

    private val _pinnedAdminIds = MutableStateFlow<Set<String>>(emptySet())
    val pinnedAdminIds: StateFlow<Set<String>> = _pinnedAdminIds.asStateFlow()

    private val _pendingPasswordSetupUid = MutableStateFlow(
        prefs.getString(KEY_PENDING_PASSWORD_UID, null)?.takeIf { it.isNotBlank() }
    )
    val pendingPasswordSetupUid: StateFlow<String?> = _pendingPasswordSetupUid.asStateFlow()

    private var activeUserId: String = ""

    fun bindUserForRecents(userId: String) {
        activeUserId = userId.trim()
        _recentAdminIds.value = readRecentAdminIds(activeUserId)
        _pinnedAdminIds.value = readPinnedAdminIds(activeUserId)
    }

    fun setPendingPasswordSetupUid(userId: String?) {
        val cleaned = userId?.trim()?.takeIf { it.isNotBlank() }
        prefs.edit {
            if (cleaned != null) putString(KEY_PENDING_PASSWORD_UID, cleaned)
            else remove(KEY_PENDING_PASSWORD_UID)
        }
        _pendingPasswordSetupUid.value = cleaned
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
        val updatedPins = _pinnedAdminIds.value - adminId
        prefs.edit {
            putString(recentsKey(activeUserId), updated.joinToString(","))
            putString(pinsKey(activeUserId), updatedPins.joinToString(","))
        }
        _recentAdminIds.value = updated
        _pinnedAdminIds.value = updatedPins
    }

    fun togglePinnedAdminId(adminId: String) {
        val normalized = adminId.trim().uppercase()
        if (normalized.isBlank()) return
        val current = _pinnedAdminIds.value
        val updatedPins = if (normalized in current) current - normalized else current + normalized
        prefs.edit { putString(pinsKey(activeUserId), updatedPins.joinToString(",")) }
        _pinnedAdminIds.value = updatedPins
        if (normalized !in _recentAdminIds.value) {
            addRecentAdminId(normalized)
        }
    }

    fun clearRecentAdminIds() {
        prefs.edit {
            remove(recentsKey(activeUserId))
            remove(pinsKey(activeUserId))
        }
        _recentAdminIds.value = emptyList()
        _pinnedAdminIds.value = emptySet()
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

    private fun readPinnedAdminIds(userId: String): Set<String> {
        if (userId.isBlank()) return emptySet()
        return prefs.getString(pinsKey(userId), "")
            .orEmpty()
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .toSet()
    }

    private fun recentsKey(userId: String): String =
        if (userId.isBlank()) KEY_RECENT_ADMINS else "${KEY_RECENT_ADMINS}_$userId"

    private fun pinsKey(userId: String): String =
        if (userId.isBlank()) KEY_PINNED_ADMINS else "${KEY_PINNED_ADMINS}_$userId"

    private companion object {
        const val PREFS_NAME = "quzzy_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_RECENT_ADMINS = "recent_admin_ids"
        const val KEY_PINNED_ADMINS = "pinned_admin_ids"
        const val KEY_PENDING_PASSWORD_UID = "pending_password_setup_uid"
        const val MAX_RECENT_ADMIN_IDS = 8
    }
}
