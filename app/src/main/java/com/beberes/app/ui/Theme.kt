package com.beberes.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beberes.app.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Terang"),
    DARK("Gelap"),
}

/**
 * 5 palet warna baru + palet Teal lama yang bisa dipilih lewat Preferensi.
 * Tiap palet mengatur aksen utama sekaligus nuansa background/surface di mode Terang & Gelap.
 */
enum class AppPalette(
    val label: String,
    val previewPrimary: Color,
    val previewSurface: Color,
    val light: ColorScheme,
    val dark: ColorScheme,
) {
    OCEAN_INDIGO(
        label = "Ocean Indigo",
        previewPrimary = Color(0xFF4F46E5),
        previewSurface = Color(0xFFEEF2FF),
        light = lightColorScheme(
            primary = Color(0xFF4F46E5),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0E7FF),
            onPrimaryContainer = Color(0xFF1E1B4B),
            secondary = Color(0xFF475569),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFEEF2FF),
            onSecondaryContainer = Color(0xFF0F172A),
            background = Color(0xFFF6F8FC),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFEEF2F8),
            onSurfaceVariant = Color(0xFF5B677D),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = Color(0xFFE11D48),
            onError = Color.White,
            errorContainer = Color(0xFFFFE4E6),
            onErrorContainer = Color(0xFF9F1239),
            inverseSurface = Color(0xFF0F172A),
            inverseOnSurface = Color(0xFFF8FAFC),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF818CF8),
            onPrimary = Color(0xFF1E1B4B),
            primaryContainer = Color(0xFF312E81),
            onPrimaryContainer = Color(0xFFE0E7FF),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1B233A),
            onSecondaryContainer = Color(0xFFF8FAFC),
            background = Color(0xFF090D1A),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF11172B),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0xFF1B233A),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF475569),
            outlineVariant = Color(0xFF222C47),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519),
            errorContainer = Color(0xFF881337),
            onErrorContainer = Color(0xFFFFE4E6),
            inverseSurface = Color(0xFFF1F5F9),
            inverseOnSurface = Color(0xFF0F172A),
        ),
    ),

    TERRACOTTA_CREAM(
        label = "Terracotta Cream",
        previewPrimary = Color(0xFFD95D39),
        previewSurface = Color(0xFFF5EBE1),
        light = lightColorScheme(
            primary = Color(0xFFD95D39),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE6DD),
            onPrimaryContainer = Color(0xFF5C1D0C),
            secondary = Color(0xFF6B5B53),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF3ECE4),
            onSecondaryContainer = Color(0xFF231C18),
            background = Color(0xFFFAF6F0),
            onBackground = Color(0xFF231C18),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF231C18),
            surfaceVariant = Color(0xFFF2EAE1),
            onSurfaceVariant = Color(0xFF6E6058),
            outline = Color(0xFFD6C8BC),
            outlineVariant = Color(0xFFE7DDD3),
            error = Color(0xFFDC2626),
            onError = Color.White,
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = Color(0xFF991B1B),
            inverseSurface = Color(0xFF231C18),
            inverseOnSurface = Color(0xFFFAF6F0),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFF48C6B),
            onPrimary = Color(0xFF4A1608),
            primaryContainer = Color(0xFF632412),
            onPrimaryContainer = Color(0xFFFFE6DD),
            secondary = Color(0xFFB5A49B),
            onSecondary = Color(0xFF231C18),
            secondaryContainer = Color(0xFF2B221E),
            onSecondaryContainer = Color(0xFFF7F2EE),
            background = Color(0xFF130F0D),
            onBackground = Color(0xFFF5EFEA),
            surface = Color(0xFF1D1714),
            onSurface = Color(0xFFF5EFEA),
            surfaceVariant = Color(0xFF2A211D),
            onSurfaceVariant = Color(0xFFB5A49B),
            outline = Color(0xFF5C4E47),
            outlineVariant = Color(0xFF332924),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A),
            errorContainer = Color(0xFF7F1D1D),
            onErrorContainer = Color(0xFFFEE2E2),
            inverseSurface = Color(0xFFF5EFEA),
            inverseOnSurface = Color(0xFF1D1714),
        ),
    ),

    FOREST_SAGE(
        label = "Forest Sage",
        previewPrimary = Color(0xFF2E7D5B),
        previewSurface = Color(0xFFE3F2EA),
        light = lightColorScheme(
            primary = Color(0xFF2E7D5B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD5F2E3),
            onPrimaryContainer = Color(0xFF0A3B26),
            secondary = Color(0xFF4C6358),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE8F1EC),
            onSecondaryContainer = Color(0xFF13221B),
            background = Color(0xFFF4F8F5),
            onBackground = Color(0xFF13221B),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF13221B),
            surfaceVariant = Color(0xFFE7EFEA),
            onSurfaceVariant = Color(0xFF556B60),
            outline = Color(0xFFC2D4C9),
            outlineVariant = Color(0xFFDCE8E0),
            error = Color(0xFFE11D48),
            onError = Color.White,
            errorContainer = Color(0xFFFFE4E6),
            onErrorContainer = Color(0xFF9F1239),
            inverseSurface = Color(0xFF13221B),
            inverseOnSurface = Color(0xFFF4F8F5),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF6EE7B7),
            onPrimary = Color(0xFF063622),
            primaryContainer = Color(0xFF144932),
            onPrimaryContainer = Color(0xFFD5F2E3),
            secondary = Color(0xFF98B0A4),
            onSecondary = Color(0xFF13221B),
            secondaryContainer = Color(0xFF1B2B23),
            onSecondaryContainer = Color(0xFFECF5F0),
            background = Color(0xFF0A120E),
            onBackground = Color(0xFFECF5F0),
            surface = Color(0xFF111D17),
            onSurface = Color(0xFFECF5F0),
            surfaceVariant = Color(0xFF1A2B23),
            onSurfaceVariant = Color(0xFF98B0A4),
            outline = Color(0xFF42594E),
            outlineVariant = Color(0xFF21362C),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519),
            errorContainer = Color(0xFF881337),
            onErrorContainer = Color(0xFFFFE4E6),
            inverseSurface = Color(0xFFECF5F0),
            inverseOnSurface = Color(0xFF111D17),
        ),
    ),

    AMETHYST_PLUM(
        label = "Amethyst Plum",
        previewPrimary = Color(0xFF7C3AED),
        previewSurface = Color(0xFFEDE9FE),
        light = lightColorScheme(
            primary = Color(0xFF7C3AED),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE9FE),
            onPrimaryContainer = Color(0xFF2E1065),
            secondary = Color(0xFF5E5473),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF1ECF9),
            onSecondaryContainer = Color(0xFF1B1429),
            background = Color(0xFFF8F6FC),
            onBackground = Color(0xFF1B1429),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1B1429),
            surfaceVariant = Color(0xFFEFEAF7),
            onSurfaceVariant = Color(0xFF655B7A),
            outline = Color(0xFFD2C9E3),
            outlineVariant = Color(0xFFE5DEF2),
            error = Color(0xFFE11D48),
            onError = Color.White,
            errorContainer = Color(0xFFFFE4E6),
            onErrorContainer = Color(0xFF9F1239),
            inverseSurface = Color(0xFF1B1429),
            inverseOnSurface = Color(0xFFF8F6FC),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFC4B5FD),
            onPrimary = Color(0xFF2E1065),
            primaryContainer = Color(0xFF4C1D95),
            onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = Color(0xFFA89EC0),
            onSecondary = Color(0xFF1B1429),
            secondaryContainer = Color(0xFF231B36),
            onSecondaryContainer = Color(0xFFF4F0FA),
            background = Color(0xFF0D0A17),
            onBackground = Color(0xFFF4F0FA),
            surface = Color(0xFF161126),
            onSurface = Color(0xFFF4F0FA),
            surfaceVariant = Color(0xFF221A38),
            onSurfaceVariant = Color(0xFFA89EC0),
            outline = Color(0xFF4F4469),
            outlineVariant = Color(0xFF2A2145),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519),
            errorContainer = Color(0xFF881337),
            onErrorContainer = Color(0xFFFFE4E6),
            inverseSurface = Color(0xFFF4F0FA),
            inverseOnSurface = Color(0xFF161126),
        ),
    ),

    MONOCHROME_INK(
        label = "Monochrome Ink",
        previewPrimary = Color(0xFF18181B),
        previewSurface = Color(0xFFE4E4E7),
        light = lightColorScheme(
            primary = Color(0xFF18181B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE4E4E7),
            onPrimaryContainer = Color(0xFF09090B),
            secondary = Color(0xFF52525B),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF4F4F5),
            onSecondaryContainer = Color(0xFF18181B),
            background = Color(0xFFFAFAFA),
            onBackground = Color(0xFF09090B),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF09090B),
            surfaceVariant = Color(0xFFF4F4F5),
            onSurfaceVariant = Color(0xFF71717A),
            outline = Color(0xFFD4D4D8),
            outlineVariant = Color(0xFFE4E4E7),
            error = Color(0xFFE11D48),
            onError = Color.White,
            errorContainer = Color(0xFFFFE4E6),
            onErrorContainer = Color(0xFF9F1239),
            inverseSurface = Color(0xFF18181B),
            inverseOnSurface = Color(0xFFFAFAFA),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFF4F4F5),
            onPrimary = Color(0xFF09090B),
            primaryContainer = Color(0xFF27272A),
            onPrimaryContainer = Color(0xFFFAFAFA),
            secondary = Color(0xFFA1A1AA),
            onSecondary = Color(0xFF09090B),
            secondaryContainer = Color(0xFF1F1F23),
            onSecondaryContainer = Color(0xFFFAFAFA),
            background = Color(0xFF09090B),
            onBackground = Color(0xFFFAFAFA),
            surface = Color(0xFF121215),
            onSurface = Color(0xFFFAFAFA),
            surfaceVariant = Color(0xFF1E1E22),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF3F3F46),
            outlineVariant = Color(0xFF27272A),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519),
            errorContainer = Color(0xFF881337),
            onErrorContainer = Color(0xFFFFE4E6),
            inverseSurface = Color(0xFFFAFAFA),
            inverseOnSurface = Color(0xFF09090B),
        ),
    ),

    TEAL_SLATE(
        label = "Teal Slate",
        previewPrimary = Color(0xFF0D9488),
        previewSurface = Color(0xFFCCFBF1),
        light = lightColorScheme(
            primary = Color(0xFF0D9488),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFCCFBF1),
            onPrimaryContainer = Color(0xFF115E59),
            secondary = Color(0xFF475569),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF1F5F9),
            onSecondaryContainer = Color(0xFF0F172A),
            background = Color(0xFFF8FAFC),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = Color(0xFFE11D48),
            onError = Color.White,
            errorContainer = Color(0xFFFFE4E6),
            onErrorContainer = Color(0xFF9F1239),
            inverseSurface = Color(0xFF0F172A),
            inverseOnSurface = Color(0xFFF8FAFC),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF2DD4BF),
            onPrimary = Color(0xFF042F2E),
            primaryContainer = Color(0xFF134E4A),
            onPrimaryContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = Color(0xFFF8FAFC),
            background = Color(0xFF0B1120),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF141C2F),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF475569),
            outlineVariant = Color(0xFF1E293B),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519),
            errorContainer = Color(0xFF881337),
            onErrorContainer = Color(0xFFFFE4E6),
            inverseSurface = Color(0xFFF1F5F9),
            inverseOnSurface = Color(0xFF0F172A),
        ),
    ),
}

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BeberesTheme(
    palette: AppPalette = AppPalette.OCEAN_INDIGO,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) palette.dark else palette.light,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

data class CategoryVisual(val icon: ImageVector, val tint: Color, val bg: Color)

@Composable
fun categoryVisual(specId: String): CategoryVisual {
    val cs = MaterialTheme.colorScheme
    fun styled(icon: ImageVector, accent: Color) = CategoryVisual(icon, accent, accent.copy(alpha = 0.14f))
    return when (specId) {
        "duplicates" -> styled(Icons.Rounded.FileCopy, Color(0xFFE11D48))
        "near_dup" -> styled(Icons.Rounded.ContentCopy, Color(0xFFD97706))
        "screenshots" -> styled(Icons.Rounded.Screenshot, Color(0xFF2563EB))
        "screenrec" -> styled(Icons.Rounded.Videocam, Color(0xFF7C3AED))
        "blurry" -> styled(Icons.Rounded.BlurOn, Color(0xFFEA580C))
        "dark" -> styled(Icons.Rounded.DarkMode, Color(0xFF64748B))
        "big_video" -> styled(Icons.Rounded.Videocam, Color(0xFF9333EA))
        "big_any" -> styled(Icons.Rounded.MonitorWeight, Color(0xFF0891B2)) // Ganti manual di sini (mis. Icons.Rounded.Scale atau painterResource)
        "whatsapp" -> styled(Icons.Rounded.ChatBubbleOutline, Color(0xFF16A34A))
        "camera" -> CategoryVisual(Icons.Rounded.PhotoCamera, cs.primary, cs.primaryContainer)
        "download" -> styled(Icons.Rounded.Download, Color(0xFF4F46E5))
        "all_media" -> CategoryVisual(Icons.Rounded.FolderCopy, cs.primary, cs.primaryContainer)
        "all_image" -> styled(Icons.Rounded.PhotoLibrary, Color(0xFF0284C7))
        "all_video" -> styled(Icons.Rounded.VideoLibrary, Color(0xFFE11D48))
        "all_audio" -> styled(Icons.Rounded.Audiotrack, Color(0xFF059669))
        "documents" -> styled(Icons.Rounded.Description, Color(0xFF2563EB))
        "archives" -> styled(Icons.Rounded.FolderZip, Color(0xFFD97706))
        "all_files" -> styled(Icons.Rounded.InsertDriveFile, Color(0xFF64748B))
        "quick" -> CategoryVisual(Icons.Rounded.AutoAwesome, cs.primary, cs.primaryContainer)
        else -> styled(Icons.Rounded.Folder, Color(0xFF64748B))
    }
}
