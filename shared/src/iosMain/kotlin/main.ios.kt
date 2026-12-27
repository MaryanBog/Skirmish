import androidx.compose.ui.window.ComposeUIViewController
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import common.ui.HubDeskLayout
import platform.Foundation.NSUserDefaults

actual fun getPlatformName(): String = "iOS"

fun MainViewController() = ComposeUIViewController {
    val preferences = remember { NSUserDefaults.standardUserDefaults }
    val deskLayout = remember {
        mutableStateOf(HubDeskLayout.fromStorage(preferences.stringForKey("skirmish_desk_layout")))
    }
    App(
        deskLayout = deskLayout.value,
        onDeskLayoutChange = { layout ->
            deskLayout.value = layout
            preferences.setObject(layout.storageKey, forKey = "skirmish_desk_layout")
        }
    )
}