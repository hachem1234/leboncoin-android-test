package fr.leboncoin.androidrecruitmenttestapp.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.adevinta.spark.ExperimentalSparkApi
import com.adevinta.spark.SparkTheme
import com.adevinta.spark.components.appbar.TopAppBar
import com.adevinta.spark.components.chips.ChipTinted
import com.adevinta.spark.components.iconbuttons.IconButtonGhost
import com.adevinta.spark.components.scaffold.Scaffold
import com.adevinta.spark.components.text.Text
import com.adevinta.spark.icons.ArrowLeft
import com.adevinta.spark.icons.SparkIcons
import com.adevinta.spark.icons.WarningOutline
import fr.leboncoin.androidrecruitmenttestapp.R
import fr.leboncoin.androidrecruitmenttestapp.ui.components.FavoriteButton
import fr.leboncoin.androidrecruitmenttestapp.ui.components.LoadingContent
import fr.leboncoin.androidrecruitmenttestapp.ui.components.MessageContent
import fr.leboncoin.domain.model.Album

@Composable
fun AlbumDetailRoute(
    albumId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumDetailViewModel = hiltViewModel<AlbumDetailViewModel, AlbumDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(albumId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AlbumDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onFavoriteChange = viewModel::onFavoriteChange,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AlbumDetailScreen(
    uiState: AlbumDetailUiState,
    onBack: () -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.album_detail_title)) },
                navigationIcon = {
                    IconButtonGhost(
                        icon = SparkIcons.ArrowLeft,
                        onClick = onBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                },
                actions = {
                    if (uiState is AlbumDetailUiState.Success) {
                        FavoriteButton(isFavorite = uiState.album.isFavorite, onFavoriteChange = onFavoriteChange)
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)

        when (uiState) {
            AlbumDetailUiState.Loading -> LoadingContent(contentModifier)

            AlbumDetailUiState.NotFound -> MessageContent(
                icon = SparkIcons.WarningOutline,
                message = stringResource(R.string.album_not_found),
                modifier = contentModifier,
            )

            is AlbumDetailUiState.Success -> AlbumDetailContent(uiState.album, contentModifier)
        }
    }
}

@OptIn(ExperimentalSparkApi::class)
@Composable
private fun AlbumDetailContent(album: Album, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val context = LocalContext.current
        val imageRequest = remember(album.imageUrl) {
            ImageRequest.Builder(context)
                .data(album.imageUrl)
                // Shows the thumbnail already in memory from the list while the large image loads.
                .placeholderMemoryCacheKey(album.thumbnailUrl)
                .crossfade(true)
                .build()
        }
        AsyncImage(
            model = imageRequest,
            contentDescription = album.title,
            // Capped so that the square image does not fill the whole screen in landscape.
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .aspectRatio(1f),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = album.title, style = SparkTheme.typography.headline2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipTinted(text = stringResource(R.string.album_number, album.albumId))
                ChipTinted(text = stringResource(R.string.track_number, album.id))
            }
        }
    }
}
