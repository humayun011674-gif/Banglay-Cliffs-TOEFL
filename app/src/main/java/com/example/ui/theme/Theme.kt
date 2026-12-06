package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class StudyBlockPalette(
    val storyBg: Color,
    val storyBar: Color,
    val causeEffectBg: Color,
    val causeEffectBar: Color,
    val neuralWebBg: Color,
    val neuralWebBar: Color,
    val mnemonicBg: Color,
    val mnemonicBar: Color,
    val confusionBg: Color,
    val confusionBar: Color,
    val examRadarBg: Color,
    val examRadarBar: Color,
    val retrievalBg: Color,
    val retrievalBar: Color,
    val quickRevisionBg: Color,
    val quickRevisionBorder: Color,
    val classNoteBg: Color,
    val classNoteBar: Color,
    val hairline: Color
)

private val LightStudyBlockPalette = StudyBlockPalette(
    storyBg = StoryBgLight,
    storyBar = StoryBarLight,
    causeEffectBg = CauseEffectBgLight,
    causeEffectBar = CauseEffectBarLight,
    neuralWebBg = NeuralWebBgLight,
    neuralWebBar = NeuralWebBarLight,
    mnemonicBg = MnemonicBgLight,
    mnemonicBar = MnemonicBarLight,
    confusionBg = ConfusionBgLight,
    confusionBar = ConfusionBarLight,
    examRadarBg = ExamRadarBgLight,
    examRadarBar = ExamRadarBarLight,
    retrievalBg = RetrievalBgLight,
    retrievalBar = RetrievalBarLight,
    quickRevisionBg = QuickRevisionBgLight,
    quickRevisionBorder = QuickRevisionBorderLight,
    classNoteBg = ClassNoteBgLight,
    classNoteBar = ClassNoteBarLight,
    hairline = EditorialBorder
)

private val DarkStudyBlockPalette = StudyBlockPalette(
    storyBg = StoryBgDark,
    storyBar = StoryBarDark,
    causeEffectBg = CauseEffectBgDark,
    causeEffectBar = CauseEffectBarDark,
    neuralWebBg = NeuralWebBgDark,
    neuralWebBar = NeuralWebBarDark,
    mnemonicBg = MnemonicBgDark,
    mnemonicBar = MnemonicBarDark,
    confusionBg = ConfusionBgDark,
    confusionBar = ConfusionBarDark,
    examRadarBg = ExamRadarBgDark,
    examRadarBar = ExamRadarBarDark,
    retrievalBg = RetrievalBgDark,
    retrievalBar = RetrievalBarDark,
    quickRevisionBg = QuickRevisionBgDark,
    quickRevisionBorder = QuickRevisionBorderDark,
    classNoteBg = ClassNoteBgDark,
    classNoteBar = ClassNoteBarDark,
    hairline = DarkInkBorder
)

val LocalStudyBlockPalette = staticCompositionLocalOf { LightStudyBlockPalette }

private val EditorialLightColorScheme = lightColorScheme(
    primary = AcademicNavy,
    onPrimary = Color.White,
    primaryContainer = AcademicNavyContainer,
    onPrimaryContainer = AcademicNavy,
    secondary = DeepTeal,
    onSecondary = Color.White,
    secondaryContainer = DeepTealContainer,
    onSecondaryContainer = DeepTeal,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = EditorialPaper,
    onBackground = InkCharcoal,
    surface = EditorialSheet,
    onSurface = InkCharcoal,
    surfaceVariant = EditorialParchment,
    onSurfaceVariant = InkMuted,
    outline = EditorialBorder,
    error = ConfusionBarLight,
    onError = Color.White,
    errorContainer = ConfusionBgLight,
    onErrorContainer = Color(0xFF991B1B)
)

private val EditorialDarkColorScheme = darkColorScheme(
    primary = DarkNavyAccent,
    onPrimary = Color(0xFF0E1B2E),
    primaryContainer = Color(0xFF213654),
    onPrimaryContainer = Color(0xFFE0ECFF),
    secondary = DarkTealAccent,
    onSecondary = Color(0xFF072B27),
    secondaryContainer = Color(0xFF143D39),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = DarkAmberAccent,
    onTertiary = Color(0xFF332005),
    tertiaryContainer = Color(0xFF47300C),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = DarkInkCanvas,
    onBackground = DarkInkText,
    surface = DarkInkSurface,
    onSurface = DarkInkText,
    surfaceVariant = DarkInkContainer,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkInkBorder,
    error = ConfusionBarDark,
    onError = Color(0xFF3B090B),
    errorContainer = ConfusionBgDark,
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun NeuralWebTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EditorialDarkColorScheme else EditorialLightColorScheme
    val blockPalette = if (darkTheme) DarkStudyBlockPalette else LightStudyBlockPalette

    CompositionLocalProvider(LocalStudyBlockPalette provides blockPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
