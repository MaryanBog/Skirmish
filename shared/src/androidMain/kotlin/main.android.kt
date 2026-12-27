import android.content.Context
import common.persistence.HubDeskPreferences
import common.ui.HubGameType
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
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
    visibleGames: Set<HubGameType> = HubGameType.entries.toSet(),
    onVisibleGamesChange: (Set<HubGameType>) -> Unit = {},
    appVersion: String = "2.3",
    onExitApp: () -> Unit = {}
) {
    // Separate preference: no changes to the existing trophy or module storage.
    val appContext = LocalContext.current.applicationContext
    val deskPreferences = remember(appContext) {
        appContext.getSharedPreferences("skirmish_desk_settings", Context.MODE_PRIVATE)
    }
    val deskLayout = remember(deskPreferences) {
        mutableStateOf(HubDeskPreferences.restore { deskPreferences.getString(it, null) })
    }
    App(
        soundEnabled = soundEnabled,
        musicEnabled = musicEnabled,
        trophies = trophies,
        seenHudTour = seenHudTour,
        onHudTourCompleted = onHudTourCompleted,
        onTrophyEarned = onTrophyEarned,
        onToggleSound = onToggleSound,
        onToggleMusic = onToggleMusic,
        visibleGames = visibleGames,
        onVisibleGamesChange = onVisibleGamesChange,
        appVersion = appVersion,
        deskLayout = deskLayout.value,
        onDeskLayoutChange = { layout ->
            deskLayout.value = layout
            HubDeskPreferences.save(layout) { key, value ->
                deskPreferences.edit().putString(key, value).apply()
            }
        },
        onSelectLanguage = { tag -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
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
