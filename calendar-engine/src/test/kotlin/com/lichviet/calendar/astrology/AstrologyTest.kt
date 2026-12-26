package com.lichviet.calendar.astrology

import org.junit.Assert.assertEquals
import org.junit.Test

class AstrologyTest {
    @Test fun napAm() {
        assertEquals("Hải Trung Kim", Astrology.napAm(1984))
        assertEquals("Lộ Bàng Thổ", Astrology.napAm(1990))
        assertEquals("Thiên Hà Thủy", Astrology.napAm(2026))
        assertEquals("Đại Hải Thủy", Astrology.napAm(1983))
        assertEquals(Element.THO, Astrology.element(1991))
    }

    @Test fun branches() {
        assertEquals(listOf(6, 10, 2), Astrology.tamHop(6))
        assertEquals(listOf(1, 0, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2), (0..11).map(Astrology::lucHop))
        assertEquals(0, Astrology.xung(6))
        assertEquals(Relation.XUNG, Astrology.relation(6, 0))
        assertEquals(Relation.TAM_HOP, Astrology.relation(6, 2))
        assertEquals(Relation.LUC_HOP, Astrology.relation(6, 7))
        assertEquals(Relation.BINH_THUONG, Astrology.relation(6, 6))
    }

    @Test fun elements() {
        assertEquals(Element.HOA, Element.THO.generatedBy)
        assertEquals(Element.MOC, Element.THO.overcomeBy)
    }
}
