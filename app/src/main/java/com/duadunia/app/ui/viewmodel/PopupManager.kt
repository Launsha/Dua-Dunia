package com.duadunia.app.ui.viewmodel

import com.duadunia.app.config.RandomEventDefinition
import com.duadunia.app.engine.AutoRunSummary
import com.duadunia.app.engine.BattleReport
import com.duadunia.app.engine.ExploreOutcome
import com.duadunia.app.engine.RelationshipConflictState
import com.duadunia.app.engine.RelationshipSceneCard
import kotlin.math.max

object PopupConfig {
    const val POPUP_IDLE_WAIT_MS = 2_000L
    const val TOAST_AUTO_DISMISS_MS = 2_500L
    const val TOAST_MAX_VISIBLE = 2
}

enum class PopupPriority(val rank: Int) {
    MINOR(1),
    NORMAL(2),
    CRITICAL(3)
}

sealed class PopupPayload(
    val kindKey: String,
    val priority: PopupPriority,
    val dismissibleOutside: Boolean,
    val defaultBypassCooldown: Boolean = false
) {
    data class BossResult(val report: BattleReport) :
        PopupPayload("BOSS_RESULT", PopupPriority.CRITICAL, dismissibleOutside = true)

    data class LevelUp(
        val newLevel: Int,
        val questName: String,
        val oldLevel: Int? = null
    ) : PopupPayload("LEVEL_UP", PopupPriority.CRITICAL, dismissibleOutside = true)

    data class Ending(
        val totalDays: Int,
        val questsWon: Int,
        val totalMoneyEarnedFormatted: String,
        val canRebirth: Boolean
    ) : PopupPayload("ENDING", PopupPriority.CRITICAL, dismissibleOutside = true)

    data class AutoRunSummaryPopup(
        val questName: String,
        val summary: AutoRunSummary,
        val finalLevel: Int,
        val completedGoalTitles: List<String>,
        val unlockToasts: List<String>
    ) : PopupPayload("AUTO_RUN_SUMMARY", PopupPriority.NORMAL, dismissibleOutside = true)

    data class RandomEventPopup(val event: RandomEventDefinition) :
        PopupPayload("RANDOM_EVENT", PopupPriority.NORMAL, dismissibleOutside = false)

    data class RelConflictPopup(val conflict: RelationshipConflictState) :
        PopupPayload("REL_CONFLICT", PopupPriority.NORMAL, dismissibleOutside = false)

    data class RelScenePopup(val scene: RelationshipSceneCard) :
        PopupPayload("REL_SCENE", PopupPriority.NORMAL, dismissibleOutside = true)

    data class GoalCompletePopup(val titles: List<String>) :
        PopupPayload("GOAL_COMPLETE", PopupPriority.NORMAL, dismissibleOutside = true)

    data class ExploreOutcomePopup(val outcome: ExploreOutcome) :
        PopupPayload("EXPLORE_OUTCOME", PopupPriority.NORMAL, dismissibleOutside = true)

    object QuickRecovery :
        PopupPayload("QUICK_RECOVERY", PopupPriority.NORMAL, dismissibleOutside = true, defaultBypassCooldown = true)

    object ConfirmNewGame :
        PopupPayload("CONFIRM_NEW_GAME", PopupPriority.NORMAL, dismissibleOutside = false, defaultBypassCooldown = true)

    object DebugMenu :
        PopupPayload("DEBUG_MENU", PopupPriority.NORMAL, dismissibleOutside = true, defaultBypassCooldown = true)
}

data class QueuedPopup(
    val id: Long,
    val dedupKey: String,
    val priority: PopupPriority,
    val bypassCooldown: Boolean,
    val enqueuedAtMs: Long,
    val payload: PopupPayload
)

data class ToastEntry(
    val id: Long,
    val text: String,
    val isError: Boolean,
    val createdAtMs: Long
)

data class PopupManagerState(
    val active: QueuedPopup? = null,
    val queue: List<QueuedPopup> = emptyList(),
    val lastTapAtMs: Long = 0L,
    val toasts: List<ToastEntry> = emptyList()
)

class PopupQueueReducer {
    private var seq: Long = 0L

    fun enqueue(
        state: PopupManagerState,
        payload: PopupPayload,
        dedupKey: String = payload.kindKey,
        bypassCooldown: Boolean = payload.defaultBypassCooldown,
        nowMs: Long = System.currentTimeMillis()
    ): PopupManagerState {
        if (state.active?.dedupKey == dedupKey || state.queue.any { it.dedupKey == dedupKey }) {
            return state
        }

        val entry = QueuedPopup(
            id = ++seq,
            dedupKey = dedupKey,
            priority = payload.priority,
            bypassCooldown = bypassCooldown,
            enqueuedAtMs = nowMs,
            payload = payload
        )

        if (bypassCooldown && (state.active == null || state.active.payload.dismissibleOutside || payload is PopupPayload.QuickRecovery)) {
            val pushedBack = if (state.active != null) listOf(state.active.copy(bypassCooldown = true)) + state.queue else state.queue
            return state.copy(
                active = entry,
                queue = sortQueue(pushedBack)
            )
        }

        return state.copy(queue = sortQueue(state.queue + entry))
    }

    fun recordTap(state: PopupManagerState, nowMs: Long = System.currentTimeMillis()): PopupManagerState {
        return state.copy(lastTapAtMs = nowMs)
    }

    fun nextWaitMs(state: PopupManagerState, nowMs: Long = System.currentTimeMillis()): Long? {
        if (state.active != null || state.queue.isEmpty()) return null
        val head = state.queue.first()
        if (head.bypassCooldown) return 0L
        val elapsed = max(0L, nowMs - state.lastTapAtMs)
        return max(0L, PopupConfig.POPUP_IDLE_WAIT_MS - elapsed)
    }

    fun promoteIfReady(state: PopupManagerState, nowMs: Long = System.currentTimeMillis()): PopupManagerState {
        val wait = nextWaitMs(state, nowMs) ?: return state
        if (wait > 0L) return state
        val head = state.queue.first()
        return state.copy(
            active = head,
            queue = state.queue.drop(1)
        )
    }

    fun dismissActive(state: PopupManagerState, force: Boolean = false): PopupManagerState {
        val current = state.active ?: return state
        if (!force && !current.payload.dismissibleOutside) return state
        return state.copy(active = null)
    }

    fun dismissByKind(state: PopupManagerState, kindKey: String): PopupManagerState {
        val nextActive = if (state.active?.payload?.kindKey == kindKey) null else state.active
        val nextQueue = state.queue.filterNot { it.payload.kindKey == kindKey }
        if (nextActive == state.active && nextQueue.size == state.queue.size) return state
        return state.copy(active = nextActive, queue = nextQueue)
    }

    fun pushToast(
        state: PopupManagerState,
        text: String,
        isError: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ): PopupManagerState {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return state
        val next = ToastEntry(
            id = ++seq,
            text = trimmed,
            isError = isError,
            createdAtMs = nowMs
        )
        val combined = (state.toasts + next).let { list ->
            if (list.size > PopupConfig.TOAST_MAX_VISIBLE) {
                list.takeLast(PopupConfig.TOAST_MAX_VISIBLE)
            } else {
                list
            }
        }
        return state.copy(toasts = combined)
    }

    fun pruneToasts(state: PopupManagerState, nowMs: Long = System.currentTimeMillis()): PopupManagerState {
        val alive = state.toasts.filter { nowMs - it.createdAtMs < PopupConfig.TOAST_AUTO_DISMISS_MS }
        return if (alive.size == state.toasts.size) state else state.copy(toasts = alive)
    }

    fun dismissToast(state: PopupManagerState, id: Long): PopupManagerState {
        return state.copy(toasts = state.toasts.filterNot { it.id == id })
    }

    private fun sortQueue(list: List<QueuedPopup>): List<QueuedPopup> {
        return list.sortedWith(
            compareByDescending<QueuedPopup> { it.priority.rank }
                .thenBy { it.enqueuedAtMs }
                .thenBy { it.id }
        )
    }
}
