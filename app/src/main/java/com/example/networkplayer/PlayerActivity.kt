package com.example.networkplayer

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.example.networkplayer.databinding.ActivityPlayerBinding

/**
 * Fullscreen player forced into landscape via the manifest's
 * android:screenOrientation="landscape" on this Activity - this alone
 * reproduces the "fills the whole screen, sideways, no matter how you
 * hold the phone" behavior from the third-party app's player.
 *
 * The rotate buttons below are a SEPARATE feature: they spin only the
 * video surface itself (not the whole screen/UI), for cases where a
 * specific stream's video track needs manual correction.
 */
class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private var player: ExoPlayer? = null
    private var rotationState = 0 // 0..3, each step = 90 degrees

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hideSystemBars()

        val url = intent.getStringExtra(EXTRA_URL)
        if (url.isNullOrBlank()) {
            finish()
            return
        }

        initPlayer(url)

        binding.rotateLeftBtn.setOnClickListener { rotateVideo(-1) }
        binding.rotateRightBtn.setOnClickListener { rotateVideo(1) }
        binding.backBtn.setOnClickListener { finish() }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, binding.root)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun initPlayer(url: String) {
        val exoPlayer = ExoPlayer.Builder(this).build()
        binding.playerView.player = exoPlayer
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        player = exoPlayer
    }

    private fun rotateVideo(direction: Int) {
        rotationState = (rotationState + direction + 4) % 4
        val angle = rotationState * 90f
        binding.playerView.rotation = angle

        val sideways = rotationState == 1 || rotationState == 3
        if (sideways) {
            val screenW = binding.rootContainer.width.toFloat()
            val screenH = binding.rootContainer.height.toFloat()
            val scale = if (screenW > 0f) screenH / screenW else 1f
            binding.playerView.scaleX = scale
            binding.playerView.scaleY = scale
        } else {
            binding.playerView.scaleX = 1f
            binding.playerView.scaleY = 1f
        }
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

    companion object {
        const val EXTRA_URL = "extra_url"
    }
}
