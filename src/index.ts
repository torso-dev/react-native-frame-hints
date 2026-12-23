/**
 * Holds an Android Performance Hint session for the JS and UI threads while something animates,
 * so Android clocks the CPU up to finish each frame in time. Holds are counted and share one
 * session. It's closed while the app is in the background. Does nothing on iOS.
 */
import { useEffect } from "react";
import { AppState, Platform, type NativeEventSubscription } from "react-native";

import Native from "./NativeTorsoFrameHints";

export interface FrameHintOptions {
  /**
   * The frame rate to keep up. Defaults to the display's current rate, or its fastest with
   * `highRefresh`.
   */
  fps?: number;
  /**
   * Also asks for the display's fastest refresh rate while held. Without it, Android may run a
   * 120 Hz display at 60 Hz for the app. Off by default.
   */
  highRefresh?: boolean;
}

const holds = new Set<FrameHintOptions>();
/** The open session's id, or 0. */
let session = 0;
let target = 0;
let high = false;
let frame = 0;
let last = 0;
let appState: NativeEventSubscription | null = null;

/** Reports the time between display frames as each frame's duration. */
const onFrame = (now: number) => {
  if (last) {
    Native?.report(now - last);
  }
  last = now;
  frame = requestAnimationFrame(onFrame);
};

const stopFrames = () => {
  cancelAnimationFrame(frame);
  last = 0;
};

const close = () => {
  if (!session) {
    return;
  }
  stopFrames();
  Native?.stop(session);
  session = 0;
};

/** Opens, reopens or closes the session to match the current holds. */
const sync = () => {
  if (!Native || holds.size === 0 || AppState.currentState !== "active") {
    close();
    if (holds.size === 0) {
      appState?.remove();
      appState = null;
    }
    return;
  }
  appState ??= AppState.addEventListener("change", sync);
  let wantsHigh = false;
  for (const h of holds) {
    wantsHigh ||= Boolean(h.highRefresh);
  }
  const displayFps = Native.refreshRate(wantsHigh);
  let fps = 0;
  for (const h of holds) {
    fps = Math.max(fps, h.fps ?? displayFps);
  }
  const ms = 1000 / Math.max(1, fps);
  if (session && ms === target && wantsHigh === high) {
    return;
  }
  // start() closes the open session itself. Calling stop() first could close the new one, since
  // stop() runs later.
  stopFrames();
  session = Native.start(ms, wantsHigh);
  if (!session) {
    return;
  }
  target = ms;
  high = wantsHigh;
  frame = requestAnimationFrame(onFrame);
};

/** Whether this device supports the hints: Android 12 or later, with Performance Hint support. */
export const frameHintsSupported = (): boolean =>
  Platform.OS === "android" && Native?.supported() === true;

/** Holds the hint until the returned function is called. Does nothing where it isn't supported. */
export const holdFrameHints = (options: FrameHintOptions = {}): (() => void) => {
  if (!frameHintsSupported()) {
    return () => {};
  }
  const hold = { ...options };
  holds.add(hold);
  sync();
  return () => {
    if (holds.delete(hold)) {
      sync();
    }
  };
};

/**
 * Holds the hint while `active` is true and the component is mounted. Pass whether the screen is
 * visible and something is moving, such as `isFocused && playing`.
 */
export const useFrameHints = (active: boolean, options: FrameHintOptions = {}): void => {
  const { fps, highRefresh } = options;
  useEffect(
    () => (active ? holdFrameHints({ fps, highRefresh }) : undefined),
    [active, fps, highRefresh],
  );
};
