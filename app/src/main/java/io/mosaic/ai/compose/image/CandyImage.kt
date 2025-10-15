package io.mosaic.ai.compose.image

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Scale
import coil.size.Size
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerDrawable
import io.mosaic.ai.R
import io.mosaic.ai.compose.theme.BreakoutTheme

private const val UNDEFINED = 0

enum class CandyImageSize(val width: Int, val height: Int) {
    SMALL(300, 200),
    MEDIUM(600, 400),
    ORIGINAL(UNDEFINED, UNDEFINED)
}

@Composable
fun CandyImage(
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    url: String,
    fallbackUrl: String? = null,
    size: CandyImageSize = CandyImageSize.ORIGINAL,
    placeholder: CandyImagePlaceholder = CandyImagePlaceholder.DefaultPlaceholder(),
    onImageLoaded: (Drawable?) -> Unit = {}
) {
    val context = LocalContext.current
    val request = remember(url) {
        val builder = ImageRequest.Builder(context).data(url)

        if (size != CandyImageSize.ORIGINAL) {
            builder
                .size(width = size.width, height = size.height)
                .scale(Scale.FIT)
                .precision(Precision.INEXACT)
        } else {
            builder
                .size(Size.ORIGINAL)
                .scale(Scale.FILL)
        }

        if (url.endsWith(".gif", ignoreCase = true)) {
            builder
                .setParameter("speed", 12.0f)
        }

        builder
            .crossfade(durationMillis = 500)
            .build()
    }

    val painter = rememberAsyncImagePainter(model = request)
    val painterState = painter.state

    when (painterState) {
        is AsyncImagePainter.State.Empty,
        is AsyncImagePainter.State.Success -> {
            Image(
                modifier = modifier,
                painter = painter,
                contentScale = contentScale,
                contentDescription = null
            )
        }
        is AsyncImagePainter.State.Loading -> {
            Image(
                modifier = modifier,
                painter = rememberImagePainter(avatarShimmer(context)),
                contentDescription = null
            )
        }
        is AsyncImagePainter.State.Error -> {
            if (fallbackUrl != null) {
                CandyImage(
                    modifier = modifier,
                    contentScale = contentScale,
                    url = fallbackUrl,
                    fallbackUrl = null,
                    size = size,
                    placeholder = placeholder,
                    onImageLoaded = onImageLoaded
                )
            } else {
                ErrorPlaceholder(modifier, placeholder)
            }
        }
    }

    LaunchedEffect(painterState) {
        if (painterState is AsyncImagePainter.State.Success) {
            onImageLoaded(painterState.result.drawable)
        } else if (painterState is AsyncImagePainter.State.Error) {
            onImageLoaded(null)
        }
    }
}

@Composable
private fun ErrorPlaceholder(modifier: Modifier, placeholder: CandyImagePlaceholder) {
    when (placeholder) {
        is CandyImagePlaceholder.ResourcePlaceholder -> {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = placeholder.resource,
                    contentDescription = null,
                    modifier = Modifier.size(placeholder.size),
                )
            }

        }
        is CandyImagePlaceholder.DefaultPlaceholder -> {
            Box(
                modifier = modifier
                    .background(placeholder.backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(placeholder.size),
                    painter = painterResource(R.drawable.ic_placeholder),
                    contentDescription = null,
                    tint = BreakoutTheme.Colors.labelTertiary
                )
            }
        }
        is CandyImagePlaceholder.CustomPlaceholder -> {
            placeholder.render()
        }
    }
}

sealed class CandyImagePlaceholder {
    data class ResourcePlaceholder(val resource: Any? = R.drawable.ic_placeholder, val size: Dp = 36.dp) : CandyImagePlaceholder()

    data class DefaultPlaceholder(
        val backgroundColor: Color = Color.Transparent,
        val size: Dp = 36.dp
    ) : CandyImagePlaceholder()

    data class CustomPlaceholder(
        val render: @Composable () -> Unit
    ) : CandyImagePlaceholder()
}

private fun avatarShimmer(context: Context) =
    ShimmerDrawable().apply {
        setShimmer(
            Shimmer.ColorHighlightBuilder()
                .setAutoStart(true)
                .setBaseColor(
                    ContextCompat.getColor(
                        context,
                        R.color.skeletonBackground
                    )
                )
                .setBaseAlpha(1f)
                .setHighlightAlpha(0.5f)
                .build()
        )
    }