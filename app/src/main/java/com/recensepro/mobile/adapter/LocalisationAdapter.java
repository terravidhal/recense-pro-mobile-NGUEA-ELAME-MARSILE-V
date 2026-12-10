package com.recensepro.mobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Localisation;

import java.util.ArrayList;
import java.util.List;

public class LocalisationAdapter extends RecyclerView.Adapter<LocalisationAdapter.LocalisationViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(Localisation localisation);
    }

    private final List<Localisation> localisations = new ArrayList<>();
    private final OnDeleteClickListener listener;

    public LocalisationAdapter(OnDeleteClickListener listener) {
        this.listener = listener;
    }

    public void setLocalisations(List<Localisation> newLocalisations) {
        localisations.clear();
        if (newLocalisations != null) {
            localisations.addAll(newLocalisations);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LocalisationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_localisation, parent, false);
        return new LocalisationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocalisationViewHolder holder, int position) {
        Localisation localisation = localisations.get(position);
        holder.textLocalisation.setText(localisation.toString());
        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(localisation);
        });
    }

    @Override
    public int getItemCount() {
        return localisations.size();
    }

    static class LocalisationViewHolder extends RecyclerView.ViewHolder {
        final TextView textLocalisation;
        final ImageButton buttonDelete;

        LocalisationViewHolder(@NonNull View itemView) {
            super(itemView);
            textLocalisation = itemView.findViewById(R.id.textLocalisation);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
