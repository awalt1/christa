package io.github.awalt1.christa.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Löst beim Berühren aus (Touch-Down, ADR 0012), nicht erst beim Loslassen.
 * Die Sperrzeit gegen Doppelauslösung prüft der Controller.
 */
fun Modifier.onTouchDown(label: String, enabled: Boolean = true, action: () -> Unit): Modifier =
    this
        .semantics {
            role = Role.Button
            onClick(label) { if (enabled) action(); enabled }
        }
        .pointerInput(enabled, action) {
            if (!enabled) return@pointerInput
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    // Nur ein echtes Aufsetzen zählt. Eine Kachel, die erst nach dem Aufsetzen unter dem Finger
                    // erscheint (neue Ebene), bekommt den liegenden Finger sonst als neue Berührung gemeldet.
                    if (event.type != PointerEventType.Press) continue
                    val down = event.changes.firstOrNull { it.pressed && !it.previousPressed } ?: continue
                    down.consume()
                    action()
                }
            }
        }

/**
 * Löst erst aus, wenn die Berührung [holdMs] lang gehalten wird (Zahnrad, ADR 0012).
 * [onProgress] meldet den Beginn (`true`) und das Ende (`false`) des Haltens für die Anzeige.
 */
fun Modifier.onLongHold(holdMs: Long, onProgress: (Boolean) -> Unit, action: () -> Unit): Modifier =
    this.pointerInput(holdMs, action) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false).consume()
            onProgress(true)
            // `null` nur bei Ablauf der Zeit; Loslassen oder Abbruch liefern `true`.
            val endedEarly = withTimeoutOrNull(holdMs) { waitForUpOrCancellation(); true }
            onProgress(false)
            if (endedEarly == null) {
                action()
                // Bis zum Loslassen nichts weiter auslösen.
                waitForUpOrCancellation()
            }
        }
    }
