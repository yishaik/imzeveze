package com.imzeveze.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.imzeveze.app.data.*
import com.imzeveze.app.engine.RuleEvaluator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ImzevezeViewModel(app: Application) : AndroidViewModel(app) {
    private val db = ImzevezeDatabase.getInstance(app)
    private val ruleDao = db.ruleDao()
    private val logDao = db.activityLogDao()

    val rules: StateFlow<List<ImzevezeRule>> = ruleDao.observeAllRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ActivityLogEntry>> = logDao.observeRecentLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveRule(rule: ImzevezeRule) {
        viewModelScope.launch { ruleDao.upsert(rule) }
    }

    fun toggleRule(rule: ImzevezeRule) {
        viewModelScope.launch { ruleDao.upsert(rule.copy(enabled = !rule.enabled)) }
    }

    fun deleteRule(rule: ImzevezeRule) {
        viewModelScope.launch { ruleDao.delete(rule) }
    }

    fun markRuleDone(rule: ImzevezeRule) {
        viewModelScope.launch {
            ruleDao.upsert(rule.copy(status = RuleStatus.HISTORY, enabled = false))
        }
    }

    fun reactivateRule(rule: ImzevezeRule) {
        viewModelScope.launch {
            ruleDao.upsert(rule.copy(status = RuleStatus.ACTIVE, enabled = true, lastTriggeredAt = 0L))
        }
    }

    fun testFire(rule: ImzevezeRule) {
        viewModelScope.launch {
            RuleEvaluator.testFireRule(getApplication(), rule)
        }
    }

    fun importLockedDelivery(payload: DeepLinkPayload) {
        viewModelScope.launch {
            val rule = ImzevezeRule(
                title = payload.title,
                message = payload.message,
                linkUrl = payload.linkUrl,
                conditions = payload.conditions,
                logicOperator = payload.logicOperator,
                speakAloudTts = payload.speakAloudTts,
                senderName = payload.senderName,
                status = RuleStatus.LOCKED_DELIVERY,
                enabled = true,
                oneShot = true,
                tag = "משלוח מחבר"
            )
            ruleDao.upsert(rule)
        }
    }

    fun clearLogs() {
        viewModelScope.launch { logDao.clearAll() }
    }

    fun exportRulesJson(): String {
        return Gson().toJson(rules.value)
    }
}
