package fr.leboncoin.androidrecruitmenttestapp.analytics

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Simulated analytics: logs events and keeps the last selected item locally. */
@Singleton
class LocalAnalyticsHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) : AnalyticsHelper {

    private val prefs by lazy { context.getSharedPreferences(ANALYTICS_SHARED_PREFS, Context.MODE_PRIVATE) }

    override fun trackSelection(itemId: String) {
        prefs.edit { putString(SELECTED_ITEM_KEY, itemId) }
        Log.d(TAG, "User selected item - $itemId")
    }

    override fun trackScreenView(screenName: String) {
        Log.d(TAG, "Screen viewed - $screenName")
    }
}

private const val TAG = "Analytics"
private const val ANALYTICS_SHARED_PREFS = "analytics_prefs"
private const val SELECTED_ITEM_KEY = "selected_item"
