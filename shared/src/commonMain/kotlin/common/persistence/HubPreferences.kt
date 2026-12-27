package common.persistence

import common.ui.HubDeskLayout
import common.ui.HubGameType

/** Shared policy; Android supplies the existing SharedPreferences stores. */
class TrophyPersistence(
    private val readLegacy: () -> Int,
    private val readBackup: () -> Int,
    private val writeLegacy: (Int) -> Boolean,
    private val writeBackup: (Int) -> Boolean,
    private val onWriteFailure: () -> Unit = {}
) {
    fun restore(): Int = maxOf(0, readLegacy(), readBackup()).also(::persist)

    fun earn(current: Int): Int {
        val highest = maxOf(0, current, readLegacy(), readBackup())
        return (if (highest < Int.MAX_VALUE) highest + 1 else highest).also(::persist)
    }

    private fun persist(count: Int) {
        // Always attempt both writes, including when one store fails.
        val backupSaved = writeBackup(count)
        val legacySaved = writeLegacy(count)
        if (!backupSaved || !legacySaved) onWriteFailure()
    }
}

object HubModulePreferences {
    private val allGames = HubGameType.entries.toSet()

    fun restore(readBoolean: (String, Boolean) -> Boolean): Set<HubGameType> =
        allGames.filter { readBoolean("module_${it.name}", true) }.toSet().ifEmpty { allGames }

    fun encode(games: Set<HubGameType>): Map<String, Boolean>? =
        if (games.isEmpty()) null else allGames.associate { "module_${it.name}" to (it in games) }
}

object HubDeskPreferences {
    const val KEY = "desk_layout"

    fun restore(readString: (String) -> String?): HubDeskLayout =
        HubDeskLayout.fromStorage(readString(KEY))

    fun save(layout: HubDeskLayout, writeString: (String, String) -> Unit) {
        writeString(KEY, layout.storageKey)
    }
}
