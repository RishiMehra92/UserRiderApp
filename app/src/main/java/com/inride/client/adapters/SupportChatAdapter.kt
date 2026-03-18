package com.inride.client.adapters;

import android.content.Context;
import android.media.Image;
import android.media.MediaPlayer;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.Models.chatscreen.ChatListModel;
import com.inride.client.Models.chatscreen.SupportChatListModel;
import com.inride.client.R;
import com.inride.client.Utils.CustomWaveSeekBar;
import com.inride.client.Utils.DateOperations;
import com.inride.client.common.Preferences;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SupportChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private Context mContext;
     private List<SupportChatListModel> mMessageList;
    private MediaPlayer mediaPlayer;
    private Runnable updateWaveform;
    private Handler handler = new Handler();

    private int playingPosition = -1;

    List<Integer> dummyIntegerValue = new ArrayList<>();


    public SupportChatAdapter(Context mContext, List<SupportChatListModel> mMessageList) {
        this.mContext = mContext;
         this.mMessageList = mMessageList;
        for (int i = 0; i < 100; i++) {
            dummyIntegerValue.add((int) (Math.random() * 100)); // between 0 and view height
        }
    }

    public void addAll(List<SupportChatListModel> mList){
        mMessageList = mList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == 1) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_message_item, parent, false);
            return new ViewHolder(view);
        }
        if (viewType == 2) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recive_layout, parent, false);
            return new RecieveViewHolder(view);
        }
        if (viewType == 3) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_image_item, parent, false);
            return new ViewHolderImage(view);
        }
        if (viewType == 4) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recive_image_layout, parent, false);
            return new RecieveViewHolderImage(view);
        }
        if (viewType == 5) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_image_item, parent, false);
            return new ViewHolderImage(view);
        }
        if (viewType == 6) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recive_image_layout, parent, false);
            return new RecieveViewHolderImage(view);
        }



        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        SupportChatListModel message = (SupportChatListModel) mMessageList.get(position);
        //VIEW 1
        switch (holder.getItemViewType()) {
            case 1:
                ((ViewHolder) holder).bind(message);
                break;
            case 2:
                ((RecieveViewHolder) holder).bind(message);
                break;
            case 3:
                ((ViewHolderImage) holder).bind(message,3);
                break;
            case 4:
                ((RecieveViewHolderImage) holder).bind(message,4);
                break;
            case 5:
                ((ViewHolderImage) holder).bind(message,5);
                break;
            case 6:
                ((RecieveViewHolderImage) holder).bind(message,6);
                break;
        }
    }


    @Override
    public int getItemCount() {
        return mMessageList.size();

    }

    @Override
    public int getItemViewType(int position) {

        SupportChatListModel message = (SupportChatListModel) mMessageList.get(position);
        // Sender Type = 1 for admin and Sender type = 2 for user
        // Message Type = 1 for text and 2 for image
        if (message.getSenderType() == 2 && message.getMessageType() == 1) {
            // If the current user is the sender of the message
            return 1;
        } else if (message.getSenderType() == 1 && message.getMessageType() == 1) {
            // If the current user is the sender of the message
            return 2;
        } else if (message.getSenderType() == 2 && message.getMessageType() == 2) {
            // If the current user is the sender of the message
            return 3;
        } else if (message.getSenderType() == 1 && message.getMessageType() == 2) {
            // If the current user is the sender of the message
            return 4;
        } else if (message.getSenderType() == 2 && message.getMessageType() == 3) {
            // If the current user is the sender of the message
            return 5;
        } else if (message.getSenderType() == 1 && message.getMessageType() == 3) {
            // If the current user is the sender of the message
            return 6;
        } else {
            // If some other user sent the message
            return 2;
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView tv_time;
        TextView messageText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.tvMessage);
            tv_time = itemView.findViewById(R.id.tv_time);

        }
        void bind(SupportChatListModel message) {
            messageText.setText(message.getMessage());
            if(message.getCreatedAt() != null && !message.getCreatedAt().equalsIgnoreCase("")){
                String time =   DateOperations.parseChatDateChangeSupport(message.getCreatedAt());
                tv_time.setText(time);
            }else{
                tv_time.setText("now");
            }
            // Format the stored timestamp into a readable String using method.
        }
    }

    private class RecieveViewHolder extends  RecyclerView.ViewHolder {
        TextView tvMessageRecive, tv_time, nameText;

        public RecieveViewHolder(View view) {
            super(view);
            tvMessageRecive = view.findViewById(R.id.tvMessage);
            nameText = view.findViewById(R.id.tv_name);
            tv_time = view.findViewById(R.id.tv_time);
        }
        void bind(SupportChatListModel message) {
            tvMessageRecive.setText(message.getMessage());
          //  nameText.setText(customerName);

            if(message.getCreatedAt() != null && !message.getCreatedAt().equalsIgnoreCase("")){
                String time =   DateOperations.parseChatDateChangeSupport(message.getCreatedAt());
                tv_time.setText(time);
            }else{
                tv_time.setText("now");
            }
        }
    }


    public class ViewHolderImage extends  RecyclerView.ViewHolder {

        TextView tv_time;
        ImageView imgMessage;
        LinearLayout llAudio;
        TextView tvDuration;
        TextView tvLabel;
        CustomWaveSeekBar waveformSeekBar;
        ImageView playPauseButton;

        public ViewHolderImage(@NonNull View itemView) {
            super(itemView);
            imgMessage = itemView.findViewById(R.id.imgMessage);
            tv_time = itemView.findViewById(R.id.tv_time);
            llAudio = itemView.findViewById(R.id.llAudio);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvLabel = itemView.findViewById(R.id.tvLabel);
            playPauseButton = itemView.findViewById(R.id.playPauseButton);
            waveformSeekBar = itemView.findViewById(R.id.waveformSeekBar);
            waveformSeekBar.setAmplitudes(dummyIntegerValue);

        }
        void bind(SupportChatListModel message,int type) {
            if(type == 3){
                llAudio.setVisibility(View.GONE);
                imgMessage.setVisibility(View.VISIBLE);
                Picasso.get()
                        .load(message.getMessage())
                        .into(imgMessage);
            }else{
                llAudio.setVisibility(View.VISIBLE);
                imgMessage.setVisibility(View.GONE);
                if(message.getPlay()){
                    playPauseButton.setImageResource(R.drawable.pause_blue);
                }else{
                    playPauseButton.setImageResource(R.drawable.play_blue);
                }
            }


            playPauseButton.setOnClickListener(v -> {
                if (message.getPlay()) {
                    for (int i=0;i<mMessageList.size();i++){
                        mMessageList.get(i).setPlay(false);
                    }
                    waveformSeekBar.setProgress(0);
                    notifyDataSetChanged();
                    pauseAudio();
                } else {
                    for (int i=0;i<mMessageList.size();i++){
                        mMessageList.get(i).setPlay(false);
                    }
                    message.setPlay(true);
                    notifyDataSetChanged();
                    playAudio(message.getMessage());
                }
            });

            if(message.getCreatedAt() != null && !message.getCreatedAt().equalsIgnoreCase("") && !message.getCreatedAt().equalsIgnoreCase("now")){
                String time =   DateOperations.parseChatDateChangeSupport(message.getCreatedAt());
                tv_time.setText(time);
            }else{
                tv_time.setText("now");
            }

            if(message.getChat_details() != null){
                try{
                    tvDuration.setVisibility(View.VISIBLE);
                    tvLabel.setVisibility(View.VISIBLE);
                    JSONObject jsonObject = new JSONObject(message.getChat_details());
                    tvDuration.setText(jsonObject.getString("length"));
                    tvLabel.setText(jsonObject.getString("label"));
                }catch (Exception e){
                    tvDuration.setVisibility(View.GONE);
                    tvLabel.setVisibility(View.GONE);
                    e.printStackTrace();
                }
            }else{
                tvDuration.setVisibility(View.GONE);
                tvLabel.setVisibility(View.GONE);
            }


            // Format the stored timestamp into a readable String using method.
        }

        private void playAudio(String filePath) {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.setDataSource(filePath);
                mediaPlayer.prepare();
                mediaPlayer.start();
                playPauseButton.setImageResource(R.drawable.pause_blue);
                updateWaveform();
                mediaPlayer.setOnCompletionListener(mp -> stopAudio());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void updateWaveform() {
            updateWaveform = new Runnable() {
                @Override
                public void run() {
                    if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                        int duration = mediaPlayer.getDuration();
                        int current = mediaPlayer.getCurrentPosition();
                        int totalBars = dummyIntegerValue.size();

                        int progressIndex = (int) (((float) current / duration) * totalBars);

                        waveformSeekBar.setProgress(progressIndex);

                        handler.postDelayed(this, 100); // update every 0.1 sec
                    }
                }
            };
            handler.post(updateWaveform);
        }


        private void pauseAudio() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playPauseButton.setImageResource(R.drawable.play_blue);
            }
        }

        private void stopAudio() {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
                handler.removeCallbacks(updateWaveform);
                waveformSeekBar.setProgress(0);
                playPauseButton.setImageResource(R.drawable.play_blue);
                playingPosition = -1;
            }
        }

    }

    private class RecieveViewHolderImage extends  RecyclerView.ViewHolder {
        TextView  tv_time;
        ImageView imgMessage;
        LinearLayout llAudio;
        TextView tvDuration;
        TextView tvLabel;
        CustomWaveSeekBar waveformSeekBar;
        ImageView playPauseButton;


        public RecieveViewHolderImage(View view) {
            super(view);
            tv_time = view.findViewById(R.id.tv_time);
            imgMessage = view.findViewById(R.id.imgMessage);
            llAudio = view.findViewById(R.id.llAudio);
            tvDuration = view.findViewById(R.id.tvDuration);
            tvLabel = view.findViewById(R.id.tvLabel);
            playPauseButton = view.findViewById(R.id.playPauseButton);
            waveformSeekBar = itemView.findViewById(R.id.waveformSeekBar);
            waveformSeekBar.setAmplitudes(dummyIntegerValue);

        }
        void bind(SupportChatListModel message,int type) {
            if(type == 4){
                llAudio.setVisibility(View.GONE);
                imgMessage.setVisibility(View.VISIBLE);
                Picasso.get()
                        .load(message.getMessage())
                        .into(imgMessage);
            }else{
                llAudio.setVisibility(View.VISIBLE);
                imgMessage.setVisibility(View.GONE);
                if(message.getPlay()){
                    playPauseButton.setImageResource(R.drawable.pause_blue);
                }else{
                    playPauseButton.setImageResource(R.drawable.play_blue);
                }
            }


            playPauseButton.setOnClickListener(v -> {
                if (message.getPlay()) {
                    for (int i=0;i<mMessageList.size();i++){
                        mMessageList.get(i).setPlay(false);
                    }
                    waveformSeekBar.setProgress(0);
                    notifyDataSetChanged();
                    pauseAudio();
                } else {
                    for (int i=0;i<mMessageList.size();i++){
                        mMessageList.get(i).setPlay(false);
                    }
                    message.setPlay(true);
                    notifyDataSetChanged();
                    playAudio(message.getMessage());
                }
            });

            if(message.getCreatedAt() != null && !message.getCreatedAt().equalsIgnoreCase("") && !message.getCreatedAt().equalsIgnoreCase("now")){
                String time =   DateOperations.parseChatDateChangeSupport(message.getCreatedAt());
                tv_time.setText(time);
            }else{
                tv_time.setText("now");
            }

            if(message.getChat_details() != null){
                try{
                    tvDuration.setVisibility(View.VISIBLE);
                    tvLabel.setVisibility(View.VISIBLE);
                    JSONObject jsonObject = new JSONObject(message.getChat_details());
                    tvDuration.setText(jsonObject.getString("length"));
                    tvLabel.setText(jsonObject.getString("label"));
                }catch (Exception e){
                    tvDuration.setVisibility(View.GONE);
                    tvLabel.setVisibility(View.GONE);
                    e.printStackTrace();
                }
            }else{
                tvDuration.setVisibility(View.GONE);
                tvLabel.setVisibility(View.GONE);
            }
        }

        private void playAudio(String filePath) {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.setDataSource(filePath);
                mediaPlayer.prepare();
                mediaPlayer.start();
                 playPauseButton.setImageResource(R.drawable.pause_blue);
                updateWaveform();
                mediaPlayer.setOnCompletionListener(mp -> stopAudio());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void updateWaveform() {
            updateWaveform = new Runnable() {
                @Override
                public void run() {
                    if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                        int duration = mediaPlayer.getDuration();
                        int current = mediaPlayer.getCurrentPosition();
                        int totalBars = dummyIntegerValue.size();

                        int progressIndex = (int) (((float) current / duration) * totalBars);

                        waveformSeekBar.setProgress(progressIndex);

                        handler.postDelayed(this, 100); // update every 0.1 sec
                    }
                }
            };
            handler.post(updateWaveform);
        }


        private void pauseAudio() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playPauseButton.setImageResource(R.drawable.play_blue);
            }
        }

        private void stopAudio() {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
                handler.removeCallbacks(updateWaveform);
                waveformSeekBar.setProgress(0);
                playPauseButton.setImageResource(R.drawable.play_blue);
                playingPosition = -1;
            }
        }

    }
}
