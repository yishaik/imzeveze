package com.imzeveze.app.engine

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionResult
import com.google.android.gms.location.DetectedActivity
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.imzeveze.app.data.TriggerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BluetoothTriggerReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
        val deviceName = runCatching { device?.name }.getOrNull() ?: device?.address ?: "Unknown BT"

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    BluetoothDevice.ACTION_ACL_CONNECTED -> {
                        RuleEvaluator.updateSnapshot {
                            it.copy(
                                connectedBtDevices = it.connectedBtDevices + deviceName,
                                lastBtEventDevice = deviceName,
                                lastBtEventType = TriggerType.BLUETOOTH_CONNECT
                            )
                        }
                        RuleEvaluator.onEvent(context, "BLUETOOTH_CONNECT", "התחברות ל-$deviceName")
                    }
                    BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                        RuleEvaluator.updateSnapshot {
                            it.copy(
                                connectedBtDevices = it.connectedBtDevices - deviceName,
                                lastBtEventDevice = deviceName,
                                lastBtEventType = TriggerType.BLUETOOTH_DISCONNECT
                            )
                        }
                        RuleEvaluator.onEvent(context, "BLUETOOTH_DISCONNECT", "ניתוק מ-$deviceName")
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class DeviceStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    Intent.ACTION_POWER_CONNECTED -> {
                        RuleEvaluator.updateSnapshot {
                            it.copy(isCharging = true, lastPowerEvent = TriggerType.POWER_CONNECTED)
                        }
                        RuleEvaluator.onEvent(context, "POWER_CONNECTED", "חובר למטען")
                    }
                    Intent.ACTION_POWER_DISCONNECTED -> {
                        RuleEvaluator.updateSnapshot {
                            it.copy(isCharging = false, lastPowerEvent = TriggerType.POWER_DISCONNECTED)
                        }
                        RuleEvaluator.onEvent(context, "POWER_DISCONNECTED", "נותק מהמטען")
                    }
                    Intent.ACTION_BOOT_COMPLETED -> {
                        TriggerManagers.scheduleWeatherWorker(context)
                        TriggerManagers.registerDrivingUpdates(context)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class DrivingTransitionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!ActivityTransitionResult.hasResult(intent)) return
        val result = ActivityTransitionResult.extractResult(intent) ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (event in result.transitionEvents) {
                    if (event.activityType == DetectedActivity.IN_VEHICLE) {
                        if (event.transitionType == ActivityTransition.ACTIVITY_TRANSITION_ENTER) {
                            RuleEvaluator.updateSnapshot {
                                it.copy(isDriving = true, lastDrivingEvent = TriggerType.DRIVING_ENTER)
                            }
                            RuleEvaluator.onEvent(context, "DRIVING_ENTER", "זוהה מצב נהיגה")
                        } else if (event.transitionType == ActivityTransition.ACTIVITY_TRANSITION_EXIT) {
                            RuleEvaluator.updateSnapshot {
                                it.copy(isDriving = false, lastDrivingEvent = TriggerType.DRIVING_EXIT)
                            }
                            RuleEvaluator.onEvent(context, "DRIVING_EXIT", "יציאה ממצב נהיגה")
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return
        val ids = event.triggeringGeofences?.map { it.requestId }.orEmpty()
        val transition = event.geofenceTransition

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (transition == Geofence.GEOFENCE_TRANSITION_ENTER) {
                    RuleEvaluator.updateSnapshot { it.copy(activeGeofences = it.activeGeofences + ids) }
                    RuleEvaluator.onEvent(context, "LOCATION_ENTER", "כניסה לאזור (${ids.size})")
                } else if (transition == Geofence.GEOFENCE_TRANSITION_EXIT) {
                    RuleEvaluator.updateSnapshot { it.copy(activeGeofences = it.activeGeofences - ids.toSet()) }
                    RuleEvaluator.onEvent(context, "LOCATION_EXIT", "יציאה מאזור (${ids.size})")
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
