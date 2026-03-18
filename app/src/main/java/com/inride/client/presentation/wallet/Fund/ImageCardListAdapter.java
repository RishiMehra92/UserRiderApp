package com.inride.client.presentation.wallet.Fund;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.presentation.wallet.AddFundsActivityNew;
import com.squareup.picasso.Picasso;
import java.util.List;
import com.inride.client.R;
import com.inride.client.presentation.wallet.AmountModel.AmountListWallet;


public class ImageCardListAdapter extends RecyclerView.Adapter<ImageCardListAdapter.ViewHolder>{
    private List<AmountListWallet>  listdata;
    Context mContext;
    public ImageCardListAdapter(List<AmountListWallet> arrayListCard, Context mContext) {
        this.listdata = arrayListCard;
        this.mContext = mContext;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem= layoutInflater.inflate(R.layout.item_image_cards_view, parent, false);
        ViewHolder viewHolder = new ViewHolder(listItem);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
       // final CardModel myListData = listdata.get(position);
        //holder.imgCard.setText(listdata.get(position).getBrand()+"-"+listdata.get(position).getLast4());

        try {
            Picasso.get()
                    .load(listdata.get(position).getImage())
                    .into(holder.imgCard);

        } catch (Exception e) {
            e.printStackTrace();
        }

        if(listdata.get(position).isSelected()){
            //holder.imgCard.setBackground(mContext.getDrawable(R.drawable.border));
            holder.imgSelected.setVisibility(View.VISIBLE);
        }else{
            //holder.imgCard.setBackground(null);
            holder.imgSelected.setVisibility(View.GONE);
        }

        holder.imgCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int i=0;i<listdata.size();i++){
                    listdata.get(i).setSelected(false);
                }
                listdata.get(position).setSelected(true);
                ((AddFundsActivityNew)mContext).checkNextButton(listdata.get(position).getAmount());
                notifyDataSetChanged();
            }
        });

    }


    @Override
    public int getItemCount() {
        return listdata.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imgCard,imgSelected;
        public RelativeLayout relativeLayout;
        public ViewHolder(View itemView) {
            super(itemView);
          //  this.imageView = (ImageView) itemView.findViewById(R.id.imageView);
            this.imgCard =  itemView.findViewById(R.id.imgCard);
            this.imgSelected =  itemView.findViewById(R.id.imgSelected);
        }
    }


}