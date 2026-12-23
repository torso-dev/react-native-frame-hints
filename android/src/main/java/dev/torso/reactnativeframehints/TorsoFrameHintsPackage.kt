package dev.torso.reactnativeframehints

import com.facebook.react.BaseReactPackage
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.module.model.ReactModuleInfo
import com.facebook.react.module.model.ReactModuleInfoProvider

/** Registers the TorsoFrameHints TurboModule for autolinking. */
class TorsoFrameHintsPackage : BaseReactPackage() {
  override fun getModule(name: String, reactContext: ReactApplicationContext): NativeModule? =
    if (name == TorsoFrameHintsModule.NAME) TorsoFrameHintsModule(reactContext) else null

  override fun getReactModuleInfoProvider() = ReactModuleInfoProvider {
    mapOf(
      TorsoFrameHintsModule.NAME to
        ReactModuleInfo(TorsoFrameHintsModule.NAME, TorsoFrameHintsModule.NAME, false, false, false, true),
    )
  }
}
