package app.marlboroadvance.mpvex.shiroikuma.sk

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// The app's widgets read their roles themselves. This file feeds Material's own scheme from the
// roles as well, so that a Material widget used as it comes (a slider, a text field) is never
// drawn in Material's colours.

private fun c(role: SkRole) = SkUi.color(role)

/** Material's colour scheme, every slot from a role. */
fun skColorScheme(): ColorScheme = scheme()

private fun scheme(): ColorScheme = darkColorScheme(
    primary = c(SkRole.ACCENT), onPrimary = c(SkRole.GROUND),
    primaryContainer = c(SkRole.SELECTED_GROUND), onPrimaryContainer = c(SkRole.SELECTED_TEXT),
    inversePrimary = c(SkRole.GROUND),
    secondary = c(SkRole.ACCENT), onSecondary = c(SkRole.GROUND),
    secondaryContainer = c(SkRole.SELECTED_GROUND), onSecondaryContainer = c(SkRole.SELECTED_TEXT),
    tertiary = c(SkRole.ACCENT), onTertiary = c(SkRole.GROUND),
    tertiaryContainer = c(SkRole.SELECTED_GROUND), onTertiaryContainer = c(SkRole.SELECTED_TEXT),
    background = c(SkRole.GROUND), onBackground = c(SkRole.TEXT_BODY),
    surface = c(SkRole.GROUND), onSurface = c(SkRole.TEXT_BODY),
    surfaceVariant = c(SkRole.CARD_GROUND), onSurfaceVariant = c(SkRole.TEXT_NOTE),
    surfaceTint = androidx.compose.ui.graphics.Color.Transparent,
    inverseSurface = c(SkRole.ACCENT), inverseOnSurface = c(SkRole.GROUND),
    error = c(SkRole.WARNING), onError = c(SkRole.GROUND),
    errorContainer = c(SkRole.GROUND), onErrorContainer = c(SkRole.WARNING),
    outline = c(SkRole.FIELD_FRAME), outlineVariant = c(SkRole.LIST_DIVIDER),
    scrim = c(SkRole.GROUND),
    surfaceBright = c(SkRole.CARD_GROUND), surfaceDim = c(SkRole.GROUND),
    surfaceContainerLowest = c(SkRole.GROUND), surfaceContainerLow = c(SkRole.CARD_GROUND),
    surfaceContainer = c(SkRole.CARD_GROUND), surfaceContainerHigh = c(SkRole.CARD_GROUND),
    surfaceContainerHighest = c(SkRole.CARD_GROUND),
)

private fun TextStyle.sk(family: FontFamily, weight: Int, scale: Float) = copy(
    fontFamily = family, fontWeight = FontWeight(weight.coerceIn(100, 900)),
    fontSize = fontSize * scale, lineHeight = lineHeight * scale,
)

private fun Typography.sk(text: FontFamily, heading: FontFamily, textWeight: Int, headingWeight: Int, scale: Float) = Typography(
    displayLarge = displayLarge.sk(heading, headingWeight, scale), displayMedium = displayMedium.sk(heading, headingWeight, scale),
    displaySmall = displaySmall.sk(heading, headingWeight, scale),
    headlineLarge = headlineLarge.sk(heading, headingWeight, scale), headlineMedium = headlineMedium.sk(heading, headingWeight, scale),
    headlineSmall = headlineSmall.sk(heading, headingWeight, scale),
    titleLarge = titleLarge.sk(heading, headingWeight, scale), titleMedium = titleMedium.sk(heading, headingWeight, scale),
    titleSmall = titleSmall.sk(heading, headingWeight, scale),
    bodyLarge = bodyLarge.sk(text, textWeight, scale), bodyMedium = bodyMedium.sk(text, textWeight, scale),
    bodySmall = bodySmall.sk(text, textWeight, scale),
    labelLarge = labelLarge.sk(text, textWeight, scale), labelMedium = labelMedium.sk(text, textWeight, scale),
    labelSmall = labelSmall.sk(text, textWeight, scale),
)

/** The app in its roles: colours, type, and the marks of a text selection. Rebuilt when a role changes. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SkTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    SkUi.init(context)
    SkUi.spoken = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val revision = SkUi.revision
    val scheme = remember(revision) { scheme() }
    val type = remember(revision) {
        Typography().sk(
            SkFonts.family(context, SkUi.font(SkFont.TEXT)), SkFonts.family(context, SkUi.font(SkFont.HEADING)),
            SkUi.size(SkSize.TEXT_WEIGHT), SkUi.size(SkSize.HEADING_WEIGHT), SkUi.size(SkSize.TEXT_SCALE) / 100f,
        )
    }
    val selection = remember(revision) { TextSelectionColors(handleColor = c(SkRole.SELECTION_HANDLE), backgroundColor = c(SkRole.SELECTED_GROUND)) }
    MaterialTheme(colorScheme = scheme, typography = type) {
        CompositionLocalProvider(
            LocalTextSelectionColors provides selection,
            // A press answers in the accent at 30 %.
            androidx.compose.material3.LocalRippleConfiguration provides androidx.compose.material3.RippleConfiguration(c(SkRole.ACCENT), androidx.compose.material.ripple.RippleAlpha(0.3f, 0.3f, 0.3f, 0.3f)),
            LocalContentColor provides c(SkRole.TEXT_BODY),
            content = content,
        )
    }
}

/** The page's fonts, weights and text scale over [base]: what the app's own theme hands to MaterialTheme. */
fun skTypography(context: android.content.Context, base: Typography): Typography = base.sk(
    SkFonts.family(context, SkUi.font(SkFont.TEXT)), SkFonts.family(context, SkUi.font(SkFont.HEADING)),
    SkUi.size(SkSize.TEXT_WEIGHT), SkUi.size(SkSize.HEADING_WEIGHT), SkUi.size(SkSize.TEXT_SCALE) / 100f,
)

/** What SkTheme adds around MaterialTheme: the selection marks, the ripple and the content colour, all from roles. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SkLocals(content: @Composable () -> Unit) {
    val revision = SkUi.revision
    val selection = remember(revision) { TextSelectionColors(handleColor = c(SkRole.SELECTION_HANDLE), backgroundColor = c(SkRole.SELECTED_GROUND)) }
    CompositionLocalProvider(
        LocalTextSelectionColors provides selection,
        androidx.compose.material3.LocalRippleConfiguration provides androidx.compose.material3.RippleConfiguration(c(SkRole.ACCENT), androidx.compose.material.ripple.RippleAlpha(0.3f, 0.3f, 0.3f, 0.3f)),
        content = content,
    )
}
