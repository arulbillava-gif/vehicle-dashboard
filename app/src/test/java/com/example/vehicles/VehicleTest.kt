package com.example.vehicles

import com.example.vehicles.data.VehicleDto
import com.example.vehicles.data.toDomain
import com.example.vehicles.domain.VehicleError
import com.example.vehicles.presentation.LoadViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class VehicleTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `failed refresh keeps previous data and shows error`() = runTest {
        var fail = false
        val vm = LoadViewModel { if (fail) throw VehicleError.Network() else "data" }
        advanceUntilIdle()
        fail = true
        vm.refresh()
        advanceUntilIdle()

        assertEquals("data", vm.state.value.data)
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.isLoading)
    }

    @Test fun `mapper rejects missing id and invalid battery`() {
        assertNull(VehicleDto(name = "x").toDomain())
        assertNull(VehicleDto(id = "1", battery = 150).toDomain()?.batteryPercent)
    }
}
