package app.marlboroadvance.mpvex.shiroikuma

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.marlboroadvance.mpvex.presentation.Screen
import app.marlboroadvance.mpvex.shiroikuma.sk.SkToastHost
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUiScreen
import app.marlboroadvance.mpvex.ui.preferences.PreferencesScreen
import app.marlboroadvance.mpvex.ui.utils.LocalBackStack
import kotlinx.serialization.Serializable

/**
 * "白い熊 mpv拡張 UI" — the one page that holds every setting of the look, reached from Settings,
 * by holding the settings cog of a browser screen, and by holding the ⋮ of the player.
 * The page itself is [SkUiScreen]; this is its place in the app's navigation.
 */
@Serializable
object ShiroikumaUiScreen : Screen {
    @Composable
    override fun Content() {
        val backstack = LocalBackStack.current
        Box(Modifier.fillMaxSize().systemBarsPadding()) {
            SkUiScreen(
                onBack = { backstack.removeLastOrNull() },
                onOpenAppSettings = { backstack.add(PreferencesScreen) },
            )
            SkToastHost()
        }
    }
}
