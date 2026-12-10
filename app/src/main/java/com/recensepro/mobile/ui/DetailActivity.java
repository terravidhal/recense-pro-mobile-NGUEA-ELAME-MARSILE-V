package com.recensepro.mobile.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Person;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Affiche le detail d'une personne, avec acces a la modification et a la suppression. */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_PERSON_ID = "extra_person_id";

    private TextView textNomPrenom;
    private TextView textInfos;
    private Person currentPerson;
    private long personId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        textNomPrenom = findViewById(R.id.textNomPrenom);
        textInfos = findViewById(R.id.textInfos);

        findViewById(R.id.buttonEdit).setOnClickListener(v -> openEdit());
        findViewById(R.id.buttonDelete).setOnClickListener(v -> confirmDelete());

        personId = getIntent().getLongExtra(EXTRA_PERSON_ID, -1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recharge depuis l'API a chaque retour sur cet ecran (ex: apres une
        // modification dans FormActivity), pour ne jamais afficher des donnees perimees.
        loadPerson(personId);
    }

    private void loadPerson(long id) {
        RetrofitClient.getApiService().getPersonById(id).enqueue(new Callback<Person>() {
            @Override
            public void onResponse(@NonNull Call<Person> call, @NonNull Response<Person> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentPerson = response.body();
                    display(currentPerson);
                } else {
                    Toast.makeText(DetailActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Person> call, @NonNull Throwable t) {
                Toast.makeText(DetailActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void display(Person p) {
        textNomPrenom.setText(p.getNom() + " " + p.getPrenom());

        String situation = p.getSituationMatrimoniale() != null ? p.getSituationMatrimoniale() : "—";
        String profession = p.getProfession() != null ? p.getProfession() : "—";

        StringBuilder sb = new StringBuilder();
        sb.append("CNI : ").append(p.getNumeroCni()).append("\n");
        sb.append("Né(e) le : ").append(p.getDateNaissance());
        if (p.getAge() != null) sb.append(" (").append(p.getAge()).append(" ans)");
        sb.append("\n");
        sb.append("Sexe : ").append(p.getSexe()).append("\n");
        sb.append("Téléphone : ").append(p.getTelephone()).append("\n");
        sb.append("Profession : ").append(profession).append("\n");
        sb.append("Situation matrimoniale : ").append(situation).append("\n");
        sb.append("Nombre d'enfants : ").append(p.getNombreEnfants()).append("\n\n");
        if (p.getLocalisation() != null) {
            sb.append("Localisation : ").append(p.getLocalisation().toString());
        }
        textInfos.setText(sb.toString());
    }

    private void openEdit() {
        Intent intent = new Intent(this, FormActivity.class);
        intent.putExtra(FormActivity.EXTRA_PERSON, currentPerson);
        startActivity(intent);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> delete())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void delete() {
        RetrofitClient.getApiService().deletePerson(currentPerson.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(DetailActivity.this, "Personne supprimée", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(DetailActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Toast.makeText(DetailActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }
}
