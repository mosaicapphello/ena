package io.mosaic.ai.compose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.mosaic.ai.compose.ripple.BreakoutAppRipple
import io.mosaic.ai.compose.theme.BreakoutTheme
import io.mosaic.ai.compose.utils.click
import io.mosaic.ai.navigation.BreakoutDestinations

@Composable
fun BreakoutBottomNavigation(
    currentRoute: String?,
    onNavigate: (Any) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        color = Color(0xFF18191E),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BreakoutDestinations.bottomNavItems.forEach { screen ->
                val selected = currentRoute == screen.route
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.2f else 0.99f,
                    animationSpec = tween(200),
                    label = "scale"
                )
                val textScale by animateFloatAsState(
                    targetValue = if (selected) 1.1f else 0.99f,
                    animationSpec = tween(200),
                    label = "textScale"
                )
                
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .click(ripple = BreakoutAppRipple.WithoutRipple) {
                            onNavigate(screen)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .scale(scale)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = screen.iconResId),
                            contentDescription = stringResource(id = screen.titleResId),
                            tint = if (selected) {
                                Color.White
                            } else {
                                Color(0xFF8E8E93)
                            },
                            modifier = Modifier
                                .scale(scale)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(screen.titleResId),
                        style = BreakoutTheme.TypographyInter.caption,
                        color = if (selected) Color.White else Color(0xFF8E8E93),
                        modifier = Modifier.graphicsLayer {
                            scaleX = textScale
                            scaleY = textScale
                        }
                    )
                }
            }
        }
    }
}

fun Modifier.brush(brush: Brush) =
    this
        .graphicsLayer(alpha = 0.99f)
        .drawWithCache {
            onDrawWithContent {
                drawContent()
                drawRect(brush, blendMode = BlendMode.SrcAtop)
            }
        }