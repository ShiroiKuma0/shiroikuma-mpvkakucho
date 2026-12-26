package app.marlboroadvance.mpvex.shiroikuma

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.marlboroadvance.mpvex.MainActivity
import app.marlboroadvance.mpvex.shiroikuma.sk.SkLanguage
import app.marlboroadvance.mpvex.shiroikuma.sk.SkToastHost
import app.marlboroadvance.mpvex.shiroikuma.sk.SkUiScreen
import app.marlboroadvance.mpvex.ui.theme.MpvexTheme

/**
 * The 白い熊 mpv拡張 UI page on its own, over the player: holding the player's ⋮ opens it, and Back
 * returns to the video where it was. Inside the browser the page is a screen of the navigation
 * instead ([ShiroikumaUiScreen]).
 */
class SkUiActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(SkLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MpvexTheme {
                Surface {
                    Box(Modifier.fillMaxSize().systemBarsPadding()) {
                        SkUiScreen(
                            onBack = { finish() },
                            onOpenAppSettings = {
                                // On top of this page, as one more screen: what is under the page — the
                                // player, or the list — stays as it is, and Back from the settings
                                // comes back here.
                                startActivity(
                                    Intent(this@SkUiActivity, MainActivity::class.java)
                                        .putExtra(MainActivity.EXTRA_OPEN, MainActivity.OPEN_SETTINGS),
                                )
                            },
                        )
                        SkToastHost()
                    }
                }
            }
        }
    }

    companion object {
        fun open(context: Context) = context.startActivity(Intent(context, SkUiActivity::class.java))
    }
}
