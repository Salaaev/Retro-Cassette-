package com.example.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.math.sin
import kotlin.random.Random

class RetroSynthEngine {

    companion object {
        private const val TAG = "RetroSynthEngine"
        private const val SAMPLE_RATE = 22050
        private const val CHANNELS = 2 // Stereo
        private const val BUFFER_SIZE_BYTES = 1024 * 4 // Size of write chunk
    }

    private var audioTrack: AudioTrack? = null
    private val scope = CoroutineScope(Dispatchers.Default)
    private var synthJob: Job? = null

    // Player State
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f) // 0.0 to 1.0 (percent)
    val playbackProgress = _playbackProgress.asStateFlow()

    private val _currentSeconds = MutableStateFlow(0)
    val currentSeconds = _currentSeconds.asStateFlow()

    private val _vuLeft = MutableStateFlow(0f) // 0 to 1
    val vuLeft = _vuLeft.asStateFlow()

    private val _vuRight = MutableStateFlow(0f) // 0 to 1
    val vuRight = _vuRight.asStateFlow()

    // Control parameters
    private var activePresetId = 1
    private var totalDurationSeconds = 180f
    private var samplePointer = 0L

    // For mechanical pitch warping effects (wow / flutter and tape start/stop)
    private var glidePitchFactor = 0f // 1.0 is normal, 0.0 is stopped
    private var tapeHissVolume = 0.02f // nostalgic tape hiss
    private var isFastForwarding = false
    private var isRewinding = false

    init {
        initAudioTrack()
    }

    private fun initAudioTrack() {
        try {
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(BUFFER_SIZE_BYTES)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
                
            audioTrack?.play()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize AudioTrack", e)
        }
    }

    fun setPreset(presetId: Int, durationSeconds: Int) {
        activePresetId = presetId
        totalDurationSeconds = durationSeconds.toFloat()
        // Reset pointer to start if switching tracks, or keep it inside boundaries
        if (samplePointer >= totalDurationSeconds * SAMPLE_RATE) {
            samplePointer = 0L
        }
    }

    fun play() {
        if (_isPlaying.value && !isFastForwarding && !isRewinding) return
        
        isFastForwarding = false
        isRewinding = false
        _isPlaying.value = true
        
        // Start synthesis loop if not already running
        startSynthLoop()
        
        // Glide pinch up
        scope.launch {
            for (i in 1..10) {
                glidePitchFactor = i / 10f
                delay(20)
            }
            glidePitchFactor = 1.0f
        }
    }

    fun pause() {
        if (!_isPlaying.value) return
        
        // Glide pitch down to simulate tape slowdown on pause
        scope.launch {
            for (i in 10 downTo 0) {
                glidePitchFactor = i / 10f
                delay(15)
            }
            glidePitchFactor = 0.0f
            _isPlaying.value = false
        }
    }

    fun stop() {
        _isPlaying.value = false
        isFastForwarding = false
        isRewinding = false
        samplePointer = 0L
        _currentSeconds.value = 0
        _playbackProgress.value = 0f
        _vuLeft.value = 0f
        _vuRight.value = 0f
        glidePitchFactor = 0f
    }

    fun fastForward() {
        _isPlaying.value = true
        isFastForwarding = true
        isRewinding = false
        glidePitchFactor = 2.5f // high pitch / chipmunk speed
        startSynthLoop()
    }

    fun rewind() {
        _isPlaying.value = true
        isFastForwarding = false
        isRewinding = true
        glidePitchFactor = 2.5f // high pitch backward
        startSynthLoop()
    }

    fun seekTo(seconds: Int) {
        val safeSeconds = seconds.coerceIn(0, totalDurationSeconds.toInt())
        samplePointer = safeSeconds.toLong() * SAMPLE_RATE
        _currentSeconds.value = safeSeconds
        _playbackProgress.value = safeSeconds.toFloat() / totalDurationSeconds
    }

    // Triggered on hardware button clicks
    fun playButtonClick() {
        // Synthesizes a loud mechanical click directly into the system or separately
        scope.launch {
            try {
                val tempTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(22050)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(2048)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                // Generate a quick chunky metallic "CLUNK" + "CLICK" sound
                val durationSamples = 1500
                val buffer = ShortArray(durationSamples)
                for (i in 0 until durationSamples) {
                    val t = i.toFloat() / 22050f
                    // Sharp metallic click (high frequency decaying fast)
                    val click = sin(2f * Math.PI.toFloat() * 2500f * t) * Math.exp(-120.0 * t).toFloat()
                    // Mechanical housing thud (low frequency decaying slightly slower)
                    val thud = sin(2f * Math.PI.toFloat() * 120f * t) * Math.exp(-40.0 * t).toFloat()
                    // Combine and amplify
                    val sample = ((click * 0.4f + thud * 0.6f) * 32767).toInt().coerceIn(-32768, 32767)
                    buffer[i] = sample.toShort()
                }
                tempTrack.write(buffer, 0, durationSamples)
                tempTrack.play()
                // Let it play and release
                delay(300)
                tempTrack.stop()
                tempTrack.release()
            } catch (e: Exception) {
                Log.e(TAG, "Error playing click", e)
            }
        }
    }

    private fun startSynthLoop() {
        if (synthJob?.isActive == true) return

        synthJob = scope.launch(Dispatchers.Default) {
            val audioBuffer = ShortArray(BUFFER_SIZE_BYTES / 2) // short is 16-bit
            
            while (_isPlaying.value) {
                // Ensure AudioTrack is initialized and playing
                if (audioTrack == null || audioTrack?.state == AudioTrack.STATE_UNINITIALIZED) {
                    initAudioTrack()
                }
                if (audioTrack?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    try {
                        audioTrack?.play()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error starting playstate", e)
                    }
                }

                // Fill buffer with procedurally generated stereo retro audio
                fillSynthBuffer(audioBuffer)

                // Write to AudioTrack
                val written = audioTrack?.write(audioBuffer, 0, audioBuffer.size) ?: -1
                if (written < 0) {
                    Log.e(TAG, "AudioTrack write error: $written")
                    delay(50)
                }

                // Update play position state
                val totalSamples = totalDurationSeconds * SAMPLE_RATE
                if (!isFastForwarding && !isRewinding) {
                    _currentSeconds.value = (samplePointer / SAMPLE_RATE).toInt().coerceIn(0, totalDurationSeconds.toInt())
                    _playbackProgress.value = (samplePointer.toFloat() / totalSamples).coerceIn(0f, 1f)
                    
                    // Stop if reached the end
                    if (samplePointer >= totalSamples) {
                        stop()
                    }
                } else if (isFastForwarding) {
                    samplePointer += (audioBuffer.size / CHANNELS * 4) // Fast-forwarding 4x speed
                    _currentSeconds.value = (samplePointer / SAMPLE_RATE).toInt().coerceIn(0, totalDurationSeconds.toInt())
                    _playbackProgress.value = (samplePointer.toFloat() / totalSamples).coerceIn(0f, 1f)
                    if (samplePointer >= totalSamples) {
                        stop()
                    }
                } else if (isRewinding) {
                    samplePointer -= (audioBuffer.size / CHANNELS * 4) // Rewinding 4x speed
                    if (samplePointer < 0L) {
                        samplePointer = 0L
                    }
                    _currentSeconds.value = (samplePointer / SAMPLE_RATE).toInt().coerceIn(0, totalDurationSeconds.toInt())
                    _playbackProgress.value = (samplePointer.toFloat() / totalSamples).coerceIn(0f, 1f)
                    if (samplePointer <= 0L) {
                        stop()
                    }
                }
            }

            // Flush track when pausing/stopping to ensure immediate silence
            try {
                audioTrack?.pause()
                audioTrack?.flush()
            } catch (e: Exception) {
                Log.e(TAG, "Error flushing AudioTrack", e)
            }
        }
    }

    /**
     * Fills the audioBuffer with synth tracks procedurally based on activePresetId.
     * We have 4 classic themes.
     */
    private fun fillSynthBuffer(buffer: ShortArray) {
        val numFrames = buffer.size / CHANNELS // stereo frames
        var maxLeft = 0f
        var maxRight = 0f

        for (i in 0 until numFrames) {
            // Calculate current time/sample reference
            val activePointer = samplePointer + i
            val time = activePointer.toDouble() / SAMPLE_RATE

            // 1. Synthesize background tape murmur/hiss (retro warm dust)
            val tapeNoise = (Random.nextFloat() * 2f - 1f) * tapeHissVolume

            // 2. Main synthesizer music synthesis
            var leftChannel = 0f
            var rightChannel = 0f

            // Pitch factor based on pitch glide (wow / flutter simulated by a small sine wave overlay)
            val flutter = 1.0f + 0.005f * sin(2.0 * Math.PI * 5.0 * time).toFloat() // 5Hz wobble
            val pitchMultiplier = glidePitchFactor * flutter

            if (glidePitchFactor > 0.01f) {
                when (activePresetId) {
                    1 -> { // NEON HORIZON (80s Retrowave)
                        // Tempo, note durations
                        val bpm = 112f
                        val quarterNoteSec = 60f / bpm
                        val eighthNoteSec = quarterNoteSec / 2f
                        val sixteenthNoteSec = quarterNoteSec / 4f

                        // Beats and notes
                        val step = (time / eighthNoteSec).toLong()
                        
                        // Fat Bass line (Triangle and Sawtooth layering)
                        // Chord progression: I - VI - III - VII in A minor (A, F, C, G)
                        val bassChordIndex = (step / 8) % 4
                        val bassFreqs = doubleArrayOf(110.0, 87.3, 130.8, 98.0) // A2, F2, C3, G2
                        val bassBaseFreq = bassFreqs[bassChordIndex.toInt()]
                        
                        // Octave bouncing bass
                        val bassFreq = if ((step % 2) == 0L) bassBaseFreq else bassBaseFreq * 2.0
                        val bassWave = sawtoothWave(time * bassFreq * pitchMultiplier) * 0.25f

                        // High synth arpeggiator (Square Wave)
                        val arpNotes = when (bassChordIndex) {
                            0L -> doubleArrayOf(440.0, 523.25, 659.25, 783.99) // Am (A, C, E, G)
                            1L -> doubleArrayOf(349.23, 440.0, 523.25, 698.46) // Fmaj (F, A, C, F)
                            2L -> doubleArrayOf(261.63, 329.63, 392.00, 523.25) // Cmaj (C, E, G, C)
                            else -> doubleArrayOf(392.00, 493.88, 587.33, 783.99) // Gmaj (G, B, D, G)
                        }
                        val arpStep = (step % 8).toInt()
                        val arpFreq = arpNotes[arpStep % arpNotes.size]
                        
                        // Soft pulsing filter/envelope
                        val arpEnvelope = sin(2.0 * Math.PI * (time / eighthNoteSec) % 1.0).toFloat()
                        val arpWave = squareWave(time * arpFreq * pitchMultiplier) * 0.12f * arpEnvelope

                        // Mix
                        leftChannel = bassWave + arpWave * 0.8f
                        rightChannel = bassWave + arpWave * 0.4f
                    }
                    2 -> { // MIDNIGHT DRIVE (Chill Lo-Fi Chillwave)
                        val bpm = 85f
                        val quarterNoteSec = 60f / bpm
                        
                        // Progression: Fmaj7 - G6 - Em7 - Am7 (Gentle, warm, jazzy)
                        val chordStep = (time / (quarterNoteSec * 4)).toLong() % 4
                        val baseNote = when (chordStep) {
                            0L -> 174.61 // F3
                            1L -> 196.00 // G3
                            2L -> 164.81 // E3
                            else -> 220.00 // A3
                        }
                        
                        // Warm pad: multiple detuned sine waves
                        val pad1 = sin(2.0 * Math.PI * baseNote * flutter * time).toFloat()
                        val pad2 = sin(2.0 * Math.PI * (baseNote * 1.5) * flutter * time).toFloat() // Fifth
                        val pad3 = sin(2.0 * Math.PI * (baseNote * 1.2) * flutter * time).toFloat() // Third (minor/major depends)
                        val warmPad = (pad1 * 0.5f + pad2 * 0.3f + pad3 * 0.2f) * 0.2f

                        // Acoustic sine plucks
                        val pluckStep = (time / quarterNoteSec).toLong()
                        val pluckActive = (pluckStep % 8) in longArrayOf(0, 2, 3, 5, 6)
                        var pluckWave = 0f
                        if (pluckActive) {
                            val decay = (1.0 - (time / quarterNoteSec % 1.0)).toFloat().coerceIn(0f, 1f)
                            val pluckPitch = baseNote * 4.0 // Octave transpose
                            pluckWave = sin(2.0 * Math.PI * pluckPitch * flutter * time).toFloat() * 0.15f * decay * decay
                        }

                        leftChannel = warmPad + pluckWave * 0.7f
                        rightChannel = warmPad + pluckWave * 0.3f
                    }
                    3 -> { // CYBERPUNK GRID (Fast Future Synth)
                        val bpm = 140f
                        val quarterNoteSec = 60f / bpm
                        val step = (time / (quarterNoteSec / 4)).toLong() // 16th notes

                        // Bass: industrial pulsing sawtooth
                        val bassStep = (step % 16).toInt()
                        val bassNotes = doubleArrayOf(
                            55.0, 55.0, 110.0, 55.0, 65.4, 65.4, 130.8, 65.4,
                            58.27, 58.27, 116.54, 58.27, 73.42, 82.41, 98.00, 110.0
                        )
                        val bassFreq = bassNotes[bassStep % bassNotes.size]
                        val bassDecay = (1.0 - (time / (quarterNoteSec / 4) % 1.0)).toFloat()
                        val bassWave = sawtoothWave(time * bassFreq * pitchMultiplier) * 0.22f * bassDecay

                        // Metal alarm bleeps
                        val bleepTrigger = (step / 16) % 4 == 3L && (step % 4 == 0L || step % 4 == 2L)
                        var bleepWave = 0f
                        if (bleepTrigger) {
                            val bleepFreq = 1200.0 + 300.0 * sin(time * 50.0)
                            bleepWave = squareWave(time * bleepFreq * pitchMultiplier) * 0.05f
                        }

                        leftChannel = bassWave + bleepWave
                        rightChannel = bassWave - bleepWave
                    }
                    else -> { // CASSETTE WARMTH (Cozy Lo-fi Guitar plucks)
                        val bpm = 70f
                        val beatSec = 60f / bpm
                        val step = (time / beatSec).toLong()
                        
                        val rootFreq = when ((step / 4) % 4) {
                            0L -> 130.81 // C3
                            1L -> 146.83 // D3
                            2L -> 164.81 // E3
                            else -> 110.00 // A2
                        }
                        
                        // Cozy hum / drone
                        val drone = sineWave(time * rootFreq * pitchMultiplier) * 0.14f +
                                    sineWave(time * rootFreq * 2.001 * pitchMultiplier) * 0.06f // Detuned harmonic
                        
                        // Soft triangle plucked melody chords
                        val pluckStep = (time / (beatSec / 2)).toLong()
                        val noteOffset = when ((pluckStep % 8).toInt()) {
                            0 -> 4.0; 1 -> 5.0; 2 -> 6.0; 3 -> 8.0
                            4 -> 6.0; 5 -> 5.0; 6 -> 8.0; else -> 10.0
                        }
                        val pluckFreq = rootFreq * noteOffset
                        val pluckDecay = (1.0 - (time / (beatSec / 2) % 1.0)).toFloat().coerceIn(0f, 1f)
                        val pluck = triangleWave(time * pluckFreq * pitchMultiplier) * 0.15f * (pluckDecay * pluckDecay)

                        leftChannel = drone + pluck * 0.6f
                        rightChannel = drone + pluck * 0.6f
                    }
                }
            }

            // Mix music with cassette tape noise background and limit amplitude
            val leftOut = (leftChannel + tapeNoise).coerceIn(-1f, 1f)
            val rightOut = (rightChannel + tapeNoise).coerceIn(-1f, 1f)

            // Tracks the peaks for VU Meter
            if (Math.abs(leftOut) > maxLeft) maxLeft = Math.abs(leftOut)
            if (Math.abs(rightOut) > maxRight) maxRight = Math.abs(rightOut)

            // Convert to 16-bit PCM scale (-32768 to 32767)
            buffer[i * 2] = (leftOut * 32767).toInt().toShort()
            buffer[i * 2 + 1] = (rightOut * 32767).toInt().toShort()
        }

        // Apply a smooth decay to the VU levels so they don't jump too erratically
        val leftTarget = maxLeft.coerceIn(0f, 1f)
        val rightTarget = maxRight.coerceIn(0f, 1f)
        _vuLeft.value = _vuLeft.value * 0.7f + leftTarget * 0.3f
        _vuRight.value = _vuRight.value * 0.7f + rightTarget * 0.3f

        // Progress internal play counter
        if (!isFastForwarding && !isRewinding) {
            samplePointer += numFrames
        }
    }

    // Classic wave synthesis helpers
    private fun sineWave(phase: Double): Float {
        return sin(2.0 * Math.PI * phase).toFloat()
    }

    private fun squareWave(phase: Double): Float {
        val s = sin(2.0 * Math.PI * phase)
        return if (s >= 0.0) 1.0f else -1.0f
    }

    private fun triangleWave(phase: Double): Float {
        val p = phase % 1.0
        return if (p < 0.25) {
            (p * 4.0).toFloat()
        } else if (p < 0.75) {
            (2.0 - p * 4.0).toFloat()
        } else {
            (p * 4.0 - 4.0).toFloat()
        }
    }

    private fun sawtoothWave(phase: Double): Float {
        val p = phase % 1.0
        return (p * 2.0 - 1.0).toFloat()
    }
}
