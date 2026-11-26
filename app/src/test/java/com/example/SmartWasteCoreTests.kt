package com.example

import com.example.data.geo.NaviMumbaiGeo
import com.example.data.local.SeedData
import com.example.data.model.NaviMumbaiLocalities
import com.example.data.model.WasteCatalog
import com.example.data.network.WeatherRepository
import com.example.data.repository.AggregationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartWasteCoreTests {

    @Test
    fun all14Localities_areInsideNaviMumbaiBoundary() {
        assertEquals(14, NaviMumbaiLocalities.all.size)
        NaviMumbaiLocalities.all.forEach { loc ->
            assertTrue(
                "${loc.name} should be inside Navi Mumbai service boundary",
                NaviMumbaiGeo.isPointInNaviMumbai(loc.latitude, loc.longitude)
            )
        }
    }

    @Test
    fun outsideLocations_areRejectedByBoundary() {
        // Colaba South Mumbai & Pune should be outside
        assertFalse(NaviMumbaiGeo.isPointInNaviMumbai(18.9067, 72.8147))
        assertFalse(NaviMumbaiGeo.isPointInNaviMumbai(18.5204, 73.8567))
    }

    @Test
    fun cpcbSubIndices_followBreakpoints() {
        assertEquals(50, WeatherRepository.cpcbSubIndexPm25(30.0))
        assertEquals(100, WeatherRepository.cpcbSubIndexPm25(60.0))
        assertEquals(50, WeatherRepository.cpcbSubIndexPm10(50.0))
        assertEquals(200, WeatherRepository.cpcbSubIndexPm10(250.0))
    }

    @Test
    fun sharedAggregationEngine_matchesSeededCounts() {
        val now = System.currentTimeMillis()
        val complaints = SeedData.demoComplaints(now)
        val bins = SeedData.demoBins(now)
        val localityStats = AggregationEngine.computeLocalityStats(complaints, bins)
        val stats = AggregationEngine.computeDashboardStats(complaints, bins, localityStats)

        assertEquals(18, stats.totalComplaints)
        assertEquals(18, localityStats.sumOf { it.totalReports })
        assertEquals(3, stats.overflowingBins)
        assertEquals(14, WasteCatalog.categories.size)
    }
}
