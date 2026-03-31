package com.example.laba4

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView


class MainActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView

    private val selectAudioLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { playMedia(it) }
    }

    private val selectVideoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { playMedia(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        val buttonOpenAudio = findViewById<Button>(R.id.buttonOpenAudio)
        val buttonOpenVideo = findViewById<Button>(R.id.buttonOpenVideo)
        val buttonPlayUrl = findViewById<Button>(R.id.buttonPlayUrl)
        val editTextUrl = findViewById<EditText>(R.id.editTextUrl)

        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        buttonOpenAudio.setOnClickListener {
            selectAudioLauncher.launch("audio/*")
        }

        buttonOpenVideo.setOnClickListener {
            selectVideoLauncher.launch("video/*")
        }

        buttonPlayUrl.setOnClickListener {
            val urlString = editTextUrl.text.toString().trim()
            if (urlString.isNotEmpty()) {
                playMedia(Uri.parse(urlString))
            } else {
                Toast.makeText(this, "Введіть коректний URL", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun playMedia(uri: Uri) {
        val mediaItem = MediaItem.fromUri(uri)
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
}