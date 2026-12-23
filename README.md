# @torso/react-native-frame-hints

Keeps React Native animations and live charts smooth on Android by telling Android how long each
frame may take, so it runs the CPU fast enough to keep up.

## Why

Android sets each CPU core's speed from how busy its threads are. In React Native, a frame's work
is split between the JS thread and the UI thread, so neither looks very busy and Android keeps the
cores slow. On a Pixel 10 Pro XL, a live Skia chart ran at 60 frames a second on cores at
400–900 MHz (of 3 GHz), and at over 100 only while a finger on the screen boosted them.

This package opens an Android
[Performance Hint](https://developer.android.com/reference/android/os/PerformanceHintManager)
session for those two threads, with a target of one display frame, and reports how long each
frame took. When frames run late, Android raises the clock speed.

## Install

```sh
npm install @torso/react-native-frame-hints
```

Needs React Native 0.80 or later. It links automatically on Android. There's nothing to install
on iOS.

## Use

```tsx
import { useFrameHints } from "@torso/react-native-frame-hints";

// Only while the screen is visible and something is moving: the hint uses more battery.
useFrameHints(isFocused && playing, { highRefresh: true });
```

Options:

- `fps`: the frame rate to keep up. Defaults to the display's current rate, or its fastest rate
  with `highRefresh`.
- `highRefresh`: also ask for the display's fastest refresh rate while the hint is held. Without
  it, Android may run a 120 Hz display at 60 Hz for your app.

Outside React, `holdFrameHints(options)` does the same and returns a function that releases it.
`frameHintsSupported()` tells you whether the device supports the hints.

- Holds are counted, so two charts on screen share one session, at the higher frame rate.
- The session closes while the app is in the background and opens again when it returns.
- On iOS, on Android before 12, and on devices without Performance Hint support, nothing happens.

## Contributing

Issues and pull requests are welcome: see
[CONTRIBUTING.md](https://github.com/torso-dev/react-native-frame-hints/blob/main/CONTRIBUTING.md).

## Licence

[MIT](https://github.com/torso-dev/react-native-frame-hints/blob/main/LICENSE)
