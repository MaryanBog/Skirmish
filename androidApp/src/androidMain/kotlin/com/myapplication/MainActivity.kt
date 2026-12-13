package com.myapplication

import MainView
import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableStateOf
import common.engine.SoundEvents

class MainActivity : AppCompatActivity() {

    private lateinit var soundPlayer: AndroidSoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("skirmish_prefs", Context.MODE_PRIVATE)
        soundPlayer = AndroidSoundPlayer(this)

        SoundEvents.onCardPlay = { soundPlayer.play(GameSound.CARD_PLAY) }
        SoundEvents.onBoutClear = { soundPlayer.play(GameSound.BOUT_CLEAR) }
        SoundEvents.onTakeCards = { soundPlayer.play(GameSound.TAKE_CARDS) }
        SoundEvents.onOverload = { soundPlayer.play(GameSound.OVERLOAD) }
        SoundEvents.onRoundStart = { soundPlayer.play(GameSound.ROUND_START) }
        SoundEvents.onRoundWin = { soundPlayer.play(GameSound.ROUND_WIN) }

        val soundEnabled = mutableStateOf(prefs.getBoolean("sound_enabled", true))
        val musicEnabled = mutableStateOf(prefs.getBoolean("music_enabled", true))
        val trophies = mutableStateOf(prefs.getInt("trophies", 0))
        val seenHudTour = mutableStateOf(prefs.getBoolean("seen_hud_tour", false))

        soundPlayer.soundEnabled = soundEnabled.value
        soundPlayer.musicEnabled = musicEnabled.value
        if (musicEnabled.value) {
            soundPlayer.startMusic()
        }

        setContent {
            MainView(
                soundEnabled = soundEnabled.value,
                musicEnabled = musicEnabled.value,
                trophies = trophies.value,
                seenHudTour = seenHudTour.value,
                onHudTourCompleted = {
                    seenHudTour.value = true
                    prefs.edit().putBoolean("seen_hud_tour", true).apply()
                },
                onTrophyEarned = {
                    val updated = trophies.value + 1
                    trophies.value = updated
                    prefs.edit().putInt("trophies", updated).apply()
                },
                onToggleSound = {
                    soundEnabled.value = !soundEnabled.value
                    soundPlayer.soundEnabled = soundEnabled.value
                    prefs.edit().putBoolean("sound_enabled", soundEnabled.value).apply()
                },
                onToggleMusic = {
                    musicEnabled.value = !musicEnabled.value
                    soundPlayer.musicEnabled = musicEnabled.value
                    prefs.edit().putBoolean("music_enabled", musicEnabled.value).apply()
                },
                onExitApp = { finishAffinity() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::soundPlayer.isInitialized && soundPlayer.musicEnabled) {
            soundPlayer.startMusic()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::soundPlayer.isInitialized) {
            soundPlayer.pauseMusic()
        }
    }

    override fun onDestroy() {
        if (::soundPlayer.isInitialized) {
            soundPlayer.release()
        }
        super.onDestroy()
    }
}
