package com.example.vehicles.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vehicles.domain.Vehicle
import java.text.DateFormat
import java.util.Date

private fun Any?.orDash(unit: String = "") = if (this == null) "—" else "$this$unit"
private fun Vehicle.status() = if (isOnline) "Online" else "Offline"

@Composable
fun <T> StateScreen(title: String, viewModel: LoadViewModel<T>, content: @Composable (T) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Button(onClick = viewModel::refresh, enabled = !state.isLoading) { Text("Refresh") }
        if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.data?.let { content(it) }
    }
}

@Composable
fun VehicleList(vehicles: List<Vehicle>, onClick: (String) -> Unit) {
    if (vehicles.isEmpty()) Text("No vehicles yet.")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(vehicles, key = { it.id }) { v ->
            Card(Modifier.fillMaxWidth().clickable { onClick(v.id) }) {
                Column(Modifier.padding(16.dp)) {
                    Text(v.name, style = MaterialTheme.typography.titleMedium)
                    Text("${v.model} · ${v.status()}")
                    Text("Battery ${v.batteryPercent.orDash("%")} · Range ${v.rangeKm.orDash(" km")}")
                }
            }
        }
    }
}

@Composable
fun VehicleDetails(v: Vehicle) {
    val updated = v.lastUpdatedMillis?.let { DateFormat.getDateTimeInstance().format(Date(it)) }
    Text("${v.name} (${v.model})", style = MaterialTheme.typography.titleLarge)
    Text("Battery: ${v.batteryPercent.orDash("%")}")
    Text("Estimated range: ${v.rangeKm.orDash(" km")}")
    Text("Current speed: ${v.speedKmh.orDash(" km/h")}")
    Text("Odometer: ${v.odometerKm.orDash(" km")}")
    Text("Connectivity: ${v.status()}")
    Text("Last updated: ${updated.orDash()}")
    if (!v.isOnline) Text("Vehicle is offline. Showing last known values.")
}
