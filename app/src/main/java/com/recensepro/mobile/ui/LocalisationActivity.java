package com.recensepro.mobile.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.adapter.LocalisationAdapter;
import com.recensepro.mobile.model.Constants;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocalisationActivity extends AppCompatActivity implements LocalisationAdapter.OnDeleteClickListener {

    private LocalisationAdapter adapter;
    private TextView textEmpty;
    private Spinner spinnerRegion;
    private EditText editDepartement, editArrondissement, editQuartier;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_localisation);

        spinnerRegion = findViewById(R.id.spinnerRegion);
        editDepartement = findViewById(R.id.editDepartement);
        editArrondissement = findViewById(R.id.editArrondissement);
        editQuartier = findViewById(R.id.editQuartier);
        textEmpty = findViewById(R.id.textEmpty);

        spinnerRegion.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Constants.REGIONS));

        RecyclerView recyclerView = findViewById(R.id.recyclerLocalisations);
        adapter = new LocalisationAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        findViewById(R.id.buttonAdd).setOnClickListener(v -> onAddClicked());

        loadLocalisations();
    }

    private void loadLocalisations() {
        RetrofitClient.getApiService().getAllLocalisations().enqueue(new Callback<List<Localisation>>() {
            @Override
            public void onResponse(@NonNull Call<List<Localisation>> call, @NonNull Response<List<Localisation>> response) {
                if (response.isSuccessful()) {
                    adapter.setLocalisations(response.body());
                    boolean empty = response.body() == null || response.body().isEmpty();
                    textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(LocalisationActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Localisation>> call, @NonNull Throwable t) {
                Toast.makeText(LocalisationActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void onAddClicked() {
        String departement = editDepartement.getText().toString().trim();
        String arrondissement = editArrondissement.getText().toString().trim();
        String quartier = editQuartier.getText().toString().trim();

        boolean valid = true;
        if (departement.isEmpty()) {
            editDepartement.setError(getString(R.string.error_required));
            valid = false;
        }
        if (arrondissement.isEmpty()) {
            editArrondissement.setError(getString(R.string.error_required));
            valid = false;
        }
        if (quartier.isEmpty()) {
            editQuartier.setError(getString(R.string.error_required));
            valid = false;
        }
        if (!valid) return;

        Localisation localisation = new Localisation(
                (String) spinnerRegion.getSelectedItem(), departement, arrondissement, quartier);

        RetrofitClient.getApiService().createLocalisation(localisation).enqueue(new Callback<Localisation>() {
            @Override
            public void onResponse(@NonNull Call<Localisation> call, @NonNull Response<Localisation> response) {
                if (response.isSuccessful()) {
                    editDepartement.setText("");
                    editArrondissement.setText("");
                    editQuartier.setText("");
                    loadLocalisations();
                } else {
                    Toast.makeText(LocalisationActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Localisation> call, @NonNull Throwable t) {
                Toast.makeText(LocalisationActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDeleteClick(Localisation localisation) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_localisation_message)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    RetrofitClient.getApiService().deleteLocalisation(localisation.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                            if (response.isSuccessful()) {
                                loadLocalisations();
                            } else {
                                // Scenario attendu : 400 "Impossible de supprimer" si des
                                // personnes habitent encore cette localisation.
                                Toast.makeText(LocalisationActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                            Toast.makeText(LocalisationActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
