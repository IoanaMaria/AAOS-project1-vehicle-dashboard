**Vehicle Dashboard**

An Android Automotive OS (AAOS) application that displays real-time vehicle information in a custom digital dashboard.
The application uses the Android Automotive CarPropertyManager API to read vehicle properties such as speed, gear position, ignition state, parking brake status, and fuel level.
The dashboard UI is implemented using a custom View and rendered with the Android Canvas API.

Features
- Real-time vehicle speed
- Gear position display
- Ignition state
- Parking brake status
- Fuel level (%)
- Low fuel warning
- Vehicle manufacturer
- Vehicle model
- Vehicle model year
- Real-time vehicle property callbacks

**MainActivity**

MainActivity is responsible for:
- Connecting to the AAOS Car Service
- Creating the CarPropertyManager
- Requesting required car permissions
- Reading initial vehicle properties
- Registering callbacks for properties that may change
- Updating the DashboardView

**DashboardView**

DashboardView is a custom Android View.

It is responsible only for rendering the dashboard UI.

**Vehicle Property Updates**

Some properties are read once when the application starts.
These include:
- INFO_MAKE
- INFO_MODEL
- INFO_MODEL_YEAR
- INFO_FUEL_CAPACITY

Properties that can change while driving are monitored using CarPropertyEventCallback:
- PERF_VEHICLE_SPEED
- GEAR_SELECTION
- IGNITION_STATE
- PARKING_BRAKE_ON
- FUEL_LEVEL
- FUEL_LEVEL_LOW

**Permissions**

The application requires Android Automotive permissions to access vehicle properties.

The following permissions are declared in the AndroidManifest.xml:
- android.car.permission.CAR_INFO
- android.car.permission.CAR_SPEED
- android.car.permission.CAR_POWERTRAIN
- android.car.permission.CAR_ENERGY

**Running the Project**
- Clone the repository: git clone YOUR_REPOSITORY_URL
- Open the project in Android Studio.
- Select an Android Automotive emulator or compatible AAOS device.
- Sync Gradle, build and run the application.
- Grant the required vehicle permissions when requested.
