package io.mosaic.ai.compose.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.mosaic.ai.compose.theme.BreakoutTheme
import io.mosaic.ai.compose.theme.Space
import io.mosaic.ai.compose.utils.safeClick
import io.mosaic.ai.R

@Composable
fun ErrorItem(
    modifier: Modifier,
    header: String = "Something Went Wrong",
    description: String? = null,
    isShowRetry: Boolean = true,
    onClickRetry: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .padding(horizontal = Space.spaceXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        header?.let {
            Text(
                text = header,
                color = BreakoutTheme.Colors.label,
                style = BreakoutTheme.TypographyInter.title3,
                textAlign = TextAlign.Center
            )
        }
        description?.let {
            Text(
                modifier = Modifier
                    .padding(top = Space.space2XS),
                text = description,
                color = BreakoutTheme.Colors.labelSecondary,
                style = BreakoutTheme.TypographyInter.body2,
                textAlign = TextAlign.Center
            )
        }
        if (isShowRetry) {
            Icon(
                modifier = Modifier
                    .padding(top = Space.spaceS)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BreakoutTheme.Colors.nav)
                    .safeClick() { onClickRetry() }
                    .padding(Space.spaceS),
                painter = painterResource(R.drawable.ic_reload),
                tint = BreakoutTheme.Colors.label,
                contentDescription = null
            )
        }
    }
}
