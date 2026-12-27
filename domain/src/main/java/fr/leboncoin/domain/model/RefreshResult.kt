package fr.leboncoin.domain.model

sealed interface RefreshResult {
    data object Success : RefreshResult
    data class Failure(val error: DataError) : RefreshResult
}

enum class DataError {
    /** The device is offline or the server could not be reached. */
    NETWORK,

    /** The server answered with an error or an unreadable payload. */
    SERVER,

    UNKNOWN,
}
