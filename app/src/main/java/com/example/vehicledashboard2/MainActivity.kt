package com.example.vehicledashboard2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.car.Car
import android.car.hardware.property.CarPropertyManager
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager.CarPropertyEventCallback
import android.util.Log
import android.widget.TextView
import android.content.pm.PackageManager


class MainActivity : AppCompatActivity() {

    private var car: Car? = null
    private var propertyManager: CarPropertyManager? = null

    private lateinit var dashboardView: DashboardView

    private var fuelCapacityMl = 0f
    private var lowFuelWarning = false

    companion object {
        private const val CAR_PERMISSION_REQUEST_CODE = 100
    }

    private val carPermissions = arrayOf(
        "android.car.permission.CAR_SPEED",
        "android.car.permission.CAR_ENERGY"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)
        dashboardView = findViewById(R.id.dashboardView)


        Log.d("VehicleDashboard", "Activity started")
        // Connect to Android Automotive Car Service
        car = Car.createCar(this)

        if (car != null) {
            Log.d("VehicleDashboard", "Connected to Car service")

            propertyManager = car?.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager

            Log.d("VehicleDashboard", "Property manager created")
            requestCarPermissions()
        } else {
            Log.e("VehicleDashboard", "Car Service connection failed")
        }

    }

    private fun requestCarPermissions() {

        val permissionsToRequest = carPermissions.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {

            requestPermissions(
                permissionsToRequest.toTypedArray(),
                CAR_PERMISSION_REQUEST_CODE
            )

        } else {

            // Permissions already granted
            readVehicleProperties()
            registerVehicleProperties()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == CAR_PERMISSION_REQUEST_CODE) {

            val allGranted = grantResults.isNotEmpty() &&
                    grantResults.all {
                        it == PackageManager.PERMISSION_GRANTED
                    }

            if (allGranted) {

                Log.d(
                    "VehicleDashboard",
                    "Car permissions granted"
                )

                readVehicleProperties()
                registerVehicleProperties()

            } else {

                Log.e(
                    "VehicleDashboard",
                    "Car permissions were not granted"
                )
            }
        }
    }
    private fun registerVehicleProperties() {

        propertyManager?.apply {
            registerCallback(
                carPropertyCallback, android.car.VehiclePropertyIds.IGNITION_STATE,
                CarPropertyManager.SENSOR_RATE_NORMAL
            )

            registerCallback(
                carPropertyCallback, android.car.VehiclePropertyIds.GEAR_SELECTION,
                CarPropertyManager.SENSOR_RATE_NORMAL
            )

            registerCallback(
                carPropertyCallback, android.car.VehiclePropertyIds.PARKING_BRAKE_ON,
                CarPropertyManager.SENSOR_RATE_NORMAL
            )

            registerCallback(
                carPropertyCallback, android.car.VehiclePropertyIds.PERF_VEHICLE_SPEED,
                CarPropertyManager.SENSOR_RATE_NORMAL
            )

            registerCallback(
                carPropertyCallback, android.car.VehiclePropertyIds.FUEL_LEVEL,
                CarPropertyManager.SENSOR_RATE_NORMAL
            )

            registerCallback(
                carPropertyCallback, android.car.VehiclePropertyIds.FUEL_LEVEL_LOW,
                CarPropertyManager.SENSOR_RATE_NORMAL
            )

            Log.d(
                "VehicleDashboard",
                "Vehicle properties registered"
            )
        }

    }


    private fun readVehicleProperties() {

        // Ignition
        try {
            val ignitionValue = propertyManager?.getProperty(
                Integer::class.java,
                android.car.VehiclePropertyIds.IGNITION_STATE,
                0
            )?.value as Int

            val ignition =
                IgnitionState.fromValue(
                    ignitionValue
                )
            dashboardView.updateIgnition(ignition)


        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read ignition state", e)
        }

        // Gear
        try {
            val gearValue = propertyManager?.getProperty(
                Integer::class.java,
                android.car.VehiclePropertyIds.GEAR_SELECTION,
                0
            )?.value as Int

            val gear =
                GearState.fromValue(gearValue)

            dashboardView.updateGear(gear)

        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read gear selection", e)
        }

        // Parking brake
        try {
            val parkingBrake = propertyManager?.getProperty(
                java.lang.Boolean::class.java,
                android.car.VehiclePropertyIds.PARKING_BRAKE_ON,
                0
            )?.value as Boolean

            dashboardView.updateParkingBrake(parkingBrake)

        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read parking brake", e)
        }

        // Speed
        try {
            val speedMs = propertyManager?.getProperty(
                java.lang.Float::class.java,
                android.car.VehiclePropertyIds.PERF_VEHICLE_SPEED,
                0
            )?.value?.toFloat() ?: 0f

            dashboardView.updateSpeed(speedMs * 3.6f)

        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read speed", e)
        }

        // Fuel capacity
        try {
            fuelCapacityMl = propertyManager?.getProperty(
                java.lang.Float::class.java,
                android.car.VehiclePropertyIds.INFO_FUEL_CAPACITY,
                0
            )?.value?.toFloat() ?: 0f

            Log.d(
                "VehicleDashboard",
                "Fuel capacity: $fuelCapacityMl ml"
            )

        } catch (e: Exception) {
            Log.e(
                "VehicleDashboard",
                "Failed to read fuel capacity",
                e
            )
        }

        // Fuel level
        try {
            val fuelLevelMl = propertyManager?.getProperty(
                java.lang.Float::class.java,
                android.car.VehiclePropertyIds.FUEL_LEVEL,
                0
            )?.value?.toFloat() ?: 0f

            updateFuelPercentage(fuelLevelMl)

        } catch (e: Exception) {
            Log.e(
                "VehicleDashboard",
                "Failed to read fuel level",
                e
            )
        }

        // Low fuel warning
        try {
            val lowFuel = propertyManager?.getProperty(
                java.lang.Boolean::class.java,
                android.car.VehiclePropertyIds.FUEL_LEVEL_LOW,
                0
            )?.value as Boolean

            dashboardView.updateLowFuelWarning(lowFuel)

        } catch (e: Exception) {
            Log.e(
                "VehicleDashboard",
                "Failed to read low fuel warning",
                e
            )
        }

        // Manufacturer
        try {
            val manufacturer = propertyManager?.getProperty(
                String::class.java,
                android.car.VehiclePropertyIds.INFO_MAKE,
                0
            )?.value ?: "Unknown"

            dashboardView.updateManufacturer(manufacturer)

        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read manufacturer", e)
        }

        // Model
        try {
            val model = propertyManager?.getProperty(
                String::class.java,
                android.car.VehiclePropertyIds.INFO_MODEL,
                0
            )?.value ?: "Unknown"

            dashboardView.updateModel(model)

        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read model", e)
        }

        // Model Year
        try {
            val year = propertyManager?.getProperty(
                Integer::class.java,
                android.car.VehiclePropertyIds.INFO_MODEL_YEAR,
                0
            )?.value?.toInt() ?: 0

            dashboardView.updateModelYear(year)

        } catch (e: Exception) {
            Log.e("VehicleDashboard", "Failed to read model year", e)
        }
    }

    private val carPropertyCallback = object : CarPropertyManager.CarPropertyEventCallback {

        override fun onChangeEvent(value: android.car.hardware.CarPropertyValue<*>) {

            when (value.propertyId) {

                android.car.VehiclePropertyIds.IGNITION_STATE -> {

                    val ignitionValue =
                        (value.value as Number).toInt()

                    val ignition =
                        IgnitionState.fromValue(
                            ignitionValue
                        )

                    runOnUiThread {
                        dashboardView.updateIgnition(
                            ignition
                        )
                    }

                    Log.d(
                        "VehicleDashboard",
                        "Ignition: $ignition"
                    )
                }

                android.car.VehiclePropertyIds.GEAR_SELECTION -> {

                    val gearValue =
                        (value.value as Number).toInt()

                    val gear =
                        GearState.fromValue(gearValue)

                    runOnUiThread {
                        dashboardView.updateGear(gear)
                    }

                    Log.d(
                        "VehicleDashboard",
                        "Gear: $gear"
                    )
                }

                android.car.VehiclePropertyIds.PARKING_BRAKE_ON -> {

                    val parkingBrake =
                        value.value as Boolean

                    runOnUiThread {
                        dashboardView.updateParkingBrake(
                            parkingBrake
                        )
                    }

                    Log.d(
                        "VehicleDashboard",
                        "Parking brake: $parkingBrake"
                    )
                }

                android.car.VehiclePropertyIds.PERF_VEHICLE_SPEED -> {

                    val speed =
                        (value.value as Number).toFloat()

                    runOnUiThread {
                        dashboardView.updateSpeed(speed * 3.6f)
                    }

                    Log.d(
                        "VehicleDashboard",
                        "Speed: $speed m/s"
                    )
                }

                android.car.VehiclePropertyIds.FUEL_LEVEL -> {

                    val fuelLevelMl =
                        (value.value as Number).toFloat()

                    runOnUiThread {
                        updateFuelPercentage(fuelLevelMl)
                    }

                    Log.d(
                        "VehicleDashboard",
                        "Fuel: $fuelLevelMl ml"
                    )
                }

                android.car.VehiclePropertyIds.FUEL_LEVEL_LOW -> {
                    val lowFuel = value.value as Boolean

                    runOnUiThread {
                        dashboardView.updateLowFuelWarning(lowFuel)
                    }
                }
            }
        }

        override fun onErrorEvent(propertyId: Int, areaId: Int) {
            Log.e("VehicleDashboard", "Error for property $propertyId")
        }
    }

    private fun updateFuelPercentage(fuelLevelMl: Float) {

        if (fuelCapacityMl <= 0f) {
            Log.w(
                "VehicleDashboard",
                "Invalid fuel capacity: $fuelCapacityMl"
            )
            return
        }

        val percentage =
            (fuelLevelMl / fuelCapacityMl * 100f)
                .coerceIn(0f, 100f)

        dashboardView.updateFuel(percentage)

        Log.d(
            "VehicleDashboard",
            "Fuel: $fuelLevelMl ml / $fuelCapacityMl ml = $percentage%"
        )
    }

    override fun onDestroy() {

        propertyManager?.unregisterCallback(carPropertyCallback)
        car?.disconnect()
        super.onDestroy()
    }
}