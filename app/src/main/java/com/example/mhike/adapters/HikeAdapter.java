package com.example.mhike.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.models.Hike;

import java.util.ArrayList;
import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.VH> {

    public interface OnItemClick {
        void onClick(Hike item);
        void onLongClick(Hike item);
    }

    private List<Hike> data = new ArrayList<>();
    private final OnItemClick listener;

    public HikeAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void submit(List<Hike> list) {
        if (list == null) {
            data = new ArrayList<>();
        } else {
            data = list;
        }
        notifyDataSetChanged();
    }

    // 👇 thêm để main activity dễ thao tác
    public Hike getItem(int position) {
        return data.get(position);
    }

    public void removeAt(int position) {
        data.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hike, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Hike item = data.get(position);
        h.tvName.setText(item.name);
        h.tvMeta.setText(item.location + " • " + item.date);

        h.itemView.setOnClickListener(v -> listener.onClick(item));
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvMeta;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
        }
    }
}
