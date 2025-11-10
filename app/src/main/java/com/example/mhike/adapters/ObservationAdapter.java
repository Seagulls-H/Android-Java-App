package com.example.mhike.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.models.Observation;

import java.util.ArrayList;
import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.VH> {

    public interface OnItemClick {
        void onClick(Observation o);
    }

    public interface OnDeleteClick {
        void onDelete(Observation o);
    }

    private List<Observation> data = new ArrayList<>();
    private final OnItemClick clickListener;
    private final OnDeleteClick deleteListener;

    public ObservationAdapter(OnItemClick clickListener, OnDeleteClick deleteListener) {
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }

    public void submit(List<Observation> list) {
        if (list == null) {
            data = new ArrayList<>();
        } else {
            data = list;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_observation, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Observation o = data.get(position);
        holder.tvText.setText(o.text);
        holder.tvTime.setText(o.time);
        holder.tvNote.setText(o.note == null ? "" : o.note);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onClick(o);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(o);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvText, tvTime, tvNote;
        ImageButton btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvObsText);
            tvTime = itemView.findViewById(R.id.tvObsTime);
            tvNote = itemView.findViewById(R.id.tvObsNote);
            btnDelete = itemView.findViewById(R.id.btnDeleteObs);
        }
    }
}
