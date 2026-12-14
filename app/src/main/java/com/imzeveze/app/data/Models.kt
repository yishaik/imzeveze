package com.imzeveze.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class TriggerType(val labelHe: String, val emoji: String) {
    BLUETOOTH_CONNECT("חיבור בלוטות'", "📡"),
    BLUETOOTH_DISCONNECT("ניתוק בלוטות'", "🔌"),
    DRIVING_ENTER("כניסה לנהיגה", "🚀"),
    DRIVING_EXIT("יציאה מנהיגה", "🅿️"),
    LOCATION_ENTER("הגעה למיקום", "📍"),
    LOCATION_EXIT("יציאה ממיקום", "🧭"),
    WEATHER_RAIN("יורד גשם", "🌧️"),
    WEATHER_TEMP_ABOVE("טמפרטורה מעל", "🔥"),
    WEATHER_TEMP_BELOW("טמפרטורה מתחת", "❄️"),
    TIME_WINDOW("טווח שעות", "⏰"),
    POWER_CONNECTED("חיבור למטען", "⚡"),
    POWER_DISCONNECTED("ניתוק ממטען", "🔋"),
    WIFI_CONNECTED("חיבור ל-Wi-Fi", "📶")
}

enum class LogicOperator(val labelHe: String) {
    AND("וגם"),
    OR("או")
}

enum class RuleStatus {
    ACTIVE,
    LOCKED_DELIVERY,
    HISTORY
}

data class TriggerCondition(
    val id: String = UUID.randomUUID().toString(),
    val type: TriggerType,
    val negated: Boolean = false,
    val param1: String = "", // e.g., BT device name, Wi-Fi SSID, Lat, Temp threshold, Start Hour
    val param2: String = "", // e.g., Lon, End Hour
    val radiusMeters: Float = 150f
) {
    fun describeHe(): String {
        val prefix = if (negated) "לא " else ""
        return when (type) {
            TriggerType.BLUETOOTH_CONNECT -> "${prefix}חיבור ל-${param1.ifBlank { "כל בלוטות'" }}"
            TriggerType.BLUETOOTH_DISCONNECT -> "${prefix}ניתוק מ-${param1.ifBlank { "כל בלוטות'" }}"
            TriggerType.DRIVING_ENTER -> "${prefix}כניסה למצב נהיגה"
            TriggerType.DRIVING_EXIT -> "${prefix}יציאה ממצב נהיגה"
            TriggerType.LOCATION_ENTER -> "${prefix}הגעה לאזור (${param1.ifBlank { "מיקום" }})"
            TriggerType.LOCATION_EXIT -> "${prefix}יציאה מאזור (${param1.ifBlank { "מיקום" }})"
            TriggerType.WEATHER_RAIN -> "${prefix}יורד גשם בחוץ"
            TriggerType.WEATHER_TEMP_ABOVE -> "${prefix}חם מ-${param1.ifBlank { "30" }}°"
            TriggerType.WEATHER_TEMP_BELOW -> "${prefix}קר מ-${param1.ifBlank { "15" }}°"
            TriggerType.TIME_WINDOW -> "${prefix}בין ${param1.ifBlank { "08:00" }} ל-${param2.ifBlank { "22:00" }}"
            TriggerType.POWER_CONNECTED -> "${prefix}הטלפון בטעינה"
            TriggerType.POWER_DISCONNECTED -> "${prefix}ניתוק מהמטען"
            TriggerType.WIFI_CONNECTED -> "${prefix}Wi-Fi: ${param1.ifBlank { "מחובר" }}"
        }
    }
}

data class ChecklistItem(
    val text: String,
    val checked: Boolean = false
)

@Entity(tableName = "rules")
data class ImzevezeRule(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val linkUrl: String = "",
    val checklist: List<ChecklistItem> = emptyList(),
    val conditions: List<TriggerCondition> = emptyList(),
    val logicOperator: LogicOperator = LogicOperator.AND,
    val enabled: Boolean = true,
    val oneShot: Boolean = true,
    val cooldownMinutes: Int = 30,
    val speakAloudTts: Boolean = false,
    val tag: String = "כללי",
    val status: RuleStatus = RuleStatus.ACTIVE,
    val senderName: String = "",
    val crewMember: String = "",
    val lastTriggeredAt: Long = 0L,
    val lastTriggerSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String,
    val details: String,
    val triggeredRuleTitle: String? = null
)

data class DeepLinkPayload(
    val title: String,
    val message: String,
    val linkUrl: String = "",
    val senderName: String = "Planet Express Crew",
    val conditions: List<TriggerCondition>,
    val logicOperator: LogicOperator = LogicOperator.AND,
    val speakAloudTts: Boolean = false
)

object RuleTemplates {
    val all = listOf(
        ImzevezeRule(
            title = "לא לשכוח כלום באוטו 🚗",
            message = "בדוק את הבגאז', הארנק והמפתחות לפני שנועלים!",
            conditions = listOf(
                TriggerCondition(type = TriggerType.DRIVING_EXIT),
                TriggerCondition(type = TriggerType.BLUETOOTH_DISCONNECT, param1 = "Car")
            ),
            logicOperator = LogicOperator.OR,
            oneShot = false,
            cooldownMinutes = 15,
            speakAloudTts = true,
            tag = "רכב",
            crewMember = "LEELA"
        ),
        ImzevezeRule(
            title = "פלייליסט ליום גשום",
            message = "יורד גשם וחיברת אוזניות — זמן למוזיקה טובה.",
            conditions = listOf(
                TriggerCondition(type = TriggerType.WEATHER_RAIN),
                TriggerCondition(type = TriggerType.BLUETOOTH_CONNECT, param1 = "Buds")
            ),
            logicOperator = LogicOperator.AND,
            oneShot = false,
            cooldownMinutes = 120,
            tag = "אישי",
            crewMember = "ZOIDBERG"
        ),
        ImzevezeRule(
            title = "סיום יום עבודה בנהיגה",
            message = "התחברת לרכב אחרי 17:00 — צריך לעבור בסופר או להתקשר למישהו?",
            conditions = listOf(
                TriggerCondition(type = TriggerType.DRIVING_ENTER),
                TriggerCondition(type = TriggerType.TIME_WINDOW, param1 = "17:00", param2 = "21:00")
            ),
            logicOperator = LogicOperator.AND,
            oneShot = false,
            cooldownMinutes = 180,
            speakAloudTts = true,
            tag = "רכב",
            crewMember = "FRY"
        ),
        ImzevezeRule(
            title = "מטען לפני שינה",
            message = "חיברת לטעינה בלילה — תבדוק שהשעון המעורר מכוון למחר.",
            conditions = listOf(
                TriggerCondition(type = TriggerType.POWER_CONNECTED),
                TriggerCondition(type = TriggerType.TIME_WINDOW, param1 = "22:00", param2 = "02:00")
            ),
            logicOperator = LogicOperator.AND,
            oneShot = false,
            cooldownMinutes = 360,
            tag = "בית",
            crewMember = "BENDER"
        )
    )
}
