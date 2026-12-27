package fr.leboncoin.data.repository

import android.util.Log
import fr.leboncoin.domain.model.DataError
import fr.leboncoin.domain.model.RefreshResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

private const val TAG = "AlbumRepository"

/**
 * Runs [block] and turns the expected failures into a [RefreshResult], so a failed refresh
 * never crashes the app. Cancellation is rethrown to keep structured concurrency working.
 */
internal suspend fun runRefresh(block: suspend () -> Unit): RefreshResult = try {
    block()
    RefreshResult.Success
} catch (e: CancellationException) {
    throw e
} catch (_: IOException) {
    RefreshResult.Failure(DataError.NETWORK)
} catch (_: HttpException) {
    RefreshResult.Failure(DataError.SERVER)
} catch (_: SerializationException) {
    RefreshResult.Failure(DataError.SERVER)
} catch (e: Exception) {
    Log.e(TAG, "Unexpected error while refreshing albums", e)
    RefreshResult.Failure(DataError.UNKNOWN)
}
