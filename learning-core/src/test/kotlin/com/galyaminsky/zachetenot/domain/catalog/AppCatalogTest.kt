package com.galyaminsky.zachetenot.domain.catalog

import org.junit.Assert.assertEquals
import org.junit.Test

class AppCatalogTest {
    @Test
    fun offersAllFourClasses() {
        assertEquals(listOf(1, 2, 3, 4), AppCatalog.grades.toList())
    }
}
