package com.example.ui.editor

import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import kotlin.math.roundToInt

enum class TouchInputKind {
    STYLUS,
    STYLUS_ERASER,
    FINGER,
    PALM
}

data class RawPointerSnapshot(
    val pointerId: Int,
    val x: Float,
    val y: Float,
    val toolType: Int,
    val touchMajorPx: Float,
    val touchMinorPx: Float,
    val size: Float,
    val tilt: Float,
    val isHardwareStylus: Boolean,
    val isFlagCanceled: Boolean,
    val timestampMs: Long
)

object TouchInputTracker {
    var lastInputDiagnostic by mutableStateOf<String?>(null)
        private set

    var lastClassifiedKind by mutableStateOf<TouchInputKind?>(null)
        private set

    private val activeRawPointers = mutableListOf<RawPointerSnapshot>()
    private var isStylusHovering: Boolean = false
    private var lastStylusActivityMs: Long = 0L
    private var lastDiagnosticUpdateMs: Long = 0L

    fun onRawGenericMotionEvent(ev: MotionEvent) {
        if (ev.pointerCount <= 0) return
        val now = SystemClock.uptimeMillis()
        var foundStylus = false
        var primaryTool = MotionEvent.TOOL_TYPE_UNKNOWN

        for (i in 0 until ev.pointerCount) {
            val toolType = ev.getToolType(i)
            val tilt = ev.getAxisValue(MotionEvent.AXIS_TILT, i)
            val stylusButtons = ev.buttonState and (
                MotionEvent.BUTTON_STYLUS_PRIMARY or MotionEvent.BUTTON_STYLUS_SECONDARY
            )
            val isPointerStylus = toolType == MotionEvent.TOOL_TYPE_STYLUS ||
                toolType == MotionEvent.TOOL_TYPE_ERASER ||
                (ev.pointerCount == 1 && ev.isFromSource(InputDevice.SOURCE_STYLUS)) ||
                tilt > 0.05f ||
                stylusButtons != 0
            if (isPointerStylus) {
                foundStylus = true
                primaryTool = toolType
                break
            }
        }

        if (!foundStylus) return

        when (ev.actionMasked) {
            MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE -> {
                isStylusHovering = true
                lastStylusActivityMs = now
                val label = if (primaryTool == MotionEvent.TOOL_TYPE_ERASER) {
                    "Active Stylus Eraser Hovering"
                } else {
                    "Active Stylus Hovering (Palm Guard ON)"
                }
                publishDiagnostic(TouchInputKind.STYLUS, label, now)
            }
            MotionEvent.ACTION_HOVER_EXIT -> {
                isStylusHovering = false
                lastStylusActivityMs = now
            }
        }
    }

    fun onRawTouchEvent(ev: MotionEvent) {
        val now = SystemClock.uptimeMillis()
        val isFlagCanceled = Build.VERSION.SDK_INT >= 33 &&
            (ev.flags and MotionEvent.FLAG_CANCELED) != 0

        fun snapshotAt(index: Int): RawPointerSnapshot {
            val toolType = ev.getToolType(index)
            val tilt = ev.getAxisValue(MotionEvent.AXIS_TILT, index)
            val stylusButtons = ev.buttonState and (
                MotionEvent.BUTTON_STYLUS_PRIMARY or MotionEvent.BUTTON_STYLUS_SECONDARY
            )
            val isHwStylus = toolType == MotionEvent.TOOL_TYPE_STYLUS ||
                toolType == MotionEvent.TOOL_TYPE_ERASER ||
                (ev.pointerCount == 1 && ev.isFromSource(InputDevice.SOURCE_STYLUS)) ||
                tilt > 0.05f ||
                stylusButtons != 0
            return RawPointerSnapshot(
                pointerId = ev.getPointerId(index),
                x = ev.getX(index),
                y = ev.getY(index),
                toolType = toolType,
                touchMajorPx = ev.getTouchMajor(index),
                touchMinorPx = ev.getTouchMinor(index),
                size = ev.getSize(index),
                tilt = tilt,
                isHardwareStylus = isHwStylus,
                isFlagCanceled = isFlagCanceled,
                timestampMs = now
            )
        }

        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activeRawPointers.clear()
                if (ev.pointerCount > 0) {
                    activeRawPointers.add(snapshotAt(0))
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_MOVE -> {
                activeRawPointers.clear()
                for (i in 0 until ev.pointerCount) {
                    activeRawPointers.add(snapshotAt(i))
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val liftedId = ev.getPointerId(ev.actionIndex)
                activeRawPointers.clear()
                for (i in 0 until ev.pointerCount) {
                    if (ev.getPointerId(i) != liftedId) {
                        activeRawPointers.add(snapshotAt(i))
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activeRawPointers.clear()
            }
        }

        if (activeRawPointers.any { it.isHardwareStylus }) {
            isStylusHovering = false
            lastStylusActivityMs = now
        }
    }

    fun classifyPointer(
        windowPos: Offset,
        composeType: PointerType,
        density: Float,
        universalStylusMode: Boolean
    ): TouchInputKind {
        val now = SystemClock.uptimeMillis()
        val safeDensity = density.coerceAtLeast(1f)

        if (composeType == PointerType.Eraser) {
            publishDiagnostic(TouchInputKind.STYLUS_ERASER, "Active Stylus • Hardware Eraser", now)
            return TouchInputKind.STYLUS_ERASER
        }
        if (composeType == PointerType.Stylus) {
            val matchedStylus = findNearestRawPointer(windowPos, safeDensity)
            val pressureOrTilt = if (matchedStylus != null && matchedStylus.tilt > 0.05f) {
                " • Tilt ${(matchedStylus.tilt * 57.3f).roundToInt()}°"
            } else ""
            publishDiagnostic(TouchInputKind.STYLUS, "Active Stylus • Native Digitizer$pressureOrTilt", now)
            return TouchInputKind.STYLUS
        }

        val raw = findNearestRawPointer(windowPos, safeDensity)
        if (raw != null) {
            if (raw.isHardwareStylus) {
                val kind = if (raw.toolType == MotionEvent.TOOL_TYPE_ERASER) {
                    TouchInputKind.STYLUS_ERASER
                } else {
                    TouchInputKind.STYLUS
                }
                publishDiagnostic(kind, "Active Stylus • Hardware Pen", now)
                return kind
            }

            val majorDp = raw.touchMajorPx / safeDensity
            val minorDp = raw.touchMinorPx / safeDensity
            val isGiantPalmArea = raw.touchMajorPx > 0f &&
                majorDp >= 65f &&
                (raw.touchMinorPx <= 0f || minorDp >= 34f)
            val stylusCurrentlyDown = activeRawPointers.any { it.isHardwareStylus }
            val activeHoverGuard = isStylusHovering || (now - lastStylusActivityMs) <= 80L

            if (raw.isFlagCanceled || isGiantPalmArea || stylusCurrentlyDown || activeHoverGuard) {
                val reason = when {
                    raw.isFlagCanceled -> "OS Flag"
                    stylusCurrentlyDown || activeHoverGuard -> "Stylus Guard"
                    else -> "${majorDp.roundToInt()}dp area"
                }
                publishDiagnostic(TouchInputKind.PALM, "Palm Rejected ($reason)", now)
                return TouchInputKind.PALM
            }

            if (universalStylusMode && raw.touchMajorPx >= 0.5f && majorDp <= 8.5f && raw.size < 0.05f) {
                publishDiagnostic(
                    TouchInputKind.STYLUS,
                    "Universal Active Pen • Tip ${majorDp.roundToInt()}dp",
                    now
                )
                return TouchInputKind.STYLUS
            }

            val sizeNote = if (raw.touchMajorPx > 0f) " • ${majorDp.roundToInt()}dp" else ""
            publishDiagnostic(TouchInputKind.FINGER, "Finger Touch$sizeNote", now)
            return TouchInputKind.FINGER
        }

        if (isStylusHovering || activeRawPointers.any { it.isHardwareStylus }) {
            publishDiagnostic(TouchInputKind.PALM, "Palm Rejected (Stylus Guard)", now)
            return TouchInputKind.PALM
        }

        publishDiagnostic(TouchInputKind.FINGER, "Finger Touch", now)
        return TouchInputKind.FINGER
    }

    private fun findNearestRawPointer(windowPos: Offset, density: Float): RawPointerSnapshot? {
        if (activeRawPointers.isEmpty()) return null
        val maxDistSq = (72f * density).let { it * it }
        var best: RawPointerSnapshot? = null
        var bestDistSq = Float.MAX_VALUE
        for (i in activeRawPointers.indices) {
            val candidate = activeRawPointers[i]
            val dx = candidate.x - windowPos.x
            val dy = candidate.y - windowPos.y
            val distSq = dx * dx + dy * dy
            if (distSq < bestDistSq) {
                bestDistSq = distSq
                best = candidate
            }
        }
        return if (bestDistSq <= maxDistSq) best else null
    }

    private fun publishDiagnostic(kind: TouchInputKind, summary: String, nowMs: Long) {
        if (lastClassifiedKind != kind || nowMs - lastDiagnosticUpdateMs >= 180L) {
            lastClassifiedKind = kind
            lastInputDiagnostic = summary
            lastDiagnosticUpdateMs = nowMs
        }
    }
}
