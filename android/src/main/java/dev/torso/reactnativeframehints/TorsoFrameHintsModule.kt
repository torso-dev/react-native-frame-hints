package dev.torso.reactnativeframehints

import android.os.Build
import android.os.PerformanceHintManager
import android.os.Process
import android.view.Display
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.UiThreadUtil
import com.facebook.react.module.annotations.ReactModule

/**
 * A Performance Hint session (Android 12+) for the JS thread and the UI thread. The UI thread is
 * the main thread, so its id is the process id.
 *
 * `start` returns a value, so React Native calls it synchronously on the JS thread and it can read
 * that thread's id. `report` and `stop` return nothing, so they run later on the native modules
 * thread: hence the lock, and the session id that lets a late `stop` see it's out of date.
 *
 * With `highRefresh`, the activity's window asks for the display's fastest mode at its current
 * resolution while the session is open.
 */
@ReactModule(name = TorsoFrameHintsModule.NAME)
class TorsoFrameHintsModule(private val context: ReactApplicationContext) :
  NativeTorsoFrameHintsSpec(context) {
  // Any rather than PerformanceHintManager.Session, which doesn't exist before Android 12.
  private var session: Any? = null
  private var sessionId = 0

  // The window's mode before we changed it. Only used on the UI thread.
  private var savedMode: Int? = null

  override fun getName() = NAME

  override fun supported(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val manager = context.getSystemService(PerformanceHintManager::class.java) ?: return false
    return manager.preferredUpdateRateNanos > 0
  }

  @Synchronized
  override fun start(targetMs: Double, highRefresh: Boolean): Double {
    close()
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return 0.0
    val manager = context.getSystemService(PerformanceHintManager::class.java)
    val tids = intArrayOf(Process.myPid(), Process.myTid()).distinct().toIntArray()
    val target = (targetMs.coerceAtLeast(1.0) * 1_000_000).toLong()
    val opened = manager?.createHintSession(tids, target)
    if (opened == null) {
      restoreMode()
      return 0.0
    }
    session = opened
    sessionId += 1
    if (highRefresh) preferFastestMode() else restoreMode()
    return sessionId.toDouble()
  }

  @Synchronized
  override fun report(ms: Double) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || ms <= 0) return
    (session as? PerformanceHintManager.Session)?.reportActualWorkDuration((ms * 1_000_000).toLong())
  }

  @Synchronized
  override fun stop(id: Double) {
    if (id.toInt() != sessionId) return
    close()
    restoreMode()
  }

  override fun refreshRate(fastest: Boolean): Double {
    val display = display() ?: return 60.0
    val mode = if (fastest) fastestMode(display) else null
    return (mode?.refreshRate ?: display.refreshRate).toDouble()
  }

  override fun invalidate() {
    synchronized(this) { close() }
    restoreMode()
    super.invalidate()
  }

  private fun close() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) (session as? PerformanceHintManager.Session)?.close()
    session = null
  }

  @Suppress("DEPRECATION")
  private fun display(): Display? =
    context.currentActivity?.let {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) it.display else it.windowManager.defaultDisplay
    }

  private fun fastestMode(display: Display): Display.Mode? {
    val now = display.mode
    return display.supportedModes
      .filter { it.physicalWidth == now.physicalWidth && it.physicalHeight == now.physicalHeight }
      .maxByOrNull { it.refreshRate }
  }

  private fun preferFastestMode() {
    UiThreadUtil.runOnUiThread {
      val window = context.currentActivity?.window ?: return@runOnUiThread
      val fastest = display()?.let(::fastestMode) ?: return@runOnUiThread
      val attrs = window.attributes
      if (savedMode == null) savedMode = attrs.preferredDisplayModeId
      attrs.preferredDisplayModeId = fastest.modeId
      window.attributes = attrs
    }
  }

  private fun restoreMode() {
    UiThreadUtil.runOnUiThread {
      val saved = savedMode ?: return@runOnUiThread
      val window = context.currentActivity?.window ?: return@runOnUiThread
      val attrs = window.attributes
      attrs.preferredDisplayModeId = saved
      window.attributes = attrs
      savedMode = null
    }
  }

  companion object {
    const val NAME = "TorsoFrameHints"
  }
}
