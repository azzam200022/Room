package com.example.gifts

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RawRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Non-blocking, GPU-composited MP4 video player for VIP special gift showcases.
 * Uses TextureView + MediaPlayer so rounded clipping, alpha transitions, and overlaid
 * Compose badges render cleanly without SurfaceView Z-order issues or extra dependencies.
 */
@Composable
fun GiftVideoShowcasePlayer(
    @RawRes videoRes: Int,
    playbackId: Long,
    muted: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isVideoRendering by remember(playbackId, videoRes) { mutableStateOf(false) }
    var hasError by remember(playbackId, videoRes) { mutableStateOf(false) }
    var activePlayer by remember(playbackId, videoRes) { mutableStateOf<MediaPlayer?>(null) }

    val videoAlpha by animateFloatAsState(
        targetValue = if (isVideoRendering && !hasError) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "giftVideoFadeIn"
    )

    LaunchedEffect(activePlayer, muted) {
        val player = activePlayer ?: return@LaunchedEffect
        val volume = if (muted) 0f else 1f
        try {
            player.setVolume(volume, volume)
        } catch (_: IllegalStateException) {
        }
    }

    DisposableEffect(playbackId, videoRes) {
        onDispose {
            activePlayer?.let { releaseQuietly(it) }
            activePlayer = null
        }
    }

    if (!hasError) {
        AndroidView(
            modifier = modifier
                .alpha(videoAlpha)
                .testTag("vip_gift_video_player"),
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    isClickable = false
                    isFocusable = false
                    isFocusableInTouchMode = false

                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var surface: Surface? = null
                        private var mediaPlayer: MediaPlayer? = null
                        private var videoWidth: Int = 0
                        private var videoHeight: Int = 0
                        private var isReleased = false

                        private fun applyCenterCropTransform(viewWidth: Int, viewHeight: Int) {
                            if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
                            val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
                            val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

                            val scaleX: Float
                            val scaleY: Float
                            if (videoRatio > viewRatio) {
                                scaleX = videoRatio / viewRatio
                                scaleY = 1f
                            } else {
                                scaleX = 1f
                                scaleY = viewRatio / videoRatio
                            }

                            val matrix = Matrix()
                            matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                            setTransform(matrix)
                        }

                        override fun onSurfaceTextureAvailable(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            if (isReleased) return
                            val createdSurface = Surface(surfaceTexture)
                            surface = createdSurface

                            val player = MediaPlayer()
                            mediaPlayer = player
                            activePlayer = player

                            try {
                                player.setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                        .build()
                                )
                                player.setSurface(createdSurface)
                                player.isLooping = false
                                val vol = if (muted) 0f else 1f
                                player.setVolume(vol, vol)

                                player.setOnVideoSizeChangedListener { _, vw, vh ->
                                    videoWidth = vw
                                    videoHeight = vh
                                    applyCenterCropTransform(this@apply.width, this@apply.height)
                                }

                                player.setOnInfoListener { _, what, _ ->
                                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                        isVideoRendering = true
                                    }
                                    false
                                }

                                player.setOnPreparedListener { preparedPlayer ->
                                    if (isReleased) {
                                        releaseQuietly(preparedPlayer)
                                        return@setOnPreparedListener
                                    }
                                    val volOnStart = if (muted) 0f else 1f
                                    preparedPlayer.setVolume(volOnStart, volOnStart)
                                    preparedPlayer.start()
                                    isVideoRendering = true
                                }

                                player.setOnErrorListener { mp, what, extra ->
                                    Log.w("GiftVideoPlayer", "MediaPlayer error what=$what extra=$extra")
                                    hasError = true
                                    releaseQuietly(mp)
                                    true
                                }

                                val afd = context.resources.openRawResourceFd(videoRes)
                                afd.use { descriptor ->
                                    player.setDataSource(
                                        descriptor.fileDescriptor,
                                        descriptor.startOffset,
                                        descriptor.length
                                    )
                                }
                                player.prepareAsync()
                            } catch (t: Throwable) {
                                Log.w("GiftVideoPlayer", "Unable to start gift showcase video", t)
                                hasError = true
                                releaseQuietly(player)
                                activePlayer = null
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            applyCenterCropTransform(width, height)
                        }

                        override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                            isReleased = true
                            mediaPlayer?.let { releaseQuietly(it) }
                            mediaPlayer = null
                            activePlayer = null
                            try {
                                surface?.release()
                            } catch (_: Throwable) {
                            }
                            surface = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                    }
                }
            }
        )
    }
}

private fun releaseQuietly(player: MediaPlayer) {
    try {
        if (player.isPlaying) {
            player.stop()
        }
    } catch (_: Throwable) {
    }
    try {
        player.setSurface(null)
    } catch (_: Throwable) {
    }
    try {
        player.reset()
    } catch (_: Throwable) {
    }
    try {
        player.release()
    } catch (_: Throwable) {
    }
}
