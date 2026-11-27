import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.core.os.LocaleListCompat
import java.util.Locale

@Composable
fun MainView(
    soundEnabled: Boolean = true,
    musicEnabled: Boolean = true,
    trophies: Int = 0,
    seenHudTour: Boolean = true,
    onHudTourCompleted: () -> Unit = {},
    onTrophyEarned: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onToggleMusic: () -> Unit = {},
    onExitApp: () -> Unit = {}
) {
    App(
        soundEnabled = soundEnabled,
        musicEnabled = musicEnabled,
        trophies = trophies,
        seenHudTour = seenHudTour,
        onHudTourCompleted = onHudTourCompleted,
        onTrophyEarned = onTrophyEarned,
        onToggleSound = onToggleSound,
        onToggleMusic = onToggleMusic,
        onToggleLanguage = {
            val appTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            val activeLang = if (appTags.isNotEmpty()) appTags else Locale.getDefault().language

            val nextLang = when {
                activeLang.startsWith("en") -> "ru"
                activeLang.startsWith("ru") -> "zh-CN"
                else -> "en"
            }
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(nextLang))
        },
        onExitApp = onExitApp
    )
}
