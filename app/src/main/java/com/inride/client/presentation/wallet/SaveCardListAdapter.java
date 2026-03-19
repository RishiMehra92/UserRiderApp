package com.inride.client.presentation.wallet;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.inride.client.R;
import com.inride.client.presentation.wallet.RechargeWalletActivityNew;

public class SaveCardListAdapter extends RecyclerView.Adapter<SaveCardListAdapter.ViewHolder>{
    private List<TestCardSaveModel>  listdata;
    Context mContext;
    public SaveCardListAdapter(List<TestCardSaveModel> arrayListCard, Context mContext) {
        this.listdata = arrayListCard;
        this.mContext = mContext;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem= layoutInflater.inflate(R.layout.item_save_cards_view, parent, false);
        ViewHolder viewHolder = new ViewHolder(listItem);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
       // final CardModel myListData = listdata.get(position);
        holder.img_cardNumber.setText(listdata.get(position).getLast4());


        if (listdata.get(position).getSelect().equals("1")){
            holder.imgDelete.setBackground(mContext.getDrawable(R.drawable.ic_selected_cards));

        }else{
            holder.imgDelete.setBackground(mContext.getDrawable(R.drawable.ic_selectcard_));
        }
        if(listdata.get(position).getBrand().equals("VISA")){
            holder.img_cardIC.setBackground(mContext.getDrawable(R.drawable.ic_visa));
        }else if(listdata.get(position).getBrand().equals("MADA")){
            holder.img_cardIC.setBackground(mContext.getDrawable(R.drawable.ic_mada));
        }else {
            holder.img_cardIC.setBackground(mContext.getDrawable(R.drawable.ic_master));
        }
        holder.rr_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mContext.startActivity(new Intent(mContext, RechargeWalletActivityNew.class));
            }
        });

       /* holder.imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final CharSequence[] displayOptions = {mContext.getString(R.string.delete), mContext.getString(R.string.cancel)};
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setTitle(mContext.getString(R.string.are_you_sure_delete_card));
                builder.setItems(displayOptions, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (displayOptions[which].equals(mContext.getString(R.string.delete))) {
                            //removeImageFromList(position);
                            ((WalletBalanceActivity)mContext).deleteCards(listdata.get(position));

                        } else {
                            dialog.dismiss();
                        }
                    }
                });
                builder.show();
            }
        });*/
    }


    @Override
    public int getItemCount() {
        return listdata.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;
        public TextView img_cardNumber;
        ImageView imgDelete;
        ImageView img_cardIC;
        RelativeLayout rr_card;

        public RelativeLayout relativeLayout;
        public ViewHolder(View itemView) {
            super(itemView);
          //  this.imageView = (ImageView) itemView.findViewById(R.id.imageView);
            this.img_cardNumber = (TextView) itemView.findViewById(R.id.img_cardNumber);
            this.imgDelete = itemView.findViewById(R.id.imgDelete);
            this.img_cardIC = itemView.findViewById(R.id.img_cardIC);
            this.rr_card = itemView.findViewById(R.id.rr_card);
        }
    }
}