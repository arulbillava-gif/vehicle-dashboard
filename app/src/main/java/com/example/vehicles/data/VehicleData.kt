package com.example.vehicles.data

import com.example.vehicles.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import retrofit2.HttpException
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.IOException

@Serializable
data class VehicleDto(
    val id: String? = null,
    val name: String? = null,
    val model: String? = null,
    val battery: Int? = null,
    val range: Int? = null,
    val online: Boolean? = null,
    val speed: Double? = null,
    val odometer: Double? = null,
    val lastUpdated: Long? = null,
)

/** Returns null for records that cannot be opened (no id). Invalid values become null. */
fun VehicleDto.toDomain(): Vehicle? {
    val safeId = id?.takeIf { it.isNotBlank() } ?: return null
    return Vehicle(
        id = safeId,
        name = name?.takeIf { it.isNotBlank() } ?: "Unnamed vehicle",
        model = model ?: "Unknown model",
        batteryPercent = battery?.takeIf { it in 0..100 },
        rangeKm = range?.takeIf { it >= 0 },
        isOnline = online ?: false,
        speedKmh = speed?.takeIf { it >= 0 },
        odometerKm = odometer?.takeIf { it >= 0 },
        lastUpdatedMillis = lastUpdated,
    )
}

interface VehicleApi {
    @GET("vehicles") suspend fun vehicles(): List<VehicleDto>
    @GET("vehicles/{id}") suspend fun vehicle(@Path("id") id: String): VehicleDto
}

class VehicleRepositoryImpl(private val api: VehicleApi) : VehicleRepository {
    override suspend fun getVehicles() = call { api.vehicles().mapNotNull { it.toDomain() } }

    override suspend fun getVehicle(id: String) =
        call { api.vehicle(id).toDomain() ?: throw VehicleError.Unknown() }

    private suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: VehicleError) {
        throw e
    } catch (e: IOException) {
        throw VehicleError.Network()
    } catch (e: HttpException) {
        throw if (e.code() == 404) VehicleError.NotFound() else VehicleError.Unknown()
    } catch (e: Exception) {
        throw VehicleError.Unknown()
    }
}
