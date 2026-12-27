package fr.leboncoin.androidrecruitmenttestapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import fr.leboncoin.androidrecruitmenttestapp.ui.albums.AlbumsRoute
import fr.leboncoin.androidrecruitmenttestapp.ui.detail.AlbumDetailRoute
import kotlinx.serialization.Serializable

@Serializable
data object AlbumsDestination

@Serializable
data class AlbumDetailDestination(val albumId: Int)

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AlbumsDestination,
        modifier = modifier,
    ) {
        composable<AlbumsDestination> {
            AlbumsRoute(
                onAlbumClick = { albumId -> navController.navigate(AlbumDetailDestination(albumId)) },
            )
        }
        composable<AlbumDetailDestination> { backStackEntry ->
            AlbumDetailRoute(
                albumId = backStackEntry.toRoute<AlbumDetailDestination>().albumId,
                onBack = navController::popBackStack,
            )
        }
    }
}
