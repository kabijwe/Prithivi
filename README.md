# PRITHVI

**Personal Sensor & Cosmic Observation System**

PRITHVI is a native Android, offline-first scientific observation app. The first milestone discovers the physical and virtual sensors exposed by the Android device and displays their metadata and live readings.

## First milestone
- Discover all sensors reported by Android SensorManager.
- Show sensor name, vendor, type, version, resolution, maximum range and power.
- Display live values and accuracy where available.
- Adapt automatically to hardware available on each device.
- Dark, minimalist interface.

## Important measurement notes
Android reports sensors exposed by the device's hardware/firmware. The number and capabilities vary by phone. A displayed sensor is not necessarily a separate physical chip; Android may expose fused or virtual sensors. Values are raw device readings unless explicitly identified otherwise.

## Build
The GitHub Actions workflow builds a debug APK on pushes to `main`. Download it from the workflow run's **Artifacts** section.

## Planned modules
1. Sensor discovery and live monitoring
2. GPS/GNSS and geography
3. Camera and microphone capabilities (user-controlled capture only)
4. Magnetic field and environmental observations
5. Panchanga and planetary calculations
6. Weather and astronomical context
7. Local history, charts and export

PRITHVI does not claim that a phone can directly measure ionizing radiation or calibrated sound pressure without appropriate external hardware and calibration.