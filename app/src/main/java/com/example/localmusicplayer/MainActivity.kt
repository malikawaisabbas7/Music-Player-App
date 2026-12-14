package com.example.localmusicplayer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.localmusicplayer.data.model.Music
import com.example.localmusicplayer.presentation.MusicTitleFormatter
import com.example.localmusicplayer.presentation.MusicUiState
import com.example.localmusicplayer.presentation.MusicViewModel
import com.example.localmusicplayer.presentation.MusicViewModelFactory
import com.example.localmusicplayer.presentation.adapter.MusicAdapter
import com.example.localmusicplayer.service.MusicPlaybackManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MusicPlayer"
        private const val PROGRESS_UPDATE_MS = 500L
    }

    private val viewModel: MusicViewModel by viewModels {
        MusicViewModelFactory(applicationContext)
    }

    private lateinit var musicAdapter: MusicAdapter
    private lateinit var playbackManager: MusicPlaybackManager

    private lateinit var tvStatus: TextView
    private lateinit var tvEmptyMessage: TextView
    private lateinit var tvEmptyTitle: TextView
    private lateinit var emptyStateContainer: View
    private lateinit var progressBar: ProgressBar
    private lateinit var rvMusic: RecyclerView
    private lateinit var btnGrantPermission: Button

    private lateinit var tvCurrentMusicTitle: TextView
    private lateinit var tvCurrentMusicArtist: TextView
    private lateinit var tvCurrentTime: TextView
    private lateinit var tvTotalDuration: TextView

    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton
    private lateinit var btnRewind10: ImageButton
    private lateinit var btnForward10: ImageButton

    private lateinit var seekBarMusic: SeekBar

    private var currentMusicList: List<Music> = emptyList()
    private var mediaController: MediaController? = null

    private var isUserSeeking = false
    private var isPermissionDenied = false
    private var isOpeningAppSettings = false

    private val playbackListener = object : Player.Listener {

        override fun onMediaItemTransition(
            mediaItem: MediaItem?,
            reason: Int
        ) {
            updateCurrentMusic()
            updatePlaybackProgress()
            updatePlaybackControls()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlayPauseButton(isPlaying)
        }

        override fun onPlaybackStateChanged(
            playbackState: Int
        ) {
            updatePlaybackProgress()
            updatePlaybackControls()
        }

        override fun onPlayerError(
            error: PlaybackException
        ) {
            Log.e(
                TAG,
                "Unable to play selected music",
                error
            )

            Toast.makeText(
                this@MainActivity,
                "Unable to play this music file. Please select another.",
                Toast.LENGTH_LONG
            ).show()

            updatePlayPauseButton(false)
            updatePlaybackControls()
        }

        override fun onPlayWhenReadyChanged(
            playWhenReady: Boolean,
            reason: Int
        ) {
            updatePlayPauseButton(playWhenReady)
        }
    }

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                isPermissionDenied = false
                loadMusic()
            } else {
                showPermissionDenied()
            }
        }

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        configureSystemBars()

        setContentView(R.layout.activity_main)

        playbackManager = MusicPlaybackManager(this)

        initializeViews()
        setupRecyclerView()
        setupPlaybackControls()
        setupSeekBar()
        setupPermissionButton()

        observeMusic()
        observePlaybackProgress()

        checkAudioPermission()
    }

    override fun onStart() {
        super.onStart()
        connectPlaybackService()
    }

    override fun onResume() {
        super.onResume()

        // Check permission again when returning from App Settings.
        if (isOpeningAppSettings) {
            isOpeningAppSettings = false

            if (hasAudioPermission()) {
                isPermissionDenied = false
                loadMusic()
            } else {
                showPermissionDenied()
            }
        }
    }

    override fun onStop() {

        mediaController?.removeListener(
            playbackListener
        )

        mediaController = null
        playbackManager.release()

        updatePlaybackControls()

        super.onStop()
    }

    private fun configureSystemBars() {

        window.statusBarColor =
            Color.parseColor("#0B1020")

        window.navigationBarColor =
            Color.parseColor("#0B1020")

        WindowCompat.getInsetsController(
            window,
            window.decorView
        ).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }

    private fun initializeViews() {

        tvStatus = findViewById(R.id.tvStatus)

        tvEmptyMessage =
            findViewById(R.id.tvEmptyMessage)

        tvEmptyTitle =
            findViewById(R.id.tvEmptyTitle)

        emptyStateContainer =
            findViewById(R.id.emptyStateContainer)

        progressBar =
            findViewById(R.id.progressBar)

        rvMusic =
            findViewById(R.id.rvSongs)

        btnGrantPermission =
            findViewById(R.id.btnGrantPermission)

        tvCurrentMusicTitle =
            findViewById(R.id.tvCurrentMusicTitle)

        tvCurrentMusicArtist =
            findViewById(R.id.tvCurrentMusicArtist)

        tvCurrentTime =
            findViewById(R.id.tvCurrentTime)

        tvTotalDuration =
            findViewById(R.id.tvTotalDuration)

        btnPlayPause =
            findViewById(R.id.btnPlayPause)

        btnNext =
            findViewById(R.id.btnNext)

        btnPrevious =
            findViewById(R.id.btnPrevious)

        btnRewind10 =
            findViewById(R.id.btnRewind10)

        btnForward10 =
            findViewById(R.id.btnForward10)

        seekBarMusic =
            findViewById(R.id.seekBarMusic)
    }

    private fun setupRecyclerView() {

        musicAdapter = MusicAdapter { position ->

            if (mediaController != null) {

                playbackManager.playMusic(
                    currentMusicList,
                    position
                )

            } else {

                Toast.makeText(
                    this,
                    "Music player is connecting. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        rvMusic.apply {
            layoutManager =
                LinearLayoutManager(this@MainActivity)

            adapter = musicAdapter

            setHasFixedSize(true)
        }
    }

    private fun setupPlaybackControls() {

        btnPlayPause.setOnClickListener {
            playbackManager.playPause()
        }

        btnNext.setOnClickListener {
            playbackManager.playNext()
        }

        btnPrevious.setOnClickListener {
            playbackManager.playPrevious()
        }

        btnRewind10.setOnClickListener {
            playbackManager.skipBackward10Seconds()
        }

        btnForward10.setOnClickListener {
            playbackManager.skipForward10Seconds()
        }

        updatePlaybackControls()
    }

    private fun connectPlaybackService() {

        playbackManager.connect(

            onConnected = { controller ->

                mediaController = controller

                controller.addListener(
                    playbackListener
                )

                updateCurrentMusic()

                updatePlayPauseButton(
                    controller.isPlaying
                )

                updatePlaybackProgress()
                updatePlaybackControls()
            },

            onError = { exception ->

                Log.e(
                    TAG,
                    "Playback connection failed",
                    exception
                )

                mediaController = null

                updatePlaybackControls()

                Toast.makeText(
                    this,
                    "Unable to connect to music playback.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    private fun updatePlaybackControls() {

        val controller = mediaController

        val hasMusic =
            controller?.currentMediaItem != null

        btnPlayPause.isEnabled = hasMusic
        btnRewind10.isEnabled = hasMusic
        btnForward10.isEnabled = hasMusic

        btnPrevious.isEnabled =
            controller?.hasPreviousMediaItem() == true

        btnNext.isEnabled =
            controller?.hasNextMediaItem() == true

        listOf(
            btnPlayPause,
            btnPrevious,
            btnNext,
            btnRewind10,
            btnForward10
        ).forEach { button ->

            button.alpha =
                if (button.isEnabled) 1.0f else 0.4f
        }
    }

    private fun updateCurrentMusic() {

        val music = mediaController?.currentMediaItem

        if (music == null) {

            tvCurrentMusicTitle.text =
                "No music playing"

            tvCurrentMusicArtist.text =
                "Select music to play"

            musicAdapter.setCurrentMusicId(null)
            musicAdapter.setPlaybackState(false)

            return
        }

        tvCurrentMusicTitle.text =
            MusicTitleFormatter.format(
                music.mediaMetadata.title
                    ?.toString()
                    .orEmpty()
            )

        tvCurrentMusicArtist.text =
            music.mediaMetadata.artist
                ?.toString()
                ?.takeIf { it.isNotBlank() }
                ?: "Unknown Artist"

        val musicId =
            music.mediaId.toLongOrNull()

        musicAdapter.setCurrentMusicId(musicId)

        musicAdapter.setPlaybackState(
            mediaController?.playWhenReady == true
        )
    }


    private fun updatePlayPauseButton(isPlaying: Boolean) {

        val controller = mediaController

        // playWhenReady represents the user's playback intention.
        // isPlaying may temporarily become false during seeking.
        val shouldShowPause =
            controller?.playWhenReady == true &&
                    controller.currentMediaItem != null

        if (shouldShowPause) {

            btnPlayPause.setImageResource(
                android.R.drawable.ic_media_pause
            )

            btnPlayPause.contentDescription =
                getString(R.string.action_pause)

        } else {

            btnPlayPause.setImageResource(
                android.R.drawable.ic_media_play
            )

            btnPlayPause.contentDescription =
                getString(R.string.action_play)
        }

        musicAdapter.setPlaybackState(shouldShowPause)
    }


    private fun setupPermissionButton() {

        btnGrantPermission.setOnClickListener {

            val permission = getAudioPermission()

            if (hasAudioPermission()) {

                loadMusic()

            } else if (
                shouldShowRequestPermissionRationale(
                    permission
                )
            ) {

                requestAudioPermission()

            } else if (isPermissionDenied) {

                openAppSettings()

            } else {

                requestAudioPermission()
            }
        }
    }

    private fun getAudioPermission(): String {

        return if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    private fun hasAudioPermission(): Boolean {

        return ContextCompat.checkSelfPermission(
            this,
            getAudioPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun checkAudioPermission() {

        if (hasAudioPermission()) {
            loadMusic()
        } else {
            showPermissionDenied()
            requestAudioPermission()
        }
    }

    private fun requestAudioPermission() {

        permissionLauncher.launch(
            getAudioPermission()
        )
    }

    private fun openAppSettings() {

        isOpeningAppSettings = true

        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName")
        )

        startActivity(intent)
    }

    private fun loadMusic() {

        isPermissionDenied = false

        emptyStateContainer.visibility = View.GONE
        btnGrantPermission.visibility = View.GONE

        viewModel.loadMusic()
    }

    private fun showPermissionDenied() {

        isPermissionDenied = true

        progressBar.visibility = View.GONE
        rvMusic.visibility = View.GONE

        emptyStateContainer.visibility = View.VISIBLE

        tvEmptyTitle.text =
            "Access your music"

        tvEmptyMessage.text =
            "Allow access to audio files stored on your device " +
                    "to discover and play your favorite songs."

        tvStatus.text =
            "Permission required"

        btnGrantPermission.visibility = View.VISIBLE

        btnGrantPermission.text = "Grant music access"


    }

    private fun observeMusic() {

        lifecycleScope.launch {

            repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                viewModel.uiState.collect { state ->

                    // Do not overwrite the permission screen
                    // with stale ViewModel states.
                    if (!hasAudioPermission()) {
                        showPermissionDenied()
                        return@collect
                    }

                    when (state) {

                        is MusicUiState.Loading -> {

                            progressBar.visibility =
                                View.VISIBLE

                            rvMusic.visibility =
                                View.GONE

                            emptyStateContainer.visibility =
                                View.GONE

                            btnGrantPermission.visibility =
                                View.GONE

                            tvStatus.text =
                                "Loading your music..."
                        }

                        is MusicUiState.Success -> {

                            progressBar.visibility =
                                View.GONE

                            emptyStateContainer.visibility =
                                View.GONE

                            rvMusic.visibility =
                                View.VISIBLE

                            btnGrantPermission.visibility =
                                View.GONE

                            currentMusicList = state.music

                            musicAdapter.submitList(
                                currentMusicList
                            )

                            tvStatus.text =
                                "${currentMusicList.size} music files found"
                        }

                        is MusicUiState.Empty -> {

                            progressBar.visibility =
                                View.GONE

                            rvMusic.visibility =
                                View.GONE

                            emptyStateContainer.visibility =
                                View.VISIBLE

                            btnGrantPermission.visibility =
                                View.GONE

                            currentMusicList = emptyList()

                            musicAdapter.submitList(
                                emptyList()
                            )

                            tvEmptyTitle.text =
                                "Your library is empty"

                            tvEmptyMessage.text =
                                "No music files were found on this device."

                            tvStatus.text =
                                "Your music library is empty"
                        }

                        is MusicUiState.Error -> {

                            progressBar.visibility =
                                View.GONE

                            rvMusic.visibility =
                                View.GONE

                            emptyStateContainer.visibility =
                                View.VISIBLE

                            btnGrantPermission.visibility =
                                View.GONE

                            tvEmptyTitle.text =
                                "Unable to load music"

                            tvEmptyMessage.text =
                                state.message

                            tvStatus.text =
                                "Unable to load music"
                        }
                    }
                }
            }
        }
    }

    private fun setupSeekBar() {

        seekBarMusic.max = 0

        seekBarMusic.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {

                    if (fromUser) {

                        tvCurrentTime.text =
                            formatDuration(
                                progress.toLong()
                            )
                    }
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {
                    isUserSeeking = true
                }

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {

                    seekBar?.let {

                        playbackManager.seekTo(
                            it.progress.toLong()
                        )
                    }

                    isUserSeeking = false
                }
            }
        )
    }

    private fun observePlaybackProgress() {

        lifecycleScope.launch {

            repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                while (isActive) {

                    updatePlaybackProgress()

                    delay(PROGRESS_UPDATE_MS)
                }
            }
        }
    }

    private fun updatePlaybackProgress() {

        val controller = mediaController

        if (controller == null) {

            if (!isUserSeeking) {
                resetProgress()
            }

            return
        }

        val duration = controller.duration
        val position = controller.currentPosition

        if (duration <= 0L) {

            if (!isUserSeeking) {
                resetProgress()
            }

            return
        }

        seekBarMusic.max =
            duration.coerceAtMost(
                Int.MAX_VALUE.toLong()
            ).toInt()

        tvTotalDuration.text =
            formatDuration(duration)

        if (!isUserSeeking) {

            val safePosition =
                position.coerceIn(
                    0L,
                    duration
                )

            seekBarMusic.progress =
                safePosition.coerceAtMost(
                    Int.MAX_VALUE.toLong()
                ).toInt()

            tvCurrentTime.text =
                formatDuration(safePosition)
        }


    }

    private fun resetProgress() {

        seekBarMusic.max = 0
        seekBarMusic.progress = 0

        tvCurrentTime.text = "00:00"
        tvTotalDuration.text = "00:00"
    }

    private fun formatDuration(
        milliseconds: Long
    ): String {

        val totalSeconds =
            milliseconds.coerceAtLeast(0L) / 1000L

        val hours = totalSeconds / 3600L
        val minutes =
            (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        return if (hours > 0L) {

            String.format(
                Locale.getDefault(),
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
            )

        } else {

            String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes,
                seconds
            )
        }
    }
}
