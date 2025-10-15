package io.mosaic.ai.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object Colors {

    object Light {
        val white = Color(0xFFFFFFFF)
        val black = Color(0xFF000000)
        val label = Color(0xFF16161A)
        val labelSecondary = Color(0xFF737376)
        val labelTertiary = Color(0xFFA2A2A3)
        val labelInverse = Color(0xFFFFFFFF)
        val divider = Color(0x1416161A)
        val fill = Color(0x0A16161A)
        val base = Color(0xFFFFFFFF)
        val baseSecondary = Color(0xFFF2F2F7)
        val baseInverse = Color(0xFF16161A)
        val nav = Color(0x66D1D1D6)
        val fog = Color(0x6616161A)
        val fullscreen = Color(0xCC16161A)
        val action = Color(0xFF0066FF)
        val actionSecondary = Color(0x1A3470F6)
        val brand = Color(0xFFFEDA03)
        val success = Color(0xFF2CB462)
        val error = Color(0xFFFC5230)
    }

    object Dark {
        val white = Color(0xFFFFFFFF)
        val black = Color(0xFF000000)
        val label = Color(0xFFFFFFFF)
        val labelSecondary = Color(0x99FFFFFF)
        val labelTertiary = Color(0x66FFFFFF)
        val labelInverse = Color(0xFF16161A)
        val divider = Color(0x14FFFFFF)
        val divider2 = Color(0xFF1B1C1E)
        val fill = Color(0x0AFFFFFF)
        val base = Color(0xFF1E1E24)
        val baseSecondary = Color(0xFF292930)
        val baseInverse = Color(0xFFFFFFFF)
        val nav = Color(0x66575767)
        val fog = Color(0x66151619)
        val fullscreen = Color(0xCC151619)
        val action = Color(0xFF3D87F5)
        val actionSecondary = Color(0x1A3D87F5)
        val brand = Color(0xFFFEDA03)
        val success = Color(0xFF18C35C)
        val error = Color(0xFFFF6243)
    }

    // Ona App Theme Colors (matching the starter page design)
    object Ona {
        val black = Color(0xFF000000)
        val white = Color(0xFFFFFFFF)
        
        // Purple shades
        val purple400 = Color(0xFFAB7DF6)
        val purple500 = Color(0xFF9333EA)
        val purple600 = Color(0xFF7C3AED)
        val purple700 = Color(0xFF6D28D9)
        val purple900 = Color(0xFF581C87)
        val purple950 = Color(0xFF3B0764)
        
        // Cyan shades
        val cyan400 = Color(0xFF22D3EE)
        val cyan500 = Color(0xFF06B6D4)
        val cyan600 = Color(0xFF0891B2)
        
        // Other gradient colors
        val pink500 = Color(0xFFEC4899)
        val blue500 = Color(0xFF3B82F6)
        val green400 = Color(0xFF4ADE80)
        val green500 = Color(0xFF22C55E)
        val emerald500 = Color(0xFF10B981)
        val orange500 = Color(0xFFF97316)
        val red500 = Color(0xFFEF4444)
        val yellow500 = Color(0xFFEAB308)
        val indigo500 = Color(0xFF6366F1)
        val indigo700 = Color(0xFF4338CA)
        val indigo900 = Color(0xFF312E81)
        val indigo950 = Color(0xFF1E1B4B)
        
        // Glass morphism colors
        val whiteAlpha5 = Color(0x0DFFFFFF)   // white/5
        val whiteAlpha10 = Color(0x1AFFFFFF)  // white/10
        val whiteAlpha20 = Color(0x33FFFFFF)  // white/20
        val whiteAlpha30 = Color(0x4DFFFFFF)  // white/30
        val blackAlpha30 = Color(0x4D000000)  // black/30
        val blackAlpha40 = Color(0x66000000)  // black/40
        val blackAlpha50 = Color(0x80000000)  // black/50
        val blackAlpha70 = Color(0xB3000000)  // black/70
        
        // Purple alpha variants
        val purple300Alpha70 = Color(0xB3D8B4FE)  // purple-300/70
        val purple500Alpha20 = Color(0x339333EA)  // purple-500/20
        val purple500Alpha30 = Color(0x4D9333EA)  // purple-500/30
        val cyan500Alpha20 = Color(0x3306B6D4)   // cyan-500/20
        val cyan500Alpha30 = Color(0x4D06B6D4)   // cyan-500/30
        val pink500Alpha10 = Color(0x1AEC4899)   // pink-500/10
    }

    val Background = Color(0xFF121212)
    val Surface = Color(0xFF1C1C1E)
    val SurfaceVariant = Color(0xFF2E2E2E)
    val OnBackground = Color.White
    val OnSurfaceInactive = Color(0xFF8792A7)
    val OnSurface = Color.White
//    Deep pink (0xFFFF1B6B)
//    Bright pink (0xFFFF4593)
//    Light pink (0xFFFF699B)
    var ActionColorApp by mutableStateOf(Color(0xFFC6FF7F))
        private set

    fun updateActionColor(color: Color) {
        ActionColorApp = color
    }
}

@Composable
fun Colors.ActionColorApp() = ActionColorApp

data class AppColors(
    val white: Color,
    val black: Color,
    val label: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val labelInverse: Color,
    val divider: Color,
    val divider2: Color,
    val fill: Color,
    val base: Color,
    val baseSecondary: Color,
    val baseInverse: Color,
    val nav: Color,
    val fog: Color,
    val fullscreen: Color,
    val action: Color,
    val actionSecondary: Color,
    val brand: Color,
    val success: Color,
    val error: Color
) {

    companion object {
        fun unspecified() = AppColors(
            white = Color.Unspecified,
            black = Color.Unspecified,
            label = Color.Unspecified,
            labelSecondary = Color.Unspecified,
            labelTertiary = Color.Unspecified,
            labelInverse = Color.Unspecified,
            divider = Color.Unspecified,
            fill = Color.Unspecified,
            base = Color.Unspecified,
            baseSecondary = Color.Unspecified,
            baseInverse = Color.Unspecified,
            nav = Color.Unspecified,
            fog = Color.Unspecified,
            fullscreen = Color.Unspecified,
            action = Color.Unspecified,
            actionSecondary = Color.Unspecified,
            brand = Color.Unspecified,
            success = Color.Unspecified,
            error = Color.Unspecified,
            divider2 = Color.Unspecified,
        )
    }
}

val LocalColors = staticCompositionLocalOf {
    AppColors.unspecified()
}

fun lightColors() = AppColors(
    white = Colors.Light.white,
    black = Colors.Light.black,
    label = Colors.Light.label,
    labelSecondary = Colors.Light.labelSecondary,
    labelTertiary = Colors.Light.labelTertiary,
    labelInverse = Colors.Light.labelInverse,
    divider = Colors.Light.divider,
    divider2 = Colors.Light.divider,
    fill = Colors.Light.fill,
    base = Colors.Light.base,
    baseSecondary = Colors.Light.baseSecondary,
    baseInverse = Colors.Light.baseInverse,
    nav = Colors.Light.nav,
    fog = Colors.Light.fog,
    fullscreen = Colors.Light.fullscreen,
    action = Colors.Light.action,
    actionSecondary = Colors.Light.actionSecondary,
    brand = Colors.Light.brand,
    success = Colors.Light.success,
    error = Colors.Light.error
)

fun darkColors() = AppColors(
    white = Colors.Dark.white,
    black = Colors.Dark.black,
    label = Colors.Dark.label,
    labelSecondary = Colors.Dark.labelSecondary,
    labelTertiary = Colors.Dark.labelTertiary,
    labelInverse = Colors.Dark.labelInverse,
    divider = Colors.Dark.divider,
    divider2 = Colors.Dark.divider2,
    fill = Colors.Dark.fill,
    base = Colors.Dark.base,
    baseSecondary = Colors.Dark.baseSecondary,
    baseInverse = Colors.Dark.baseInverse,
    nav = Colors.Dark.nav,
    fog = Colors.Dark.fog,
    fullscreen = Colors.Dark.fullscreen,
    action = Colors.Dark.action,
    actionSecondary = Colors.Dark.actionSecondary,
    brand = Colors.Dark.brand,
    success = Colors.Dark.success,
    error = Colors.Dark.error
)
