package com.inride.android.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.android.R;
import com.inride.android.activity.ChatActivity;

import java.util.ArrayList;

public class ShortMessageAdapter extends RecyclerView.Adapter<ShortMessageAdapter.ViewHolder> {
    private ArrayList<String> names;
    ChatActivity chatActivity;
    public ShortMessageAdapter(ArrayList<String> names, ChatActivity chatActivity) {
        this.names = names;
        this.chatActivity = chatActivity;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.layout_chat_short_messages, parent, false);
        return new ViewHolder(v);
    }
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.txt_shotMessage.setText(names.get(position));
        holder.constraintMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((ChatActivity)chatActivity).sendDirectMessage(names.get(position));
            }
        });
    }
    @Override
    public int getItemCount() {
        return names.size();
    }
    class ViewHolder extends RecyclerView.ViewHolder {
        TextView txt_shotMessage;
        ConstraintLayout constraintMessage;
        ViewHolder(View itemView) {
            super(itemView);
            txt_shotMessage = (TextView) itemView.findViewById(R.id.txt_shotMessage);
            constraintMessage =  itemView.findViewById(R.id.constraintMessage);
        }
    }

}
