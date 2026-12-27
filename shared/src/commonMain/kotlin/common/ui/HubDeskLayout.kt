package common.ui

enum class HubDeskLayout(val storageKey: String) {
    NORMAL("normal"),
    COMPACT("compact");

    companion object {
        fun fromStorage(value: String?): HubDeskLayout =
            entries.firstOrNull { it.storageKey == value } ?: NORMAL
    }
}

// Use two columns on typical phones and up to four on larger displays.
// Keep a single readable card on very narrow screens.
internal fun compactDeskColumns(availableWidthDp: Float): Int =
    (availableWidthDp / 136f).toInt().coerceIn(1, 4)
