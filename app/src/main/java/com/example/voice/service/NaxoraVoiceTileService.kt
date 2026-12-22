package com.example.voice.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.example.MainActivity

/**
 * Quick Settings Tile ("Naxora Mic") allowing one-tap launch into Naxora Voice listening
 * directly from the Home Screen, lock screen, or any app.
 */
@RequiresApi(Build.VERSION_CODES.N)
class NaxoraVoiceTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = if (NaxoraVoiceService.isRunning.value) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = getString(com.example.R.string.voice_tile_label)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                subtitle = if (NaxoraVoiceService.isRunning.value) "Hands-free ON" else "Tap to talk"
            }
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            action = NaxoraVoiceService.ACTION_ASK_NAXORA
            putExtra(NaxoraVoiceService.EXTRA_OPEN_VOICE_ASSISTANT, true)
            putExtra(NaxoraVoiceService.EXTRA_START_VOICE_COMMAND, true)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                REQ_TILE_OPEN,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(launchIntent)
        }
    }

    private companion object {
        private const val REQ_TILE_OPEN = 5201
    }
}
