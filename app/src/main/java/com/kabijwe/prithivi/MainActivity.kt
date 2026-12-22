package com.kabijwe.prithivi

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Background = Color(0xFF050505)
private val Panel = Color(0xFF111111)
private val PrimaryText = Color(0xFFF3F3F3)
private val SecondaryText = Color(0xFF999999)
private val Accent = Color(0xFFE53935)

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private val readings = mutableStateMapOf<Int, List<Float>>()
    private val accuracies = mutableStateMapOf<Int, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Background,
                surface = Panel,
                primary = Accent,
                onBackground = PrimaryText,
                onSurface = PrimaryText
            )) {
                SensorHome(
                    sensors = sensorManager.getSensorList(Sensor.TYPE_ALL).sortedBy { it.name.lowercase() },
                    readings = readings,
                    accuracies = accuracies,
                    onStart = { sensorManager.getSensorList(Sensor.TYPE_ALL).forEach {
                        sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                    } },
                    onStop = { sensorManager.unregisterListener(this) }
                )
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        readings[event.sensor.type] = event.values.copyOf().toList()
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        accuracies[sensor.type] = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low"
            else -> "Unreliable"
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        // Listeners are attached by the composable lifecycle below.
    }
}

@Composable
private fun SensorHome(
    sensors: List<Sensor>,
    readings: Map<Int, List<Float>>,
    accuracies: Map<Int, String>,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    DisposableEffect(Unit) {
        onStart()
        onDispose { onStop() }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Background).padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("PRITHVI", color = PrimaryText, fontSize = 27.sp, letterSpacing = 3.sp)
                Text("PERSONAL SENSOR & COSMIC OBSERVATION", color = SecondaryText, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
            Text("● LIVE", color = Accent, fontSize = 11.sp)
        }
        Spacer(Modifier.height(22.dp))
        Text("DEVICE SENSOR INVENTORY", color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(sensors.size.toString(), color = PrimaryText, fontSize = 30.sp)
                Text("Sensors detected", color = SecondaryText, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("ANDROID SENSOR API", color = Accent, fontSize = 10.sp)
                Text("Live device readings", color = SecondaryText, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("AVAILABLE SENSORS", color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sensors, key = { "${it.type}:${it.name}" }) { sensor ->
                SensorCard(sensor, readings[sensor.type], accuracies[sensor.type])
            }
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Readings depend on your phone's hardware and Android firmware. Values are device-reported measurements, not laboratory-calibrated results.",
                    color = SecondaryText, fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun SensorCard(sensor: Sensor, values: List<Float>?, accuracy: String?) {
    Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(sensor.name, color = PrimaryText, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("TYPE ${sensor.type}", color = Accent, fontSize = 9.sp)
            }
            Spacer(Modifier.height(5.dp))
            Text("${sensor.vendor}  ·  v${sensor.version}", color = SecondaryText, fontSize = 10.sp)
            Spacer(Modifier.height(9.dp))
            Text(
                values?.mapIndexed { index, value -> " ${axisName(index)} ${String.format(Locale.US, "%.4f", value)}" }
                    ?.joinToString("   ") ?: "Waiting for sensor data…",
                color = PrimaryText, fontSize = 11.sp
            )
            Spacer(Modifier.height(7.dp))
            Divider(color = Color(0xFF292929))
            Spacer(Modifier.height(7.dp))
            Text(
                "Range ${sensor.maximumRange}  ·  Resolution ${sensor.resolution}  ·  Power ${sensor.power} mA" +
                    (accuracy?.let { "  ·  $it" } ?: ""),
                color = SecondaryText, fontSize = 9.sp
            )
        }
    }
}

private fun axisName(index: Int): String = when (index) {
    0 -> "X"
    1 -> "Y"
    2 -> "Z"
    else -> "V${index + 1}"
}
