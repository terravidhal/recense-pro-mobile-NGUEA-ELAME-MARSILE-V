package com.recensepro.mobile.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Constants;
import com.recensepro.mobile.model.RegionCount;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Travail personnel : un recensement par region, construit en appelant
 * GET /api/v1/persons/region/{region}/count une fois PAR region (il n'existe pas de
 * endpoint "toutes les stats en un seul appel" dans l'API du TP1 — ici cote mobile, on
 * lance les 10 appels en parallele et on attend que tous aient repondu avant d'afficher
 * le resultat trie, un peu comme un Promise.all() en JS, mais avec des callbacks Retrofit
 * puisque Java (sans coroutines/RxJava) n'a pas d'equivalent direct a async/await ici.
 */
public class StatsActivity extends AppCompatActivity {

    private final List<RegionCount> results = new ArrayList<>();
    private final AtomicInteger pending = new AtomicInteger(Constants.REGIONS.length);
    private StatsAdapter adapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        progressBar = findViewById(R.id.progressBar);
        RecyclerView recyclerView = findViewById(R.id.recyclerStats);
        adapter = new StatsAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        for (String region : Constants.REGIONS) {
            loadCount(region);
        }
    }

    private void loadCount(String region) {
        RetrofitClient.getApiService().countByRegion(region).enqueue(new Callback<RegionCount>() {
            @Override
            public void onResponse(@NonNull Call<RegionCount> call, @NonNull Response<RegionCount> response) {
                if (response.isSuccessful() && response.body() != null) {
                    synchronized (results) {
                        results.add(response.body());
                    }
                }
                onOneFinished();
            }

            @Override
            public void onFailure(@NonNull Call<RegionCount> call, @NonNull Throwable t) {
                onOneFinished();
            }
        });
    }

    private void onOneFinished() {
        if (pending.decrementAndGet() == 0) {
            synchronized (results) {
                Collections.sort(results, Comparator.comparingLong(RegionCount::getNombrePersonnes).reversed());
                adapter.setData(results);
            }
            progressBar.setVisibility(View.GONE);
            if (results.isEmpty()) {
                Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static class StatsAdapter extends RecyclerView.Adapter<StatsAdapter.StatViewHolder> {
        private final List<RegionCount> data = new ArrayList<>();

        void setData(List<RegionCount> newData) {
            data.clear();
            data.addAll(newData);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public StatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stat, parent, false);
            return new StatViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull StatViewHolder holder, int position) {
            RegionCount item = data.get(position);
            holder.textRegion.setText(item.getRegion());
            holder.textCount.setText(String.valueOf(item.getNombrePersonnes()));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class StatViewHolder extends RecyclerView.ViewHolder {
            final TextView textRegion;
            final TextView textCount;

            StatViewHolder(@NonNull View itemView) {
                super(itemView);
                textRegion = itemView.findViewById(R.id.textRegion);
                textCount = itemView.findViewById(R.id.textCount);
            }
        }
    }
}
