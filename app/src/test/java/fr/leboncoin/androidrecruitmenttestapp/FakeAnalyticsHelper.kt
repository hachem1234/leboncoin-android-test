package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.androidrecruitmenttestapp.analytics.AnalyticsHelper

class FakeAnalyticsHelper : AnalyticsHelper {

    val screenViews = mutableListOf<String>()
    val selections = mutableListOf<String>()

    override fun trackScreenView(screenName: String) {
        screenViews += screenName
    }

    override fun trackSelection(itemId: String) {
        selections += itemId
    }
}
