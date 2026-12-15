package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.data.AudioPlayerState
import com.example.data.PulseWireCatalog
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AudioBriefingEngine(
  context: Context,
  private val scope: CoroutineScope,
) : TextToSpeech.OnInitListener {

  private val _state = MutableStateFlow(AudioPlayerState())
  val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

  private var tts: TextToSpeech? = null
  private var tickerJob: Job? = null

  private val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f)

  init {
    runCatching {
      tts = TextToSpeech(context.applicationContext, this)
    }
  }

  override fun onInit(status: Int) {
    val ready = status == TextToSpeech.SUCCESS
    if (ready) {
      tts?.language = Locale.US
      tts?.setSpeechRate(_state.value.speed)
    }
    _state.update { it.copy(isTtsReady = ready) }
    if (ready && _state.value.isPlaying) {
      speakCurrentFromPosition()
    }
  }

  fun selectTrack(articleId: String, autoPlay: Boolean) {
    val article = PulseWireCatalog.findDynamicById(articleId) ?: return
    val sameTrack = _state.value.currentArticleId == article.id
    if (sameTrack) {
      if (autoPlay && !_state.value.isPlaying) {
        play()
      }
      return
    }
    stopSpeaking()
    _state.update {
      it.copy(
        currentArticleId = article.id,
        durationSeconds = article.audioDurationSeconds,
        positionSeconds = 0,
        isPlaying = autoPlay,
      )
    }
    if (autoPlay) {
      startSpeakingAndTicker()
    }
  }

  fun togglePlayPause() {
    if (_state.value.isPlaying) {
      pause()
    } else {
      play()
    }
  }

  fun play() {
    val current = _state.value
    if (current.positionSeconds >= current.durationSeconds) {
      _state.update { it.copy(positionSeconds = 0) }
    }
    _state.update { it.copy(isPlaying = true) }
    startSpeakingAndTicker()
  }

  fun pause() {
    _state.update { it.copy(isPlaying = false) }
    stopSpeaking()
  }

  fun seekTo(seconds: Int) {
    val duration = _state.value.durationSeconds
    val clamped = seconds.coerceIn(0, duration)
    _state.update { it.copy(positionSeconds = clamped) }
    if (_state.value.isPlaying) {
      startSpeakingAndTicker()
    }
  }

  fun skipBy(deltaSeconds: Int) {
    seekTo(_state.value.positionSeconds + deltaSeconds)
  }

  fun cycleSpeed() {
    val currentSpeed = _state.value.speed
    val currentIndex = speeds.indexOfFirst { kotlin.math.abs(it - currentSpeed) < 0.01f }
    val nextSpeed = speeds[(currentIndex + 1) % speeds.size]
    _state.update { it.copy(speed = nextSpeed) }
    tts?.setSpeechRate(nextSpeed)
    if (_state.value.isPlaying) {
      speakCurrentFromPosition()
    }
  }

  private fun startSpeakingAndTicker() {
    tickerJob?.cancel()
    speakCurrentFromPosition()
    tickerJob = scope.launch {
      while (_state.value.isPlaying) {
        val stepDelayMs = (1000f / _state.value.speed).toLong().coerceAtLeast(350L)
        delay(stepDelayMs)
        var reachedEnd = false
        _state.update { st ->
          if (!st.isPlaying) {
            st
          } else {
            val nextPos = st.positionSeconds + 1
            if (nextPos >= st.durationSeconds) {
              reachedEnd = true
              st.copy(positionSeconds = st.durationSeconds, isPlaying = false)
            } else {
              st.copy(positionSeconds = nextPos)
            }
          }
        }
        if (reachedEnd) {
          stopSpeaking()
          break
        }
      }
    }
  }

  private fun speakCurrentFromPosition() {
    val st = _state.value
    if (!st.isTtsReady) return
    val article = PulseWireCatalog.findDynamicById(st.currentArticleId) ?: return
    val script = article.audioScript
    val ratio = (st.positionSeconds.toFloat() / st.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 0.9f)
    val rawStart = (script.length * ratio).toInt()
    val startIdx = if (rawStart == 0) 0 else {
      val nextSpace = script.indexOf(' ', rawStart)
      if (nextSpace in 0 until script.length - 1) nextSpace + 1 else 0
    }
    val remainingText = script.substring(startIdx).ifBlank { script }
    runCatching {
      tts?.setSpeechRate(st.speed)
      tts?.speak(remainingText, TextToSpeech.QUEUE_FLUSH, null, "pulsewire_${article.id}")
    }
  }

  private fun stopSpeaking() {
    tickerJob?.cancel()
    tickerJob = null
    runCatching { tts?.stop() }
  }

  fun release() {
    stopSpeaking()
    runCatching { tts?.shutdown() }
    tts = null
  }
}
