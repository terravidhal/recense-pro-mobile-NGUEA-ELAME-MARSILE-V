package com.recensepro.mobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.recensepro.mobile.R;
import com.recensepro.mobile.adapter.PersonAdapter;
import com.recensepro.mobile.model.Person;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Ecran d'accueil : liste + recherche des personnes recensees.
 *
 * Une Activity est l'equivalent le plus proche d'une "page" cote web (elle a son propre
 * cycle de vie : onCreate ~ montage du composant, onResume ~ chaque fois qu'on revient sur
 * la page). onCreate() ne s'execute qu'UNE fois a la creation de l'ecran ; onResume()
 * s'execute chaque fois que l'ecran redevient visible (par ex. en revenant du formulaire
 * apres avoir ajoute une personne) — c'est donc dans onResume() qu'on recharge la liste,
 * pas dans onCreate(), sinon la liste resterait perimee apres un ajout.
 */
public class MainActivity extends AppCompatActivity implements PersonAdapter.OnPersonClickListener {

    private PersonAdapter adapter;
    private TextView textEmpty;
    private EditText editSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerPersons);
        textEmpty = findViewById(R.id.textEmpty);
        editSearch = findViewById(R.id.editSearch);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        adapter = new PersonAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, FormActivity.class)));

        findViewById(R.id.buttonLocalisations).setOnClickListener(v ->
                startActivity(new Intent(this, LocalisationActivity.class)));

        findViewById(R.id.buttonStats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));

        editSearch.setOnEditorActionListener((v, actionId, event) -> {
            search(editSearch.getText().toString().trim());
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // On recharge toujours la liste complete en revenant sur cet ecran (ex. apres un
        // ajout/modification/suppression ailleurs), sauf si une recherche est en cours.
        String query = editSearch.getText().toString().trim();
        if (query.isEmpty()) {
            loadAllPersons();
        } else {
            search(query);
        }
    }

    private void loadAllPersons() {
        RetrofitClient.getApiService().getAllPersons().enqueue(new Callback<List<Person>>() {
            @Override
            public void onResponse(@NonNull Call<List<Person>> call, @NonNull Response<List<Person>> response) {
                if (response.isSuccessful()) {
                    showPersons(response.body());
                } else {
                    Toast.makeText(MainActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Person>> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void search(String nom) {
        if (nom.isEmpty()) {
            loadAllPersons();
            return;
        }
        RetrofitClient.getApiService().searchPersonsByNom(nom).enqueue(new Callback<List<Person>>() {
            @Override
            public void onResponse(@NonNull Call<List<Person>> call, @NonNull Response<List<Person>> response) {
                if (response.isSuccessful()) {
                    showPersons(response.body());
                } else {
                    Toast.makeText(MainActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Person>> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showPersons(List<Person> persons) {
        adapter.setPersons(persons);
        textEmpty.setVisibility(persons == null || persons.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onPersonClick(Person person) {
        Intent intent = new Intent(this, DetailActivity.class);
        // putExtra(cle, valeur) : equivalent de router.push('/detail?id=...'), mais les
        // "extras" d'un Intent sont types et transitent en memoire (pas d'URL a parser).
        intent.putExtra(DetailActivity.EXTRA_PERSON_ID, person.getId());
        startActivity(intent);
    }
}
