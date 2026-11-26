package com.example.data.geo

import com.example.data.local.ComplaintEntity
import com.example.data.local.SmartBinEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.ComplaintSeverity
import com.example.data.model.ComplaintStatus
import com.example.data.model.LocalityInfo
import com.example.data.model.NaviMumbaiLocalities
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LatLngPoint(val latitude: Double, val longitude: Double)

object NaviMumbaiGeo {
    // Approximate Navi Mumbai service polygon covering Digha/Airoli -> Kharghar/Kamothe -> Ulwe -> Thane Creek coast
    // Note: Approximate demonstration boundary only; never claimed as an official NMMC polygon.
    val serviceBoundary: List<LatLngPoint> = listOf(
        LatLngPoint(19.1950, 72.9800), // North-West Airoli/Digha creek
        LatLngPoint(19.1980, 73.0250), // North-East Digha hills
        LatLngPoint(19.1300, 73.0360), // East Ghansoli/Mahape ridge
        LatLngPoint(19.0850, 73.0500), // Turbhe/Shiravane east
        LatLngPoint(19.0680, 73.0950), // Kharghar hills
        LatLngPoint(19.0350, 73.1180), // Kamothe east
        LatLngPoint(18.9950, 73.1100), // Panvel border near Kamothe
        LatLngPoint(18.9520, 73.0580), // Ulwe south-east
        LatLngPoint(18.9500, 72.9980), // Ulwe coastal edge
        LatLngPoint(19.0050, 73.0050), // Seawoods/Belapur creek
        LatLngPoint(19.0550, 72.9820), // Vashi bridge creek
        LatLngPoint(19.1300, 72.9800)  // Ghansoli/Airoli creek
    )

    fun isPointInNaviMumbai(lat: Double, lng: Double): Boolean {
        var inside = false
        var j = serviceBoundary.size - 1
        for (i in serviceBoundary.indices) {
            val xi = serviceBoundary[i].latitude
            val yi = serviceBoundary[i].longitude
            val xj = serviceBoundary[j].latitude
            val yj = serviceBoundary[j].longitude
            val intersect = ((yi > lng) != (yj > lng)) &&
                (lat < (xj - xi) * (lng - yi) / ((yj - yi).takeIf { it != 0.0 } ?: 1e-9) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun haversineDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun nearestLocality(lat: Double, lng: Double): LocalityInfo {
        return NaviMumbaiLocalities.all.minByOrNull {
            haversineDistanceMeters(lat, lng, it.latitude, it.longitude)
        } ?: NaviMumbaiLocalities.all.first()
    }

    data class RouteStop(
        val id: String,
        val title: String,
        val locality: String,
        val type: String, // "OVERFLOW_BIN" or "CRITICAL_REPORT" or "PENDING_REPORT"
        val priorityScore: Int,
        val latitude: Double,
        val longitude: Double,
        val distanceFromPrevMeters: Int
    )

    data class SuggestedVehicleRoute(
        val vehicle: VehicleEntity,
        val stops: List<RouteStop>,
        val totalDistanceKm: Double
    )

    fun suggestOptimizedRoutes(
        bins: List<SmartBinEntity>,
        complaints: List<ComplaintEntity>,
        vehicles: List<VehicleEntity>
    ): List<SuggestedVehicleRoute> {
        val urgentBins = bins.filter { it.fillPercent >= 75 }
        val openReports = complaints.filter {
            val st = ComplaintStatus.fromName(it.status)
            st != ComplaintStatus.RESOLVED && st != ComplaintStatus.REJECTED
        }

        if (vehicles.isEmpty()) return emptyList()

        // Build candidate priority stops
        data class Candidate(
            val id: String,
            val title: String,
            val locality: String,
            val type: String,
            val priority: Int,
            val lat: Double,
            val lng: Double
        )

        val candidates = mutableListOf<Candidate>()
        urgentBins.forEach { b ->
            candidates += Candidate(
                id = b.binId,
                title = "Bin ${b.binId} (${b.fillPercent}% full)",
                locality = b.locality,
                type = "OVERFLOW_BIN",
                priority = if (b.fillPercent >= 90) 100 else 75,
                lat = b.latitude,
                lng = b.longitude
            )
        }
        openReports.forEach { c ->
            val sev = ComplaintSeverity.fromName(c.severity)
            val p = when (sev) {
                ComplaintSeverity.CRITICAL -> 95
                ComplaintSeverity.HIGH -> 70
                ComplaintSeverity.MEDIUM -> 45
                ComplaintSeverity.LOW -> 25
            }
            candidates += Candidate(
                id = c.id,
                title = "${c.id}: ${c.category} (${c.severity})",
                locality = c.locality,
                type = if (sev == ComplaintSeverity.CRITICAL) "CRITICAL_REPORT" else "PENDING_REPORT",
                priority = p,
                lat = c.latitude,
                lng = c.longitude
            )
        }

        val remaining = candidates.toMutableList()
        return vehicles.map { vehicle ->
            val routeStops = mutableListOf<RouteStop>()
            var curLat = vehicle.latitude
            var curLng = vehicle.longitude
            var totalMeters = 0.0

            // Pick up to 5 highest-value stops balancing priority and proximity
            while (routeStops.size < 5 && remaining.isNotEmpty()) {
                val best = remaining.maxByOrNull { cand ->
                    val distM = haversineDistanceMeters(curLat, curLng, cand.lat, cand.lng)
                    val sameLocalityBonus = if (cand.locality.equals(vehicle.assignedLocality, true)) 35.0 else 0.0
                    cand.priority + sameLocalityBonus - (distM / 450.0)
                } ?: break

                val distM = haversineDistanceMeters(curLat, curLng, best.lat, best.lng).toInt()
                totalMeters += distM
                routeStops += RouteStop(
                    id = best.id,
                    title = best.title,
                    locality = best.locality,
                    type = best.type,
                    priorityScore = best.priority,
                    latitude = best.lat,
                    longitude = best.lng,
                    distanceFromPrevMeters = distM
                )
                curLat = best.lat
                curLng = best.lng
                remaining.remove(best)
            }

            SuggestedVehicleRoute(
                vehicle = vehicle,
                stops = routeStops,
                totalDistanceKm = (totalMeters / 1000.0)
            )
        }
    }
}
