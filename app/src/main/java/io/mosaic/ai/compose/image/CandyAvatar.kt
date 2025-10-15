package io.mosaic.ai.compose.image

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale

@Composable
fun CandyAvatar(
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    url: String,
    fallbackUrl: String? = null,
    id: String,
    placeholder: CandyImagePlaceholder = CandyImagePlaceholder.ResourcePlaceholder(
        AvatarGradientGenerator.create(id)
    )
) {
    CandyImage(
        modifier = modifier,
        url = url,
        fallbackUrl = fallbackUrl,
        contentScale = contentScale,
        placeholder = placeholder
    )
}
