/**
 * The TorsoFrameHints TurboModule (Android only).
 *
 * Methods that return a value run synchronously on the JS thread. Methods that return nothing run
 * later, on React Native's native modules thread.
 */
import type { TurboModule } from "react-native";
import { TurboModuleRegistry } from "react-native";

export interface Spec extends TurboModule {
  /** Whether this device supports Performance Hint sessions (Android 12 or later, if the device does). */
  supported(): boolean;
  /**
   * Opens a session for the JS thread and the UI thread, closing any open one, with a target of
   * `targetMs` a frame. With `highRefresh` it also asks for the display's fastest mode. Runs on
   * the JS thread, which is how it gets that thread's id. Returns the session's id, or 0 if no
   * session could be opened.
   */
  start(targetMs: number, highRefresh: boolean): number;
  /** Reports how long one frame took, in milliseconds, to the open session. */
  report(ms: number): void;
  /**
   * Closes session `id` and puts the display mode back. Does nothing if `start` has opened a
   * newer session since: this runs later than it's called.
   */
  stop(id: number): void;
  /** The display's refresh rate: the current one, or with `fastest` its fastest at this resolution. */
  refreshRate(fastest: boolean): number;
}

export default TurboModuleRegistry.get<Spec>("TorsoFrameHints");
