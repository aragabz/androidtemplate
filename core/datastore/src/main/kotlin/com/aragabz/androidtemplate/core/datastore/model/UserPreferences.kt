package com.aragabz.androidtemplate.core.datastore.model

/**
 * User preference data class. The language is not stored here: the per-app locale (Android/AppCompat) owns it.
 */
data class UserPreferences(
    val theme: AppTheme = AppTheme.SYSTEM,
)

/**
 * App theme options.
 */
enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    companion object {
        /** Parses a persisted name, falling back to [SYSTEM] for missing or unknown (e.g. renamed) values. */
        fun fromStoredValue(value: String?): AppTheme = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
