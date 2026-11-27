package com.myapplication

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

enum class GameSound {
    CARD_PLAY,
    BOUT_CLEAR,
    TAKE_CARDS,
    OVERLOAD,
    ROUND_START,
    ROUND_WIN
}

class AndroidSoundPlayer(context: Context) {
    private val appContext = context.applicationContext
    var soundEnabled = true
    var musicEnabled = true
        set(value) {
            field = value
            if (value) startMusic() else pauseMusic()
        }

    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<GameSound, Int>()
    private var bgmPlayer: MediaPlayer? = null

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        soundIds[GameSound.CARD_PLAY] = soundPool.load(appContext, R.raw.snd_card_play, 1)
        soundIds[GameSound.BOUT_CLEAR] = soundPool.load(appContext, R.raw.snd_bout_clear, 1)
        soundIds[GameSound.TAKE_CARDS] = soundPool.load(appContext, R.raw.snd_take_cards, 1)
        soundIds[GameSound.OVERLOAD] = soundPool.load(appContext, R.raw.snd_overload, 1)
        soundIds[GameSound.ROUND_START] = soundPool.load(appContext, R.raw.snd_round_start, 1)
        soundIds[GameSound.ROUND_WIN] = soundPool.load(appContext, R.raw.snd_round_win, 1)
    }

    fun play(sound: GameSound) {
        if (!soundEnabled) return
        val id = soundIds[sound] ?: return
        soundPool.play(id, 0.85f, 0.85f, 1, 0, 1f)
    }

    fun startMusic() {
        if (!musicEnabled) return
        if (bgmPlayer == null) {
            bgmPlayer = MediaPlayer.create(appContext, R.raw.bgm_space)?.apply {
                isLooping = true
                setVolume(0.25f, 0.25f) // Мягкий фоновый гул мостика (25% громкости)
            }
        }
        if (bgmPlayer?.isPlaying == false) {
            bgmPlayer?.start()
        }
    }

    fun pauseMusic() {
        if (bgmPlayer?.isPlaying == true) {
            bgmPlayer?.pause()
        }
    }

    fun release() {
        bgmPlayer?.release()
        bgmPlayer = null
        soundPool.release()
    }
}
