package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/**
 * Manages explicit user-initiated voice note recording and preview playback.
 * Never starts recording automatically; callers must check RECORD_AUDIO permission
 * and call startRecording() only in response to an explicit button press.
 */
class VoiceNoteManager(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activeRecordingFile: File? = null

    fun startRecording(): Result<File> {
        return runCatching {
            stopRecordingAndKeep()
            val outputDir = File(context.cacheDir, "mindbridge_voice_notes").apply {
                if (!exists()) mkdirs()
            }
            val file = File(outputDir, "note_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            activeRecordingFile = file
            file
        }.onFailure {
            releaseRecorder()
            activeRecordingFile?.delete()
            activeRecordingFile = null
        }
    }

    fun stopRecordingAndKeep(): File? {
        val file = activeRecordingFile
        val recorder = mediaRecorder
        mediaRecorder = null
        if (recorder != null) {
            try {
                recorder.stop()
            } catch (_: RuntimeException) {
                // Recording may have been stopped immediately after start
                file?.delete()
                activeRecordingFile = null
                recorder.release()
                return null
            }
            recorder.release()
        }
        activeRecordingFile = null
        return file?.takeIf { it.exists() && it.length() > 0L }
    }

    fun cancelRecording() {
        val file = activeRecordingFile
        releaseRecorder()
        file?.delete()
        activeRecordingFile = null
    }

    fun playFile(
        filePath: String,
        onCompletion: () -> Unit,
        onError: () -> Unit
    ): Boolean {
        stopPlayback()
        val file = File(filePath)
        if (!file.exists()) {
            onError()
            return false
        }
        return try {
            val player = MediaPlayer().apply {
                setDataSource(filePath)
                setOnCompletionListener {
                    stopPlayback()
                    onCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    onError()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            true
        } catch (_: Exception) {
            stopPlayback()
            onError()
            false
        }
    }

    fun getCurrentPlaybackPositionMs(): Int = mediaPlayer?.currentPosition ?: 0

    fun getPlaybackDurationMs(): Int = mediaPlayer?.duration ?: 0

    fun stopPlayback() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
            // Safe cleanup
        } finally {
            mediaPlayer = null
        }
    }

    fun deleteFile(filePath: String?) {
        if (filePath.isNullOrBlank()) return
        stopPlayback()
        runCatching {
            val file = File(filePath)
            if (file.exists()) file.delete()
        }
    }

    private fun releaseRecorder() {
        try {
            mediaRecorder?.reset()
            mediaRecorder?.release()
        } catch (_: Exception) {
            // Safe cleanup
        } finally {
            mediaRecorder = null
        }
    }

    fun releaseAll() {
        stopPlayback()
        cancelRecording()
    }
}
