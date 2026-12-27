package fr.leboncoin.androidrecruitmenttestapp.ui.albums

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adevinta.spark.components.appbar.TopAppBar
import com.adevinta.spark.components.scaffold.Scaffold
import com.adevinta.spark.components.snackbars.SnackbarHost
import com.adevinta.spark.components.snackbars.SnackbarHostState
import com.adevinta.spark.components.text.Text
import com.adevinta.spark.icons.ImageOutline
import com.adevinta.spark.icons.SparkIcons
import com.adevinta.spark.icons.WarningOutline
import fr.leboncoin.androidrecruitmenttestapp.R
import fr.leboncoin.androidrecruitmenttestapp.ui.components.LoadingContent
import fr.leboncoin.androidrecruitmenttestapp.ui.components.MessageContent
import fr.leboncoin.androidrecruitmenttestapp.ui.components.messageRes
import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.DataError

@Composable
fun AlbumsRoute(
    onAlbumClick: (albumId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AlbumsScreen(
        uiState = uiState,
        onAlbumClick = { album ->
            viewModel.onAlbumClick(album)
            onAlbumClick(album.id)
        },
        onFavoriteChange = viewModel::onFavoriteChange,
        onRefresh = viewModel::refresh,
        onRefreshErrorShown = viewModel::onRefreshErrorShown,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AlbumsScreen(
    uiState: AlbumsUiState,
    onAlbumClick: (Album) -> Unit,
    onFavoriteChange: (albumId: Int, isFavorite: Boolean) -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshError = (uiState as? AlbumsUiState.Content)?.refreshError
    if (refreshError != null) {
        RefreshErrorSnackbar(snackbarHostState, refreshError, onRetry = onRefresh, onShown = onRefreshErrorShown)
    }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.albums_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)

        when (uiState) {
            AlbumsUiState.Loading -> LoadingContent(contentModifier)

            AlbumsUiState.Empty -> MessageContent(
                icon = SparkIcons.ImageOutline,
                message = stringResource(R.string.albums_empty),
                modifier = contentModifier,
                actionLabel = stringResource(R.string.action_retry),
                onAction = onRefresh,
            )

            is AlbumsUiState.Error -> MessageContent(
                icon = SparkIcons.WarningOutline,
                message = stringResource(uiState.error.messageRes),
                modifier = contentModifier,
                actionLabel = stringResource(R.string.action_retry),
                onAction = onRefresh,
            )

            is AlbumsUiState.Content -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = contentModifier,
            ) {
                AlbumList(
                    albums = uiState.albums,
                    onAlbumClick = onAlbumClick,
                    onFavoriteChange = onFavoriteChange,
                )
            }
        }
    }
}

/** Cached albums stay on screen: a failed refresh is only reported, with a retry action. */
@Composable
private fun RefreshErrorSnackbar(
    snackbarHostState: SnackbarHostState,
    error: DataError,
    onRetry: () -> Unit,
    onShown: () -> Unit,
) {
    val message = stringResource(error.messageRes)
    val actionLabel = stringResource(R.string.action_retry)
    LaunchedEffect(error) {
        val result = snackbarHostState.showSnackbar(message = message, actionLabel = actionLabel)
        onShown()
        if (result == SnackbarResult.ActionPerformed) onRetry()
    }
}

@Composable
private fun AlbumList(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    onFavoriteChange: (albumId: Int, isFavorite: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(
            items = albums,
            key = { album -> album.id },
            contentType = { "album" },
        ) { album ->
            AlbumItem(
                album = album,
                onClick = { onAlbumClick(album) },
                onFavoriteChange = { isFavorite -> onFavoriteChange(album.id, isFavorite) },
            )
        }
    }
}
