package fr.leboncoin.androidrecruitmenttestapp.ui.components

import androidx.annotation.StringRes
import fr.leboncoin.androidrecruitmenttestapp.R
import fr.leboncoin.domain.model.DataError

@get:StringRes
internal val DataError.messageRes: Int
    get() = when (this) {
        DataError.NETWORK -> R.string.error_network
        DataError.SERVER -> R.string.error_server
        DataError.UNKNOWN -> R.string.error_unknown
    }
