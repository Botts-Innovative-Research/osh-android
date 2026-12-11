package org.sensorhub.android.ui.features.sensors.data

import android.content.SharedPreferences
import org.sensorhub.android.ui.R
import org.sensorhub.impl.sensor.android.*
import org.sensorhub.impl.sensor.android.audio.AndroidAudioOutput
import org.sensorhub.impl.sensor.android.video.AndroidCameraOutput

/**
 * App-side sensor registry. Data classes (SensorUiEntry, SensorCategory, etc.)
 * live in the UI module; this object provides the concrete bindings and the
 * master entry list that wires each sensor to its driver.
 */
object SensorRegistry {
    const val ANDROID_MODULE_ID = "ANDROID_SENSORS"

    private val bindings: Map<String, SensorBinding> = mapOf(
        "accelerometer" to SensorBinding.Android(
            configure = { config, enabled -> config.activateAccelerometer = enabled },
            isEnabled = { it.activateAccelerometer },
            matchesOutput = { it is AndroidAcceleroOutput },
        ),
        "gyroscope" to SensorBinding.Android(
            configure = { config, enabled -> config.activateGyrometer = enabled },
            isEnabled = { it.activateGyrometer },
            matchesOutput = { it is AndroidGyroOutput },
        ),
        "magnetometer" to SensorBinding.Android(
            configure = { config, enabled -> config.activateMagnetometer = enabled },
            isEnabled = { it.activateMagnetometer },
            matchesOutput = { it is AndroidMagnetoOutput },
        ),
        "orient_q" to SensorBinding.Android(
            configure = { config, enabled -> config.activateOrientationQuat = enabled },
            isEnabled = { it.activateOrientationQuat },
            matchesOutput = { it is AndroidOrientationQuatOutput },
        ),
        "orient_e" to SensorBinding.Android(
            configure = { config, enabled -> config.activateOrientationEuler = enabled },
            isEnabled = { it.activateOrientationEuler },
            matchesOutput = { it is AndroidOrientationEulerOutput },
        ),
        "gps" to SensorBinding.Android(
            configure = { config, enabled -> config.activateGpsLocation = enabled },
            isEnabled = { it.activateGpsLocation },
            matchesOutput = { it is AndroidLocationOutput && it.name == "gps_data" },
        ),
        "network" to SensorBinding.Android(
            configure = { config, enabled -> config.activateNetworkLocation = enabled },
            isEnabled = { it.activateNetworkLocation },
            matchesOutput = { it is AndroidLocationOutput && it.name == "network_data" },
        ),
        "camera" to SensorBinding.Android(
            configure = { config, enabled -> config.enableCamera = enabled },
            isEnabled = { it.enableCamera },
            matchesOutput = { it is AndroidCameraOutput || it is AndroidCamera2Output },
        ),
        "audio" to SensorBinding.Android(
            configure = { config, enabled -> config.activateMicAudio = enabled },
            isEnabled = { it.activateMicAudio },
            matchesOutput = { it is AndroidAudioOutput },
        ),
        "meshtastic" to SensorBinding.Dedicated("MESHTASTIC_SENSOR", "Meshtastic", SensorDriverConfigs::meshtastic),
        "polar" to SensorBinding.Dedicated("POLAR_HEART_SENSOR", "Polar Heart", SensorDriverConfigs::polar),
        "kestrel" to SensorBinding.Dedicated("KESTREL_WEATHER", "Kestrel Weather", SensorDriverConfigs::kestrel),
        "ste" to SensorBinding.Dedicated("STE_RADPAGER_SENSOR", "STE Rad Pager", SensorDriverConfigs::ste),
        "trupulse" to SensorBinding.Dedicated("TRUPULSE_SENSOR", "TruPulse Range Finder", SensorDriverConfigs::trupulse),
        "angel" to SensorBinding.Dedicated("ANGEL_SENSOR", "Angel Wearable", SensorDriverConfigs::angel),
        "controller" to SensorBinding.Dedicated("CONTROLLER", "Controller", SensorDriverConfigs::controller),
        "flirone" to SensorBinding.Dedicated("FLIRONE_SENSOR", "FLIR One Camera", SensorDriverConfigs::flir),
        "wardriving" to SensorBinding.Dedicated("WARDRIVING_", "Wardriving", SensorDriverConfigs::wardriving),
        "template" to SensorBinding.Dedicated("TEMPLATE_DRIVER_", "Template", SensorDriverConfigs::template),
    )

    val entries: List<SensorUiEntry> = listOf(
        // On-device sensors
        SensorUiEntry("accelerometer", "accel_enabled", R.string.sensor_accelerometer, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID),
        SensorUiEntry("gyroscope", "gyro_enabled", R.string.sensor_gyroscope, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID),
        SensorUiEntry("magnetometer", "mag_enabled", R.string.sensor_magnetometer, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID),
        SensorUiEntry("orient_q", "orient_quat_enabled", R.string.sensor_orientation_quat, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID),
        SensorUiEntry("orient_e", "orient_euler_enabled", R.string.sensor_orientation_euler, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID),
        SensorUiEntry("gps", "gps_enabled", R.string.sensor_gps, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID, permissions = setOf(SensorPermission.FINE_LOCATION)),
        SensorUiEntry("network", "netloc_enabled", R.string.sensor_network_location, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID, permissions = setOf(SensorPermission.COARSE_LOCATION)),
        SensorUiEntry("camera", "cam_enabled", R.string.sensor_video, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID, permissions = setOf(SensorPermission.CAMERA), config = SensorUIOption.Video),
        SensorUiEntry("audio", "audio_enabled", R.string.sensor_audio, SensorCategory.ON_DEVICE, ANDROID_MODULE_ID, permissions = setOf(SensorPermission.MICROPHONE), config = SensorUIOption.Audio),

        // Bluetooth sensors
        SensorUiEntry("meshtastic", "meshtastic_enabled", R.string.sensor_meshtastic, SensorCategory.BLUETOOTH, "MESHTASTIC_SENSOR", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.BluetoothDevice(R.string.title_select_meshtastic, "meshtastic_device_address")),
        SensorUiEntry("polar", "polar_enabled", R.string.sensor_polar, SensorCategory.BLUETOOTH, "POLAR_HEART_SENSOR", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.BluetoothDevice(R.string.title_select_polar, "polar_device_address")),
        SensorUiEntry("kestrel", "kestrel_enabled", R.string.sensor_kestrel, SensorCategory.BLUETOOTH, "KESTREL_WEATHER", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.BluetoothDevice(R.string.title_select_kestrel, "kestrel_device_address")),
        SensorUiEntry("ste", "ste_radpager_enabled", R.string.sensor_ste, SensorCategory.BLUETOOTH, "STE_RADPAGER_SENSOR", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.BluetoothDevice(R.string.title_select_device, "ste_device_address")),
        SensorUiEntry("trupulse", "trupulse_enabled", R.string.sensor_trupulse, SensorCategory.BLUETOOTH, "TRUPULSE_SENSOR", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.TruPulse),
        SensorUiEntry("angel", "angel_enabled", R.string.sensor_angel, SensorCategory.BLUETOOTH, "ANGEL_SENSOR", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.BluetoothDevice(R.string.title_select_kestrel, "angel_device_address")),

        // USB sensors
        SensorUiEntry("controller", "controller_enabled", R.string.sensor_controller, SensorCategory.USB, "CONTROLLER"),
        SensorUiEntry("flirone", "flirone_enabled", R.string.sensor_flirone, SensorCategory.USB, "FLIRONE_SENSOR"),

        // Others
        SensorUiEntry("wardriving", "wardriving_enabled", R.string.sensor_wardriving, SensorCategory.OTHERS, "WARDRIVING_", permissions = setOf(SensorPermission.FINE_LOCATION, SensorPermission.NEARBY_WIFI)),
        SensorUiEntry("template", "template_enabled", R.string.sensor_template, SensorCategory.OTHERS, "TEMPLATE_DRIVER_", permissions = setOf(SensorPermission.BLUETOOTH), config = SensorUIOption.BluetoothDevice(R.string.title_select_device, "template_device_address")),
    )

    fun binding(sensorId: String): SensorBinding = bindings.getValue(sensorId)
    fun binding(sensor: SensorUiEntry): SensorBinding = bindings.getValue(sensor.id)

    val bluetoothAddressPreferenceKeys: List<String>
        get() = entries.mapNotNull { it.bluetoothAddressKey }.distinct()

    fun enabledSensorEntries(prefs: SharedPreferences): List<SensorUiEntry> =
        entries.filter { it.isEnabled(prefs) }

    fun hasEnabledSensor(prefs: SharedPreferences): Boolean = entries.any { it.isEnabled(prefs) }

    fun runtimeModuleId(sensorId: String): String = entries.first { it.id == sensorId }.runtimeModuleId

    fun isEnabled(prefs: SharedPreferences, sensorId: String): Boolean =
        entries.firstOrNull { it.id == sensorId }?.isEnabled(prefs) ?: false

    fun requiredPermissions(prefs: SharedPreferences, sdkInt: Int): Array<String> =
        enabledSensorEntries(prefs).flatMap { it.permissions }.distinct()
            .flatMap { it.forSdk(sdkInt) }.distinct().toTypedArray()
}
