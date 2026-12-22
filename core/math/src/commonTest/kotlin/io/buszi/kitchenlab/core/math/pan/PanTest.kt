package io.buszi.kitchenlab.core.math.pan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PanTest {

    @Test
    fun computesArea() {
        assertEquals(1200.0, RectangularPan(40.0, 30.0).areaCm2, 1e-9)
        // π × 16²
        assertEquals(804.25, RoundPan(32.0).areaCm2, 0.01)
    }

    @Test
    fun rejectsImpossibleSizes() {
        assertFailsWith<IllegalArgumentException> { RectangularPan(0.0, 30.0) }
        assertFailsWith<IllegalArgumentException> { RectangularPan(40.0, 101.0) }
        assertFailsWith<IllegalArgumentException> { RoundPan(-32.0) }
    }
}
