package com.example.vehicles.domain

data class Vehicle(
    val id: String,
    val name: String,
    val model: String,
    val batteryPercent: Int?,
    val rangeKm: Int?,
    val isOnline: Boolean,
    val speedKmh: Double?,
    val odometerKm: Double?,
    val lastUpdatedMillis: Long?,
)

sealed class VehicleError(message: String) : Exception(message) {
    class Network : VehicleError("No connection. Check your network and retry.")
    class NotFound : VehicleError("Vehicle not found.")
    class Unknown : VehicleError("Something went wrong. Please retry.")
}

/** Implementations throw [VehicleError] on failure. */
interface VehicleRepository {
    suspend fun getVehicles(): List<Vehicle>
    suspend fun getVehicle(id: String): Vehicle
}
