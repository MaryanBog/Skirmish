package com.myapplication

import MainView
import common.persistence.HubModulePreferences
import common.persistence.TrophyPersistence
import android.content.Context
import android.os.Bundle
import android.util.Log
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
        val visibleGames = mutableStateOf(HubModulePreferences.restore(prefs::getBoolean))
        // Preserve the original storage files and keys for installed versions.
        val trophyPrefs = getSharedPreferences("skirmish_progress", Context.MODE_PRIVATE)
        val trophyPersistence = TrophyPersistence(
            readLegacy = { prefs.getInt("trophies", 0) },
            readBackup = { trophyPrefs.getInt("trophies", 0) },
            writeLegacy = { prefs.edit().putInt("trophies", it).commit() },
            writeBackup = { trophyPrefs.edit().putInt("trophies", it).commit() },
            onWriteFailure = { Log.e("Skirmish", "Unable to persist trophy count in one or more stores") }
        )
        val trophies = mutableStateOf(trophyPersistence.restore())
        val seenHudTour = mutableStateOf(prefs.getBoolean("seen_hud_tour", false))

        soundPlayer.soundEnabled = soundEnabled.value
        soundPlayer.musicEnabled = musicEnabled.value
        if (musicEnabled.value) {
            soundPlayer.startMusic()
        }

        setContent {
            MainView(
                visibleGames = visibleGames.value,
                onVisibleGamesChange = { games ->
                    HubModulePreferences.encode(games)?.let { entries ->
                        visibleGames.value = games
                        val editor = prefs.edit()
                        entries.forEach { (key, enabled) -> editor.putBoolean(key, enabled) }
                        editor.apply()
                    }
                },
                appVersion = packageManager.getPackageInfo(packageName, 0).versionName ?: "2.3",
                soundEnabled = soundEnabled.value,
                musicEnabled = musicEnabled.value,
                trophies = trophies.value,
                seenHudTour = seenHudTour.value,
                onHudTourCompleted = {
                    seenHudTour.value = true
                    prefs.edit().putBoolean("seen_hud_tour", true).apply()
                },
                onTrophyEarned = {
                    trophies.value = trophyPersistence.earn(trophies.value)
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
