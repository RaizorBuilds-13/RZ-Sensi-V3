package com.example

import com.example.data.device.DeviceCatalog
import com.example.domain.model.FormFactor
import com.example.domain.model.SpecVerification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceCatalogTest {

    @Test
    fun `mandatory phone and tablet models exist with accurate specifications`() {
        val tabA9 = DeviceCatalog.devices.find { it.modelCode == "SM-X216B" }
        val honorX5b = DeviceCatalog.devices.find { it.brand == "Honor" && it.modelName == "X5b" }
        val spark30 = DeviceCatalog.devices.find { it.brand == "Tecno" && it.modelName == "Spark 30" }
        val oppoA53 = DeviceCatalog.devices.find { it.brand == "Oppo" && it.modelName == "A53" }

        assertNotNull(tabA9)
        assertEquals(FormFactor.TABLET, tabA9!!.formFactor)
        assertEquals(11.0, tabA9.displaySizeInches, 0.01)
        assertNull("Unpublished touch rate must not be fabricated", tabA9.touchSamplingHz)

        assertNotNull(honorX5b)
        assertEquals(SpecVerification.VERIFIED, honorX5b!!.verification)

        assertNotNull(spark30)
        assertEquals(1080, spark30!!.screenWidthPx)

        assertNotNull(oppoA53)
        assertEquals(120, oppoA53!!.touchSamplingHz)
    }

    @Test
    fun `search and hardware matcher resolve exact and partial queries`() {
        val tabResults = DeviceCatalog.searchDevices(query = "SM-X216B")
        assertEquals(1, tabResults.size)
        assertEquals("Galaxy Tab A9+ 5G", tabResults.first().modelName)

        val tablets = DeviceCatalog.searchDevices(query = "", formFactorFilter = FormFactor.TABLET)
        assertTrue(tablets.size >= 5)

        val (matched, _) = DeviceCatalog.matchDetectedDevice(
            manufacturer = "samsung",
            brand = "samsung",
            model = "SM-X216B"
        )
        assertNotNull(matched)
        assertEquals("samsung_tab_a9_plus_5g", matched!!.id)
    }
}
