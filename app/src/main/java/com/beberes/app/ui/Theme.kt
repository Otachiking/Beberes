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

private val LightColors = lightColorScheme(
    primary = Color(0xFF0D9488),          // Modern Teal 600
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1), // Teal 100
    onPrimaryContainer = Color(0xFF115E59),
    secondary = Color(0xFF475569),        // Slate 600
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F5F9),
    onSecondaryContainer = Color(0xFF0F172A),
    background = Color(0xFFF8FAFC),       // Slate 50
    onBackground = Color(0xFF0F172A),     // Slate 900
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),   // Slate 100
    onSurfaceVariant = Color(0xFF64748B), // Slate 500
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),            // Rose 600
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF9F1239),
    inverseSurface = Color(0xFF0F172A),
    inverseOnSurface = Color(0xFFF8FAFC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),          // Teal 400
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF134E4A),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFF8FAFC),
    background = Color(0xFF0B1120),       // Deep Slate
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF141C2F),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFFB7185),            // Rose 400
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF881337),
    onErrorContainer = Color(0xFFFFE4E6),
    inverseSurface = Color(0xFFF1F5F9),
    inverseOnSurface = Color(0xFF0F172A),
)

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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

data class CategoryVisual(val icon: ImageVector, val tint: Color, val bg: Color)

fun categoryVisual(specId: String): CategoryVisual = when (specId) {
    "duplicates" -> CategoryVisual(Icons.Rounded.FileCopy, Color(0xFFE11D48), Color(0xFFFFE4E6))
    "near_dup" -> CategoryVisual(Icons.Rounded.ContentCopy, Color(0xFFD97706), Color(0xFFFEF3C7))
    "screenshots" -> CategoryVisual(Icons.Rounded.Screenshot, Color(0xFF2563EB), Color(0xFFDBEAFE))
    "screenrec" -> CategoryVisual(Icons.Rounded.Videocam, Color(0xFF7C3AED), Color(0xFFEDE9FE))
    "blurry" -> CategoryVisual(Icons.Rounded.BlurOn, Color(0xFFEA580C), Color(0xFFFFEDD5))
    "dark" -> CategoryVisual(Icons.Rounded.DarkMode, Color(0xFF475569), Color(0xFFE2E8F0))
    "big_video" -> CategoryVisual(Icons.Rounded.Videocam, Color(0xFF9333EA), Color(0xFFF3E8FF))
    "big_any" -> CategoryVisual(Icons.Rounded.MonitorWeight, Color(0xFF0891B2), Color(0xFFCFFAFE)) // Ganti manual di sini (mis. Icons.Rounded.Scale atau painterResource)
    "whatsapp" -> CategoryVisual(Icons.Rounded.ChatBubbleOutline, Color(0xFF16A34A), Color(0xFFDCFCE7))
    "camera" -> CategoryVisual(Icons.Rounded.PhotoCamera, Color(0xFF0D9488), Color(0xFFCCFBF1))
    "download" -> CategoryVisual(Icons.Rounded.Download, Color(0xFF4F46E5), Color(0xFFE0E7FF))
    "all_media" -> CategoryVisual(Icons.Rounded.FolderCopy, Color(0xFF0D9488), Color(0xFFCCFBF1))
    "all_image" -> CategoryVisual(Icons.Rounded.PhotoLibrary, Color(0xFF0284C7), Color(0xFFE0F2FE))
    "all_video" -> CategoryVisual(Icons.Rounded.VideoLibrary, Color(0xFFE11D48), Color(0xFFFFE4E6))
    "all_audio" -> CategoryVisual(Icons.Rounded.Audiotrack, Color(0xFF059669), Color(0xFFD1FAE5))
    "documents" -> CategoryVisual(Icons.Rounded.Description, Color(0xFF2563EB), Color(0xFFDBEAFE))
    "archives" -> CategoryVisual(Icons.Rounded.FolderZip, Color(0xFFD97706), Color(0xFFFEF3C7))
    "all_files" -> CategoryVisual(Icons.Rounded.InsertDriveFile, Color(0xFF64748B), Color(0xFFE2E8F0))
    "quick" -> CategoryVisual(Icons.Rounded.AutoAwesome, Color(0xFF0D9488), Color(0xFFCCFBF1))
    else -> CategoryVisual(Icons.Rounded.Folder, Color(0xFF475569), Color(0xFFF1F5F9))
}
