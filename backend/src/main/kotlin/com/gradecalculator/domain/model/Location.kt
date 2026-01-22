package com.gradecalculator.domain.model

import kotlin.math.*

/**
 * Value Object - Location
 * Representa una ubicación geográfica
 */
data class Location(
    val latitude: Double,
    val longitude: Double
) {
    init {
        require(latitude in -90.0..90.0) {
            "Latitude must be between -90 and 90 degrees. Got: $latitude"
        }
        require(longitude in -180.0..180.0) {
            "Longitude must be between -180 and 180 degrees. Got: $longitude"
        }
    }
    
    fun isValid(): Boolean {
        return latitude in -90.0..90.0 && longitude in -180.0..180.0
    }
    
    /**
     * Calcula la distancia en kilómetros usando la fórmula de Haversine
     */
    fun distanceToKm(other: Location): Double {
        val earthRadiusKm = 6371.0
        
        val dLat = Math.toRadians(other.latitude - latitude)
        val dLon = Math.toRadians(other.longitude - longitude)
        
        val lat1Rad = Math.toRadians(latitude)
        val lat2Rad = Math.toRadians(other.latitude)
        
        val a = sin(dLat / 2).pow(2) +
                sin(dLon / 2).pow(2) *
                cos(lat1Rad) *
                cos(lat2Rad)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadiusKm * c
    }
    
    /**
     * Verifica si esta ubicación está dentro de un radio específico de otra ubicación
     */
    fun isWithinRadiusKm(other: Location, radiusKm: Double): Boolean {
        return distanceToKm(other) <= radiusKm
    }
    
    /**
     * Retorna una representación textual de la ubicación
     */
    fun toWkt(): String {
        return "POINT($longitude $latitude)"
    }
    
    override fun toString(): String {
        return "Location(lat=$latitude, lon=$longitude)"
    }
    
    companion object {
        /**
         * Crea una Location desde texto WKT (Well-Known Text)
         */
        fun fromWkt(wkt: String): Location? {
            return try {
                val coords = wkt
                    .removePrefix("POINT(")
                    .removeSuffix(")")
                    .split(" ")
                
                if (coords.size == 2) {
                    Location(
                        latitude = coords[1].toDouble(),
                        longitude = coords[0].toDouble()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}
