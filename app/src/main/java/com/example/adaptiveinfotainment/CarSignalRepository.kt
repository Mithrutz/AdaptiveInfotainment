package com.example.adaptiveinfotainment

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.util.Log

data class CarSignals(
    val speedMph: Float = 0f,
    val driverSeatLeft: Boolean = true // true = stanga (default), false = dreapta
)

class CarSignalRepository(
    private val context: Context,
    private val onUpdate: (CarSignals) -> Unit
) {
    private var car: Car? = null
    private var propertyManager: CarPropertyManager? = null
    private var state = CarSignals()

    private val watchedProps = listOf(
        VehiclePropertyIds.PERF_VEHICLE_SPEED
    )

    fun connect() {
        car = Car.createCar(
            context,
            null,
            Car.CAR_WAIT_TIMEOUT_WAIT_FOREVER
        ) { car, ready ->
            if (!ready) return@createCar

            propertyManager = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager

            readDriverSeatPosition()

            val callback = object : CarPropertyManager.CarPropertyEventCallback {
                override fun onChangeEvent(value: CarPropertyValue<*>) {
                    Log.d(
                        "CarSignalRepository",
                        "onChangeEvent: propId=${value.propertyId}, value=${value.value}"
                    )
                    state = when (value.propertyId) {
                        VehiclePropertyIds.PERF_VEHICLE_SPEED -> {
                            val mps = value.value as Float
                            state.copy(speedMph = mps * 2.23694f)
                        }
                        else -> state
                    }
                    onUpdate(state)
                }

                override fun onErrorEvent(propertyId: Int, zone: Int) {
                    Log.e("CarSignalRepository", "Error on property $propertyId, zone $zone")
                }
            }

            watchedProps.forEach { propId ->
                try {
                    propertyManager?.registerCallback(
                        callback,
                        propId,
                        CarPropertyManager.SENSOR_RATE_NORMAL
                    )
                } catch (e: SecurityException) {
                    Log.e("CarSignalRepository", "Missing permission for $propId", e)
                } catch (e: IllegalArgumentException) {
                    Log.e("CarSignalRepository", "Property $propId not supported", e)
                }
            }
        }
    }

    private fun readDriverSeatPosition() {
        try {
            val prop = propertyManager?.getProperty<Int>(
                VehiclePropertyIds.INFO_DRIVER_SEAT, 0
            )
            Log.d("CarSignalRepository", "Driver seat property = $prop, value = ${prop?.value}")

            // VehicleAreaSeat: ROW_1_LEFT = 1, ROW_1_RIGHT = 4
            val seatValue = prop?.value ?: 1
            val isLeft = seatValue == 1

            state = state.copy(driverSeatLeft = isLeft)
            onUpdate(state)
        } catch (e: Exception) {
            Log.e("CarSignalRepository", "Failed to read driver seat position", e)
        }
    }

    fun disconnect() {
        car?.disconnect()
    }
}