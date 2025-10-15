package io.mosaic.ai.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.mosaic.ai.R
import kotlinx.serialization.Serializable

@Serializable
sealed class BreakoutDestinations(
    val route: String,
    @StringRes val titleResId: Int,
    @DrawableRes val iconResId: Int
) {
    @Serializable
    data object Projects : BreakoutDestinations(
        route = "io.mosaic.ai.navigation.TemplatesRoute",
        titleResId = R.string.nav_templates,
        iconResId = R.drawable.ic_bottom_nav_create
    )

    companion object {
        val bottomNavItems = listOf(Projects)
    }
} 