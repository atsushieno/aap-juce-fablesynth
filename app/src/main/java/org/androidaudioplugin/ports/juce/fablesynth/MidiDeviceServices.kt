package org.androidaudioplugin.ports.juce.fablesynth

import android.content.Context
import androidx.annotation.RequiresApi
import org.androidaudioplugin.PluginInformation
import org.androidaudioplugin.hosting.AudioPluginHostHelper
import org.androidaudioplugin.midideviceservice.AudioPluginMidiDeviceService
import org.androidaudioplugin.midideviceservice.AudioPluginMidiUmpDeviceService

// Each of the four plugins (WT-1, DR-1, BL-1, SQ-4) is exposed as a MIDI device of its own, so a
// MIDI keyboard/sequencer app can route to a specific instrument within this package.
// (StandaloneAudioPluginMidiDeviceService would expose all the plugins in this package through one
// device, where it maps a port to a plugin by matching the device name and port name to the plugin name.)

private const val WT1_ID = "juceaap:fablesynth-wt1"
private const val DR1_ID = "juceaap:fablesynth-dr1"
private const val BL1_ID = "juceaap:fablesynth-bl1"
private const val SQ4_ID = "juceaap:fablesynth-sq4"

private fun getLocalPlugin(context: Context, pluginId: String): List<PluginInformation> =
    AudioPluginHostHelper.queryAudioPluginServices(context, context.packageName)
        .flatMap { it.plugins }.filter { it.pluginId == pluginId }

class WtMidiDeviceService : AudioPluginMidiDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, WT1_ID)
}

class DrumMidiDeviceService : AudioPluginMidiDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, DR1_ID)
}

class BassMidiDeviceService : AudioPluginMidiDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, BL1_ID)
}

class SeqMidiDeviceService : AudioPluginMidiDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, SQ4_ID)
}

@RequiresApi(35)
class WtMidiUmpDeviceService : AudioPluginMidiUmpDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, WT1_ID)
}

@RequiresApi(35)
class DrumMidiUmpDeviceService : AudioPluginMidiUmpDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, DR1_ID)
}

@RequiresApi(35)
class BassMidiUmpDeviceService : AudioPluginMidiUmpDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, BL1_ID)
}

@RequiresApi(35)
class SeqMidiUmpDeviceService : AudioPluginMidiUmpDeviceService() {
    override val plugins get() = getLocalPlugin(applicationContext, SQ4_ID)
}
