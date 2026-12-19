package com.subtrack.app.feedback

import android.content.Context
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManagerFactory
import kotlin.coroutines.resume
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine

private const val PREFS_NAME = "subcycler_play_review"
private const val FOREGROUND_MILLIS = "foreground_millis"
private const val REVIEW_FLOW_LAUNCHED = "review_flow_launched"
private const val REQUIRED_USAGE_MILLIS = 20 * 60_000L
private const val CHECKPOINT_INTERVAL_MILLIS = 60_000L

@Composable
internal fun PlayReviewEffect(activity: ComponentActivity, canPrompt: Boolean) {
    val windowInfo = LocalWindowInfo.current
    val isReady by rememberUpdatedState(canPrompt)

    LaunchedEffect(activity, windowInfo) {
        val preferences = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        activity.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (preferences.getBoolean(REVIEW_FLOW_LAUNCHED, false)) return@repeatOnLifecycle

            awaitReviewUsage(
                uptimeMillis = SystemClock::uptimeMillis,
                readElapsed = { preferences.getLong(FOREGROUND_MILLIS, 0L) },
                saveElapsed = { elapsed -> preferences.edit { putLong(FOREGROUND_MILLIS, elapsed) } }
            )
            snapshotFlow { isReady && windowInfo.isWindowFocused }.first { it }

            val manager = ReviewManagerFactory.create(activity.applicationContext)
            val reviewInfo = suspendCancellableCoroutine<ReviewInfo?> { continuation ->
                manager.requestReviewFlow().addOnCompleteListener { request ->
                    continuation.resume(if (request.isSuccessful) request.result else null)
                }
            } ?: return@repeatOnLifecycle

            if (isReady && windowInfo.isWindowFocused &&
                activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
                !preferences.getBoolean(REVIEW_FLOW_LAUNCHED, false)
            ) {
                // Play does not report whether it displayed the prompt or received a rating.
                preferences.edit { putBoolean(REVIEW_FLOW_LAUNCHED, true) }
                manager.launchReviewFlow(activity, reviewInfo)
            }
        }
    }
}

internal suspend fun awaitReviewUsage(
    uptimeMillis: () -> Long,
    readElapsed: () -> Long,
    saveElapsed: (Long) -> Unit
) {
    var elapsed = readElapsed()
    var checkpoint = uptimeMillis()

    fun saveCheckpoint() {
        val now = uptimeMillis()
        elapsed = (readElapsed() + (now - checkpoint)).coerceAtMost(REQUIRED_USAGE_MILLIS)
        checkpoint = now
        saveElapsed(elapsed)
    }

    try {
        while (elapsed < REQUIRED_USAGE_MILLIS) {
            delay(minOf(CHECKPOINT_INTERVAL_MILLIS, REQUIRED_USAGE_MILLIS - elapsed))
            saveCheckpoint()
        }
    } finally {
        if (elapsed < REQUIRED_USAGE_MILLIS) saveCheckpoint()
    }
}
