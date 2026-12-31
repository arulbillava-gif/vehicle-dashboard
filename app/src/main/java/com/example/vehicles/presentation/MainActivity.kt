package com.example.vehicles.presentation

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.vehicles.data.*
import com.example.vehicles.domain.VehicleRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Manual dependency wiring; this is the only place that knows the data implementation. */
private val repository: VehicleRepository by lazy {
    val api = Retrofit.Builder()
        .baseUrl("https://mock.local/")
        .client(OkHttpClient.Builder().addInterceptor(MockApiInterceptor()).build())
        .addConverterFactory(
            Json { ignoreUnknownKeys = true }
                .asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create(VehicleApi::class.java)
    VehicleRepositoryImpl(api)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Dark status and navigation bar icons on the light background
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)

        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    val nav = rememberNavController()
                    NavHost(
                        navController = nav,
                        startDestination = "list",
                        modifier = Modifier.safeDrawingPadding()
                    ) {
                        composable("list") {
                            val vm = viewModel { LoadViewModel { repository.getVehicles() } }
                            StateScreen("Vehicles", vm) { list ->
                                VehicleList(list) { nav.navigate("details/$it") }
                            }
                        }
                        composable("details/{id}") { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            val vm = viewModel { LoadViewModel { repository.getVehicle(id) } }
                            StateScreen("Vehicle details", vm) { VehicleDetails(it) }
                        }
                    }
                }
            }
        }
    }
}