import common.ui.HubDeskLayout
import common.ui.compactDeskColumns
import kotlin.test.Test
import kotlin.test.assertEquals

class HubDeskLayoutTest {
    @Test
    fun storageValuesRoundTripAndDefaultToNormal() {
        assertEquals(HubDeskLayout.NORMAL, HubDeskLayout.fromStorage(null))
        assertEquals(HubDeskLayout.NORMAL, HubDeskLayout.fromStorage("unknown"))
        HubDeskLayout.entries.forEach { layout ->
            assertEquals(layout, HubDeskLayout.fromStorage(layout.storageKey))
        }
    }

    @Test
    fun compactGridAdaptsToAvailableWidth() {
        assertEquals(1, compactDeskColumns(240f))
        assertEquals(2, compactDeskColumns(296f))
        assertEquals(2, compactDeskColumns(336f))
        assertEquals(3, compactDeskColumns(450f))
        assertEquals(4, compactDeskColumns(600f))
        assertEquals(4, compactDeskColumns(1200f))
    }
}
