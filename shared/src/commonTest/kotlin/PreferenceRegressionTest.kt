import common.persistence.HubDeskPreferences
import common.persistence.HubModulePreferences
import common.persistence.TrophyPersistence
import common.ui.HubDeskLayout
import common.ui.HubGameType
import kotlin.test.*

class PreferenceRegressionTest {
    private class Stores(var legacy: Int = 0, var backup: Int = 0) {
        var failLegacy = false
        var failBackup = false
        var errors = 0
        fun open() = TrophyPersistence(
            readLegacy = { legacy },
            readBackup = { backup },
            writeLegacy = { if (failLegacy) false else { legacy = it; true } },
            writeBackup = { if (failBackup) false else { backup = it; true } },
            onWriteFailure = { errors++ }
        )
    }

    @Test fun trophyMigrationAndRestartNeverLoseProgress() {
        val stores = Stores(legacy = 14)
        assertEquals(14, stores.open().restore())
        assertEquals(14, stores.backup)
        assertEquals(15, stores.open().earn(14))
        assertEquals(15, stores.legacy)
        assertEquals(15, stores.open().restore())
        stores.legacy = 2
        assertEquals(15, stores.open().restore())
        assertEquals(15, stores.legacy)
        assertEquals(16, stores.open().earn(0))
    }

    @Test fun trophyRecoversFromEitherFailedWrite() {
        val stores = Stores(6, 6)
        stores.failBackup = true
        assertEquals(7, stores.open().earn(6))
        assertEquals(7, stores.legacy)
        assertEquals(6, stores.backup)
        assertEquals(1, stores.errors)
        stores.failBackup = false
        assertEquals(7, stores.open().restore())
        stores.failLegacy = true
        assertEquals(8, stores.open().earn(7))
        assertEquals(8, stores.backup)
        assertEquals(7, stores.legacy)
        stores.failLegacy = false
        assertEquals(8, stores.open().restore())
        assertEquals(8, stores.legacy)
        assertEquals(2, stores.errors)
    }

    @Test fun trophyCountCannotUnderflowOrOverflow() {
        val invalid = Stores(-20, -1)
        assertEquals(0, invalid.open().restore())
        val max = Stores(Int.MAX_VALUE, 0)
        assertEquals(Int.MAX_VALUE, max.open().earn(Int.MAX_VALUE))
        assertEquals(Int.MAX_VALUE, max.backup)
    }

    @Test fun modulesKeepSelectionAndNeverHideAllGames() {
        val games = HubGameType.entries.toSet()
        val store = mutableMapOf<String, Boolean>()
        assertEquals(games, HubModulePreferences.restore { key, default -> store[key] ?: default })
        val selected = games.take(2).toSet()
        store.putAll(assertNotNull(HubModulePreferences.encode(selected)))
        assertEquals(games.map { "module_${it.name}" }.toSet(), store.keys)
        assertEquals(selected, HubModulePreferences.restore { key, default -> store[key] ?: default })
        assertNull(HubModulePreferences.encode(emptySet()))
        assertEquals(selected, HubModulePreferences.restore { key, default -> store[key] ?: default })
        assertEquals(games, HubModulePreferences.restore { _, _ -> false })
    }

    @Test fun compactDeskSelectionSurvivesReopeningSettings() {
        val store = mutableMapOf<String, String>()
        assertEquals(HubDeskLayout.NORMAL, HubDeskPreferences.restore { store[it] })
        HubDeskPreferences.save(HubDeskLayout.COMPACT) { key, value -> store[key] = value }
        assertEquals("compact", store["desk_layout"])
        assertEquals(HubDeskLayout.COMPACT, HubDeskPreferences.restore { store[it] })
        HubDeskPreferences.save(HubDeskLayout.NORMAL) { key, value -> store[key] = value }
        assertEquals(HubDeskLayout.NORMAL, HubDeskPreferences.restore { store[it] })
    }
}
