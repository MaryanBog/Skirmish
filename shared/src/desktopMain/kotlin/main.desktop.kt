import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import common.ui.HubDeskLayout
import java.util.prefs.Preferences

actual fun getPlatformName(): String = "Desktop"

@Composable
fun MainView() {
    val preferences = remember {
        runCatching { Preferences.userRoot().node("/com/lockrion/skirmish/desk") }.getOrNull()
    }
    val deskLayout = remember {
        mutableStateOf(HubDeskLayout.fromStorage(preferences?.get("desk_layout", null)))
    }
    App(
        deskLayout = deskLayout.value,
        onDeskLayoutChange = { layout ->
            deskLayout.value = layout
            runCatching {
                preferences?.put("desk_layout", layout.storageKey)
                preferences?.flush()
            }
        }
    )
}

@Preview
@Composable
fun AppPreview() {
    App()
}