package com.inride.client.presentation.adapters

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.chatscreen.SupportChatListModel
import com.inride.client.R
import com.inride.client.core.util.CustomWaveSeekBar
import com.inride.client.core.util.DateOperations
import com.squareup.picasso.Picasso
import org.json.JSONObject
import java.io.IOException

class SupportChatAdapter(
    private val mContext: Context,
    private var mMessageList: List<SupportChatListModel>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mediaPlayer: MediaPlayer? = null
    private var updateWaveform: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())
    private var playingPosition = -1
    private val dummyIntegerValue = (0 until 100).map { (Math.random() * 100).toInt() as Integer }

    fun addAll(mList: List<SupportChatListModel>) {
        mMessageList = mList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            1 -> ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item, parent, false))
            2 -> RecieveViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.recive_layout, parent, false))
            3, 5 -> ViewHolderImage(LayoutInflater.from(parent.context).inflate(R.layout.chat_image_item, parent, false))
            else -> RecieveViewHolderImage(LayoutInflater.from(parent.context).inflate(R.layout.recive_image_layout, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = mMessageList[position]
        when (holder.itemViewType) {
            1 -> (holder as ViewHolder).bind(message)
            2 -> (holder as RecieveViewHolder).bind(message)
            3 -> (holder as ViewHolderImage).bind(message, 3)
            4 -> (holder as RecieveViewHolderImage).bind(message, 4)
            5 -> (holder as ViewHolderImage).bind(message, 5)
            6 -> (holder as RecieveViewHolderImage).bind(message, 6)
        }
    }

    override fun getItemCount(): Int = mMessageList.size

    override fun getItemViewType(position: Int): Int {
        val message = mMessageList[position]
        return when {
            message.senderType == 2 && message.messageType == 1 -> 1
            message.senderType == 1 && message.messageType == 1 -> 2
            message.senderType == 2 && message.messageType == 2 -> 3
            message.senderType == 1 && message.messageType == 2 -> 4
            message.senderType == 2 && message.messageType == 3 -> 5
            message.senderType == 1 && message.messageType == 3 -> 6
            else -> 2
        }
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageText: TextView = itemView.findViewById(R.id.tvMessage)
        private val tv_time: TextView = itemView.findViewById(R.id.tv_time)

        fun bind(message: SupportChatListModel) {
            messageText.text = message.message
            tv_time.text = message.createdAt?.takeIf { it.isNotBlank() }?.let {
                DateOperations.parseChatDateChangeSupport(it)
            } ?: "now"
        }
    }

    private inner class RecieveViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessageRecive: TextView = itemView.findViewById(R.id.tvMessage)
        private val tv_time: TextView = itemView.findViewById(R.id.tv_time)

        fun bind(message: SupportChatListModel) {
            tvMessageRecive.text = message.message
            tv_time.text = message.createdAt?.takeIf { it.isNotBlank() }?.let {
                DateOperations.parseChatDateChangeSupport(it)
            } ?: "now"
        }
    }

    inner class ViewHolderImage(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tv_time: TextView = itemView.findViewById(R.id.tv_time)
        private val imgMessage: ImageView = itemView.findViewById(R.id.imgMessage)
        private val llAudio: LinearLayout = itemView.findViewById(R.id.llAudio)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        private val tvLabel: TextView = itemView.findViewById(R.id.tvLabel)
        private val waveformSeekBar: CustomWaveSeekBar = itemView.findViewById(R.id.waveformSeekBar)
        private val playPauseButton: ImageView = itemView.findViewById(R.id.playPauseButton)

        init {
            waveformSeekBar.setAmplitudes(dummyIntegerValue)
        }

        fun bind(message: SupportChatListModel, type: Int) {
            when (type) {
                3 -> {
                    llAudio.visibility = View.GONE
                    imgMessage.visibility = View.VISIBLE
                    Picasso.get().load(message.message).into(imgMessage)
                }
                else -> {
                    llAudio.visibility = View.VISIBLE
                    imgMessage.visibility = View.GONE
                    playPauseButton.setImageResource(
                        if (message.isPlay) R.drawable.pause_blue else R.drawable.play_blue
                    )
                }
            }

            playPauseButton.setOnClickListener {
                when {
                    message.isPlay -> {
                        mMessageList.forEach { it.isPlay = false }
                        waveformSeekBar.setProgress(0)
                        notifyDataSetChanged()
                        pauseAudio()
                    }
                    else -> {
                        mMessageList.forEach { it.isPlay = false }
                        message.isPlay = true
                        notifyDataSetChanged()
                        playAudio(message.message ?: "")
                    }
                }
            }

            tv_time.text = message.createdAt?.takeIf { it.isNotBlank() && it != "now" }?.let {
                DateOperations.parseChatDateChangeSupport(it)
            } ?: "now"

            message.chat_details?.let {
                try {
                    val jsonObject = JSONObject(it)
                    tvDuration.visibility = View.VISIBLE
                    tvLabel.visibility = View.VISIBLE
                    tvDuration.text = jsonObject.getString("length")
                    tvLabel.text = jsonObject.getString("label")
                } catch (e: Exception) {
                    tvDuration.visibility = View.GONE
                    tvLabel.visibility = View.GONE
                    e.printStackTrace()
                }
            } ?: run {
                tvDuration.visibility = View.GONE
                tvLabel.visibility = View.GONE
            }
        }

        private fun playAudio(filePath: String) {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                try {
                    setDataSource(filePath)
                    prepare()
                    start()
                    playPauseButton.setImageResource(R.drawable.pause_blue)
                    updateWaveform()
                    setOnCompletionListener { stopAudio() }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }

        private fun updateWaveform() {
            updateWaveform = object : Runnable {
                override fun run() {
                    mediaPlayer?.let { mp ->
                        if (mp.isPlaying) {
                            val duration = mp.duration
                            val current = mp.currentPosition
                            val totalBars = dummyIntegerValue.size
                            val progressIndex = ((current.toFloat() / duration) * totalBars).toInt()
                            waveformSeekBar.setProgress(progressIndex)
                            handler.postDelayed(this, 100)
                        }
                    }
                }
            }
            handler.post(updateWaveform!!)
        }

        private fun pauseAudio() {
            mediaPlayer?.takeIf { it.isPlaying }?.apply {
                pause()
                playPauseButton.setImageResource(R.drawable.play_blue)
            }
        }

        private fun stopAudio() {
            mediaPlayer?.apply {
                stop()
                release()
            }
            mediaPlayer = null
            updateWaveform?.let { handler.removeCallbacks(it) }
            waveformSeekBar.setProgress(0)
            playPauseButton.setImageResource(R.drawable.play_blue)
            playingPosition = -1
        }
    }

    private inner class RecieveViewHolderImage(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tv_time: TextView = itemView.findViewById(R.id.tv_time)
        private val imgMessage: ImageView = itemView.findViewById(R.id.imgMessage)
        private val llAudio: LinearLayout = itemView.findViewById(R.id.llAudio)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        private val tvLabel: TextView = itemView.findViewById(R.id.tvLabel)
        private val waveformSeekBar: CustomWaveSeekBar = itemView.findViewById(R.id.waveformSeekBar)
        private val playPauseButton: ImageView = itemView.findViewById(R.id.playPauseButton)

        init {
            waveformSeekBar.setAmplitudes(dummyIntegerValue)
        }

        fun bind(message: SupportChatListModel, type: Int) {
            when (type) {
                4 -> {
                    llAudio.visibility = View.GONE
                    imgMessage.visibility = View.VISIBLE
                    Picasso.get().load(message.message).into(imgMessage)
                }
                else -> {
                    llAudio.visibility = View.VISIBLE
                    imgMessage.visibility = View.GONE
                    playPauseButton.setImageResource(
                        if (message.isPlay) R.drawable.pause_blue else R.drawable.play_blue
                    )
                }
            }

            playPauseButton.setOnClickListener {
                when {
                    message.isPlay -> {
                        mMessageList.forEach { it.isPlay = false }
                        waveformSeekBar.setProgress(0)
                        notifyDataSetChanged()
                        pauseAudio()
                    }
                    else -> {
                        mMessageList.forEach { it.isPlay = false }
                        message.isPlay = true
                        notifyDataSetChanged()
                        playAudio(message.message ?: "")
                    }
                }
            }

            tv_time.text = message.createdAt?.takeIf { it.isNotBlank() && it != "now" }?.let {
                DateOperations.parseChatDateChangeSupport(it)
            } ?: "now"

            message.chat_details?.let {
                try {
                    val jsonObject = JSONObject(it)
                    tvDuration.visibility = View.VISIBLE
                    tvLabel.visibility = View.VISIBLE
                    tvDuration.text = jsonObject.getString("length")
                    tvLabel.text = jsonObject.getString("label")
                } catch (e: Exception) {
                    tvDuration.visibility = View.GONE
                    tvLabel.visibility = View.GONE
                    e.printStackTrace()
                }
            } ?: run {
                tvDuration.visibility = View.GONE
                tvLabel.visibility = View.GONE
            }
        }

        private fun playAudio(filePath: String) {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                try {
                    setDataSource(filePath)
                    prepare()
                    start()
                    playPauseButton.setImageResource(R.drawable.pause_blue)
                    updateWaveform()
                    setOnCompletionListener { stopAudio() }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }

        private fun updateWaveform() {
            updateWaveform = object : Runnable {
                override fun run() {
                    mediaPlayer?.let { mp ->
                        if (mp.isPlaying) {
                            val duration = mp.duration
                            val current = mp.currentPosition
                            val totalBars = dummyIntegerValue.size
                            val progressIndex = ((current.toFloat() / duration) * totalBars).toInt()
                            waveformSeekBar.setProgress(progressIndex)
                            handler.postDelayed(this, 100)
                        }
                    }
                }
            }
            handler.post(updateWaveform!!)
        }

        private fun pauseAudio() {
            mediaPlayer?.takeIf { it.isPlaying }?.apply {
                pause()
                playPauseButton.setImageResource(R.drawable.play_blue)
            }
        }

        private fun stopAudio() {
            mediaPlayer?.apply {
                stop()
                release()
            }
            mediaPlayer = null
            updateWaveform?.let { handler.removeCallbacks(it) }
            waveformSeekBar.setProgress(0)
            playPauseButton.setImageResource(R.drawable.play_blue)
            playingPosition = -1
        }
    }
}
