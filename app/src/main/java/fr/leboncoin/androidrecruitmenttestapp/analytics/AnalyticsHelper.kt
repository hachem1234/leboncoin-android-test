package fr.leboncoin.androidrecruitmenttestapp.analytics

interface AnalyticsHelper {
    fun trackScreenView(screenName: String)
    fun trackSelection(itemId: String)
}
