package com.example.nirbhaya;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SelfDefenceAdapter extends RecyclerView.Adapter<SelfDefenceAdapter.ViewHolder> {

    private List<SelfDefenceTip> tipList;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageTip;
        TextView titleTip, descTip;

        public ViewHolder(View view) {
            super(view);
            imageTip = view.findViewById(R.id.imageTip);
            titleTip = view.findViewById(R.id.titleTip);
            descTip = view.findViewById(R.id.descTip);
        }
    }

    public SelfDefenceAdapter(List<SelfDefenceTip> tipList) {
        this.tipList = tipList;
    }

    @Override
    public SelfDefenceAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tip, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        SelfDefenceTip tip = tipList.get(position);
        holder.imageTip.setImageResource(tip.imageResId);
        holder.titleTip.setText(tip.title);
        holder.descTip.setText(tip.description);
    }

    @Override
    public int getItemCount() {
        return tipList.size();
    }
}

