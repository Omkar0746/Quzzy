package com.practice.quzzy.core.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Safely checks whether Firebase has been initialized (i.e., google-services.json is configured)
 * before repositories access FirebaseAuth or FirebaseFirestore.
 */
@Singleton
class FirebaseConfigChecker @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun isConfigured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    companion object {
        const val NOT_CONFIGURED_MESSAGE =
            "Firebase is not configured yet. Add app/google-services.json from Firebase Console and rebuild."
    }
}
