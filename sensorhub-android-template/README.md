# Template Driver

A minimal OSH sensor driver for the osh-android app: one output, published from a
polling thread every `samplingPeriodMs`. Copy it to start a new **Android-specific**
driver.

Before copying, check where the driver belongs:
- If the device protocol works from plain Java (serial, TCP/UDP, HTTP, MQTT), write
  the driver in [osh-addons](https://github.com/opensensorhub/osh-addons) so server
  nodes can use it too. Then add it here as an artifact (see below).
- If it reads a sensor built into the phone through the Android API, extend
  `sensorhub-driver-android` instead.
- If it's an external device that needs Android APIs (Bluetooth, BLE, USB, or an
  Android-only SDK), copy this template.

## 1. Create the module

1. Copy `sensorhub-android-template/` to `sensorhub-android-<name>/`. Leave out
   `build/`. `settings.gradle` picks up the new folder automatically.
2. In `build.gradle`, set `description`, `version` and `android.namespace`
   (`org.sensorhub.impl.sensor.<name>`).
3. Rename the package and the classes: `Sensor`, `Output`, `TemplateConfig` and
   `Descriptor`. Also update `UID_PREFIX`, the `xmlID` prefix, and the descriptor's
   name and description.
4. Point `src/main/resources/META-INF/services/org.sensorhub.api.module.IModuleProvider`
   at the renamed descriptor class.
5. Add the permissions your device needs to `src/main/AndroidManifest.xml`. The
   template declares none.

## 2. Implement the driver

- `doInit`: create and add the outputs. Use `SensorHubService.getContext()` for
  Android system services.
- `doStart`: replace the polling loop with the real connection and acquisition.
  Do device I/O off the main thread.
- `doStop`: stop everything `doStart` started (threads, listeners, connections).
- `isConnected`: report the device link state.
- `Output`: define the record fields and units, and keep
  `getAverageSamplingPeriod()` in line with the real rate.

## 3. Wire it into the app (`sensorhub-android-app`)

1. **`build.gradle`**:
   ```groovy
   implementation project(':sensorhub-android-<name>')
   ```
2. **`res/values/strings.xml`**: add `<string name="sensor_<name>">…</string>`. Add it
   to the translated `values-*` files too, if you have them.
3. **`ui/features/sensors/data/SensorRuntimeConfiguration.kt`**: add a factory function
   to `SensorDriverConfigs`, next to `template()`:
   ```kotlin
   fun <name>(build: SensorBuildContext, sensor: SensorUiEntry): SensorConfig {
       val cfg = <Name>Config()
       cfg.uid_extension = build.prefs.getString("uid_extension", "")
       return cfg
   }
   ```
   The app sets `id`, `name`, `autoStart` and `lastUpdated` for you.
4. **`ui/features/sensors/data/Sensors.kt`**: add an entry to `SensorRegistry.entries`:
   ```kotlin
   SensorUiEntry(
       "<name>",
       "<name>_enabled",
       R.string.sensor_<name>,
       SensorCategory.OTHERS,          // ON_DEVICE | BLUETOOTH | USB | OTHERS
       runtime = SensorBinding.Dedicated("<NAME>_SENSOR", "<Display Name>", SensorDriverConfigs::<name>),
   ),
   ```
   This entry drives the Sensors screen switch, the Dashboard card, module creation
   and the outbound clients. No other app code needs to change.

### Bluetooth devices

For a Bluetooth or BLE device, the entry needs two more things:
```kotlin
    permissions = setOf(SensorPermission.BLUETOOTH),
    config = SensorUIOption.BluetoothDevice(R.string.title_select_device, "<name>_device_address"),
```
In the factory function, copy the selected device into your config, e.g.
`cfg.deviceAddress = sensor.bluetoothAddress(build.prefs)`. The picker only saves a
string, so make sure its format (MAC address, name or vendor ID) is what your driver
expects. See `sensorhub-android-polar` and `sensorhub-android-meshtastic`.

## Using an existing osh-addons driver

osh-addons drivers come in as Maven artifacts, not source. Add the artifact to
`sensorhub-android-lib/build.gradle`:
```groovy
api 'org.sensorhub:sensorhub-driver-<name>:<version>'
```
To download it, set `GITHUB_ACTOR` and `GITHUB_TOKEN` (a token with `read:packages`) in
your environment. Then do steps 2–4 above. Skip the app `build.gradle` step.

## Test

```bash
./gradlew :sensorhub-android-app:installDebug
```
Enable the sensor on the **Sensors** tab and enable a server profile. Then start
streaming from the **Dashboard**. Check that readings appear, and that they stop when
streaming stops.
