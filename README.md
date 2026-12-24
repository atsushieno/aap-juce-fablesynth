# aap-juce-fablesynth: port of FableSynth to AAP

It is [georgi/fablesynth](https://github.com/georgi/fablesynth) (the JUCE
build under `juce/`) ported to
[AAP (Audio Plugins For Android)](https://github.com/atsushieno/aap-core),
using [aap-juce](https://github.com/atsushieno/aap-juce).

fablesynth's `juce/CMakeLists.txt` builds four JUCE plugins from one source
tree. This app packages all of them in one APK:

- **FableSynth WT-1** (`FableSynth` CMake target) — wavetable synthesizer
- **FableSynth DR-1** (`FableDrum`) — drum machine
- **FableSynth BL-1** (`FableBass`) — acid bassline synth
- **FableSynth SQ-4** (`FableSeq`) — session launcher hosting the other three engines

They are hosted by one `AudioPluginService` in one process, and each plugin
library has its own JUCE runtime. It requires some tweaks to the usual
aap-juce app setup (e.g. we do not compile the JUCE Java sources); see "More
Than One JUCE Plugin Library in an App" in aap-juce `docs/JUCE_GUI_SUPPORT.md`.
Each plugin is additionally exposed as its own MIDI device (see
`MidiDeviceServices.kt`).

fablesynth's own `juce/CMakeLists.txt` fetches JUCE 8.0.4 via FetchContent.
`aap-juce-support.patch` replaces that with `aap_juce_configure`'s own
CPM-backed fetch (`JUCE_CPM_ARGS`, same pattern as e.g. aap-juce-frequalizer),
using the *same* `GIT_REPOSITORY`/`GIT_TAG` fablesynth itself declares — so
the JUCE source is identical, just fetched and patched for Android through
aap-juce's cache instead of fablesynth's own unpatched FetchContent. aap-juce
did not have a patch set for exactly 8.0.4; `external/aap-juce/juce-patches/8.0.4/`
holds the handful of patches that needed re-authoring against its actual code
shape (most of the 8.0.x patch set applies to 8.0.4 unchanged).

The drum sample audio (`assets/drum-samples/`) is baked into generated C++
arrays (`source/drum/dsp/OneShotSamples.gen.cpp`,
`source/drum/dsp/SampledTables.gen.cpp`) rather than shipped as separate
asset files, so there was no large-asset trimming to do (unlike e.g.
aap-juce-vaporizer2's presets/wavetables).

## Building

`./gradlew build` (or open in Android Studio) builds the app.

## Known gaps / follow-up

- `gradle/libs.versions.toml`'s `agp` version must match the one
  `external/aap-core/gradle/libs.versions.toml` itself builds with. A mismatch
  (seen between AGP 9.4.1 here vs. 9.5.3 in aap-core) makes AGP's Prefab
  consumption of the local `androidaudioplugin` submodule degrade silently to
  a headers-only `INTERFACE IMPORTED` CMake target for some of aap-core's own
  modules (e.g. `androidaudioplugin-js-controller`), which then fails to link
  with "undefined symbol" errors for `aap::*` — not caused by anything in this
  port. Clearing every module's `.cxx/` (including aap-core's own) does not
  fix this; only matching the AGP version did.
- `FableSynth`'s Serum-preset-import helper (`FableSerumImport`, which hosts
  the user's own VST3 Serum) is skipped on Android by
  `aap-juce-support.patch`: VST3 hosting is desktop-only and is not a
  dependency of the plugin itself.
- The parameter agent (`juce/codeact`, `juce/source/agent`) pulls in
  QuickJS-NG via CMake `FetchContent` and talks to OpenRouter over HTTP, which
  needs the `INTERNET` permission in `AndroidManifest.xml` (without it, JUCE's
  Android HTTP code aborts the plugin process as soon as the panel opens). It
  has not been verified on Android beyond that and may need further porting
  work (async JUCE networking/file dialogs, per aap-juce's porting guide).
- Native JUCE GUI support (`gui:ui-view-factory` in `aap_metadata.xml`)
  follows the same setup as other aap-juce ports, but has not yet been
  verified against FableSynth's editors (popup menus, the wavetable editor,
  the agent panel) — see "Popup Menus and Dialogs" in
  `external/aap-juce/docs/JUCE_GUI_SUPPORT.md` if controls misbehave.

## License

fablesynth is released under the AGPLv3 license.

aap-juce-fablesynth is released under the AGPLv3 license.
