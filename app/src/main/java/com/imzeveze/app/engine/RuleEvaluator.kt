package com.imzeveze.app.engine

import android.content.Context
import com.imzeveze.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

data class DeviceContextSnapshot(
    val connectedBtDevices: Set<String> = emptySet(),
    val lastBtEventDevice: String? = null,
    val lastBtEventType: TriggerType? = null,
    val isDriving: Boolean = false,
    val lastDrivingEvent: TriggerType? = null,
    val isCharging: Boolean = false,
    val lastPowerEvent: TriggerType? = null,
    val isRaining: Boolean = false,
    val temperatureC: Double? = null,
    val activeGeofences: Set<String> = emptySet(),
    val wifiSsid: String? = null
)

object RuleEvaluator {
    private const val PREFS_NAME = "imzeveze_state"

    @Volatile
    var snapshot: DeviceContextSnapshot = DeviceContextSnapshot()
        private set

    fun updateSnapshot(transform: (DeviceContextSnapshot) -> DeviceContextSnapshot) {
        snapshot = transform(snapshot)
    }

    suspend fun onEvent(
        context: Context,
        eventLabel: String,
        eventDetails: String
    ) = withContext(Dispatchers.IO) {
        val db = ImzevezeDatabase.getInstance(context)
        val rules = db.ruleDao().getActiveAndLockedRules()
        val now = System.currentTimeMillis()
        var firedTitle: String? = null

        for (rule in rules) {
            if (rule.conditions.isEmpty()) continue

            // Check cooldown
            val cooldownMs = rule.cooldownMinutes * 60_000L
            if (rule.lastTriggeredAt > 0 && (now - rule.lastTriggeredAt) < cooldownMs) {
                continue
            }

            val results = rule.conditions.map { evaluateCondition(it, snapshot) }
            val matched = when (rule.logicOperator) {
                LogicOperator.AND -> results.all { it }
                LogicOperator.OR -> results.any { it }
            }

            if (matched) {
                val reason = rule.conditions.joinToString(" ${rule.logicOperator.labelHe} ") { it.describeHe() }
                NotificationHelper.showRuleFiredNotification(context, rule, reason)
                if (rule.speakAloudTts) {
                    TtsManager.speak(context, "חדשות טובות. ${rule.title}. ${rule.message}")
                }

                val updated = rule.copy(
                    lastTriggeredAt = now,
                    lastTriggerSummary = reason,
                    status = if (rule.oneShot) RuleStatus.HISTORY else RuleStatus.ACTIVE,
                    enabled = if (rule.oneShot) false else rule.enabled
                )
                db.ruleDao().upsert(updated)
                firedTitle = rule.title
            }
        }

        db.activityLogDao().insert(
            ActivityLogEntry(
                eventType = eventLabel,
                details = eventDetails,
                triggeredRuleTitle = firedTitle
            )
        )
    }

    suspend fun testFireRule(context: Context, rule: ImzevezeRule) = withContext(Dispatchers.IO) {
        val reason = "בדיקה ידנית (Planet Express Test Launch)"
        NotificationHelper.showRuleFiredNotification(context, rule, reason)
        if (rule.speakAloudTts) {
            TtsManager.speak(context, "בדיקת מנועים. ${rule.title}. ${rule.message}")
        }
        val db = ImzevezeDatabase.getInstance(context)
        db.activityLogDao().insert(
            ActivityLogEntry(
                eventType = "TEST_FIRE",
                details = "הופעל ידנית",
                triggeredRuleTitle = rule.title
            )
        )
    }

    private fun evaluateCondition(cond: TriggerCondition, state: DeviceContextSnapshot): Boolean {
        val raw = when (cond.type) {
            TriggerType.BLUETOOTH_CONNECT -> {
                if (cond.param1.isBlank()) {
                    state.lastBtEventType == TriggerType.BLUETOOTH_CONNECT || state.connectedBtDevices.isNotEmpty()
                } else {
                    state.connectedBtDevices.any { it.contains(cond.param1, ignoreCase = true) } ||
                        (state.lastBtEventType == TriggerType.BLUETOOTH_CONNECT &&
                            state.lastBtEventDevice?.contains(cond.param1, ignoreCase = true) == true)
                }
            }
            TriggerType.BLUETOOTH_DISCONNECT -> {
                state.lastBtEventType == TriggerType.BLUETOOTH_DISCONNECT &&
                    (cond.param1.isBlank() || state.lastBtEventDevice?.contains(cond.param1, ignoreCase = true) == true)
            }
            TriggerType.DRIVING_ENTER -> state.isDriving || state.lastDrivingEvent == TriggerType.DRIVING_ENTER
            TriggerType.DRIVING_EXIT -> !state.isDriving && state.lastDrivingEvent == TriggerType.DRIVING_EXIT
            TriggerType.LOCATION_ENTER -> state.activeGeofences.any { it == cond.id }
            TriggerType.LOCATION_EXIT -> !state.activeGeofences.any { it == cond.id }
            TriggerType.WEATHER_RAIN -> state.isRaining
            TriggerType.WEATHER_TEMP_ABOVE -> {
                val threshold = cond.param1.toDoubleOrNull() ?: 30.0
                (state.temperatureC ?: -999.0) >= threshold
            }
            TriggerType.WEATHER_TEMP_BELOW -> {
                val threshold = cond.param1.toDoubleOrNull() ?: 15.0
                (state.temperatureC ?: 999.0) <= threshold
            }
            TriggerType.TIME_WINDOW -> isNowInTimeWindow(cond.param1, cond.param2)
            TriggerType.POWER_CONNECTED -> state.isCharging || state.lastPowerEvent == TriggerType.POWER_CONNECTED
            TriggerType.POWER_DISCONNECTED -> !state.isCharging && state.lastPowerEvent == TriggerType.POWER_DISCONNECTED
            TriggerType.WIFI_CONNECTED -> {
                if (cond.param1.isBlank()) !state.wifiSsid.isNullOrBlank()
                else state.wifiSsid?.contains(cond.param1, ignoreCase = true) == true
            }
        }
        return if (cond.negated) !raw else raw
    }

    private fun isNowInTimeWindow(startStr: String, endStr: String): Boolean {
        val startMin = parseMinutes(startStr) ?: return true
        val endMin = parseMinutes(endStr) ?: return true
        val cal = Calendar.getInstance()
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return if (startMin <= endMin) {
            nowMin in startMin..endMin
        } else {
            nowMin >= startMin || nowMin <= endMin
        }
    }

    private fun parseMinutes(hhmm: String): Int? {
        val parts = hhmm.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }
}
