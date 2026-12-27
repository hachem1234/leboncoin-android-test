package fr.leboncoin.androidrecruitmenttestapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.adevinta.spark.SparkTheme
import com.adevinta.spark.tokens.darkSparkColors
import com.adevinta.spark.tokens.lightSparkColors

/** Spark does not follow the system theme by itself: pick the palette here. */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    SparkTheme(
        colors = if (darkTheme) darkSparkColors() else lightSparkColors(),
        content = content,
    )
}
