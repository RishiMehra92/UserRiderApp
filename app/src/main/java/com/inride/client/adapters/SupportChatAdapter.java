package com.inride.client.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.Models.chatscreen.ChatListModel;
import com.inride.client.Models.chatscreen.SupportChatListModel;
import com.inride.client.R;
import com.inride.client.Utils.DateOperations;
import com.inride.client.common.Preferences;

import java.util.List;

public class SupportChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private Context mContext;
     private List<SupportChatListModel> mMessageList;

    public SupportChatAdapter(Context mContext, List<SupportChatListModel> mMessageList) {
        this.mContext = mContext;
         this.mMessageList = mMessageList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == 1) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_message_item, parent, false);
            return new ViewHolder(view);
        }
        if (viewType == 2) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recive_layout, parent, false);
            return new RecieveViewHolder(view);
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
        }
    }


    @Override
    public int getItemCount() {
        return mMessageList.size();

    }

    @Override
    public int getItemViewType(int position) {
        SupportChatListModel message = (SupportChatListModel) mMessageList.get(position);
        if (message.getSenderId().toString().equals(Preferences.get(mContext,Preferences.KEY_USER_ID))) {
            // If the current user is the sender of the message
            return 1;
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

    private class RecieveViewHolder extends ViewHolder {
        TextView tvMessageRecive, tv_time, nameText;

        public RecieveViewHolder(View view) {
            super(view);
            tvMessageRecive = view.findViewById(R.id.tvMessage);
            nameText = view.findViewById(R.id.tv_name);
            tv_time = view.findViewById(R.id.tv_time);
        }
        void bind(ChatListModel message) {
            messageText.setText(message.getMessage());
          //  nameText.setText(customerName);

            if(message.getCreatedAt() != null && !message.getCreatedAt().equalsIgnoreCase("")){
                String time =   DateOperations.parseChatDateChangeSupport(message.getCreatedAt());
                tv_time.setText(time);
            }else{
                tv_time.setText("now");
            }
        }
    }
}
