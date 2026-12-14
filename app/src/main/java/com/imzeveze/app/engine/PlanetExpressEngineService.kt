package com.imzeveze.app.engine

import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.imzeveze.app.MainActivity
import com.imzeveze.app.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight Foreground Service keeping Bluetooth & charger BroadcastReceivers
 * dynamically registered so real-world triggers fire reliably in the background.
 */
class PlanetExpressEngineService : Service() {

    private var btReceiver: BluetoothTriggerReceiver? = null
    private var deviceStateReceiver: DeviceStateReceiver? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        startEngineForeground()
        registerDynamicReceivers()
        _isRunning.value = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startEngineForeground()
        _isRunning.value = true
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterDynamicReceivers()
        _isRunning.value = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startEngineForeground() {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            ENGINE_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, NotificationHelper.ENGINE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rocket)
            .setContentTitle("Planet Express Engine Running 🚀")
            .setContentText("מאזין לטריגרים של בלוטות', טעינה ונהיגה ברקע")
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()

        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }

        runCatching {
            ServiceCompat.startForeground(this, ENGINE_NOTIFICATION_ID, notification, serviceType)
        }
    }

    private fun registerDynamicReceivers() {
        if (btReceiver == null) {
            val receiver = BluetoothTriggerReceiver()
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            }
            runCatching {
                ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
                btReceiver = receiver
            }
        }
        if (deviceStateReceiver == null) {
            val receiver = DeviceStateReceiver()
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            runCatching {
                ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
                deviceStateReceiver = receiver
            }
        }
    }

    private fun unregisterDynamicReceivers() {
        btReceiver?.let { runCatching { unregisterReceiver(it) } }
        btReceiver = null
        deviceStateReceiver?.let { runCatching { unregisterReceiver(it) } }
        deviceStateReceiver = null
    }

    companion object {
        const val ENGINE_NOTIFICATION_ID = 3000

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context.applicationContext, PlanetExpressEngineService::class.java)
            runCatching {
                ContextCompat.startForegroundService(context.applicationContext, intent)
            }
        }
    }
}
