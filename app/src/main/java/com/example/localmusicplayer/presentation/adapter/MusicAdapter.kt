package com.example.localmusicplayer.presentation.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.localmusicplayer.R
import com.example.localmusicplayer.data.model.Music
import java.util.Locale
import android.widget.ImageView
import com.example.localmusicplayer.presentation.MusicTitleFormatter
class MusicAdapter(
    private val onMusicClick: (Int) -> Unit
) : ListAdapter<Music, MusicAdapter.MusicViewHolder>(
    MusicDiffCallback()
) {

    private var currentMusicId: Long? = null

    // NEW: Stores whether the selected song is playing.
    private var isCurrentMusicPlaying = false

    fun setCurrentMusicId(musicId: Long?) {
        if (currentMusicId == musicId) return

        val previousId = currentMusicId
        currentMusicId = musicId

        val previousIndex = currentList.indexOfFirst {
            it.id == previousId
        }

        val currentIndex = currentList.indexOfFirst {
            it.id == musicId
        }

        if (previousIndex != -1) {
            notifyItemChanged(previousIndex)
        }

        if (
            currentIndex != -1 &&
            currentIndex != previousIndex
        ) {
            notifyItemChanged(currentIndex)
        }
    }

    // NEW: Updates the selected row when playback changes.
    fun setPlaybackState(isPlaying: Boolean) {
        if (isCurrentMusicPlaying == isPlaying) return

        isCurrentMusicPlaying = isPlaying

        val currentIndex = currentList.indexOfFirst {
            it.id == currentMusicId
        }

        if (currentIndex != -1) {
            notifyItemChanged(currentIndex)
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MusicViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_music, parent, false)

        return MusicViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MusicViewHolder,
        position: Int
    ) {
        val music = getItem(position)

        holder.bind(
            music = music,
            isCurrent = music.id == currentMusicId,
            isPlaying = isCurrentMusicPlaying
        )

        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                onMusicClick(currentPosition)
            }
        }
    }

    class MusicViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val titleText: TextView =
            itemView.findViewById(R.id.tvMusicTitle)

        private val artistText: TextView =
            itemView.findViewById(R.id.tvMusicArtist)

        private val durationText: TextView =
            itemView.findViewById(R.id.tvMusicDuration)

        private val musicIcon: ImageView =
            itemView.findViewById(R.id.tvMusicIcon)

        fun bind(
            music: Music,
            isCurrent: Boolean,
            isPlaying: Boolean
        ) {

            titleText.text = MusicTitleFormatter.format(music.title)
            artistText.text = music.artist
            durationText.text = formatDuration(music.duration)

            // Accessibility: Announce playback status.
            itemView.contentDescription = buildString {
                append(music.title)
                append(", ")
                append(music.artist)

                if (isCurrent) {
                    if (isPlaying) {
                        append(", currently playing")
                    } else {
                        append(", currently paused")
                    }
                }
            }


            if (isCurrent) {

                itemView.setBackgroundResource(
                    R.drawable.bg_music_item_selected
                )

                titleText.setTextColor(
                    Color.parseColor("#C4B5FD")
                )

                musicIcon.setImageResource(
                    if (isPlaying) {
                        R.drawable.ic_music_play
                    } else {
                        R.drawable.ic_music_pause
                    }
                )

            } else {

                itemView.setBackgroundResource(
                    R.drawable.bg_music_item
                )

                titleText.setTextColor(Color.WHITE)

                musicIcon.setImageResource(
                    R.drawable.ic_music_note
                )
            }

        }

        private fun formatDuration(duration: Long): String {
            val totalSeconds = duration / 1000L
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L

            return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes,
                seconds
            )
        }
    }

    class MusicDiffCallback : DiffUtil.ItemCallback<Music>() {

        override fun areItemsTheSame(
            oldItem: Music,
            newItem: Music
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Music,
            newItem: Music
        ): Boolean {
            return oldItem == newItem
        }
    }
}
