package com.recensepro.mobile.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Constants;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.Person;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Formulaire de recensement : cree une nouvelle personne, ou modifie une personne
 * existante si EXTRA_PERSON (passe par DetailActivity) est present dans l'Intent.
 *
 * Travail personnel : chaque champ invalide affiche son erreur directement sous le champ
 * concerne via EditText.setError(...), plutot qu'une boite de dialogue generique qui
 * regrouperait tous les messages — plus proche de ce qu'on ferait avec react-hook-form
 * (erreur par champ) que d'un simple alert().
 */
public class FormActivity extends AppCompatActivity {

    public static final String EXTRA_PERSON = "extra_person";

    private EditText editCni, editNom, editPrenom, editTelephone, editProfession, editNombreEnfants;
    private EditText editDepartement, editArrondissement, editQuartier;
    private Button buttonDate;
    private RadioButton radioMasculin;
    private Spinner spinnerSituation, spinnerRegion;

    private String selectedDate; // format aaaa-MM-jj attendu par l'API
    private Person editingPerson; // null si on cree une nouvelle personne

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        bindViews();
        setupSpinners();
        setupDatePicker();

        editingPerson = (Person) getIntent().getSerializableExtra(EXTRA_PERSON);
        if (editingPerson != null) {
            ((TextView) findViewById(R.id.textTitle)).setText(R.string.title_form_edit);
            prefill(editingPerson);
        }

        findViewById(R.id.buttonSave).setOnClickListener(v -> onSaveClicked());
    }

    private void bindViews() {
        editCni = findViewById(R.id.editCni);
        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editTelephone = findViewById(R.id.editTelephone);
        editProfession = findViewById(R.id.editProfession);
        editNombreEnfants = findViewById(R.id.editNombreEnfants);
        editDepartement = findViewById(R.id.editDepartement);
        editArrondissement = findViewById(R.id.editArrondissement);
        editQuartier = findViewById(R.id.editQuartier);
        buttonDate = findViewById(R.id.buttonDate);
        radioMasculin = findViewById(R.id.radioMasculin);
        spinnerSituation = findViewById(R.id.spinnerSituation);
        spinnerRegion = findViewById(R.id.spinnerRegion);
    }

    private void setupSpinners() {
        spinnerSituation.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Constants.SITUATIONS));
        spinnerRegion.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Constants.REGIONS));
    }

    private void setupDatePicker() {
        buttonDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(this, (picker, year, month, dayOfMonth) -> {
                selectedDate = String.format(Locale.FRANCE, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                buttonDate.setText(selectedDate);
            }, calendar.get(Calendar.YEAR) - 25, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                    .show();
        });
    }

    private void prefill(Person p) {
        editCni.setText(p.getNumeroCni());
        editNom.setText(p.getNom());
        editPrenom.setText(p.getPrenom());
        editTelephone.setText(p.getTelephone());
        editProfession.setText(p.getProfession());
        editNombreEnfants.setText(String.valueOf(p.getNombreEnfants()));
        selectedDate = p.getDateNaissance();
        buttonDate.setText(selectedDate);
        radioMasculin.setChecked("MASCULIN".equals(p.getSexe()));
        ((RadioButton) findViewById(R.id.radioFeminin)).setChecked("FEMININ".equals(p.getSexe()));
        if (p.getSituationMatrimoniale() != null) {
            int index = indexOf(Constants.SITUATIONS, p.getSituationMatrimoniale());
            if (index >= 0) spinnerSituation.setSelection(index);
        }
        if (p.getLocalisation() != null) {
            int index = indexOf(Constants.REGIONS, p.getLocalisation().getRegion());
            if (index >= 0) spinnerRegion.setSelection(index);
            editDepartement.setText(p.getLocalisation().getDepartement());
            editArrondissement.setText(p.getLocalisation().getArrondissement());
            editQuartier.setText(p.getLocalisation().getQuartier());
        }
    }

    private int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equalsIgnoreCase(value)) return i;
        }
        return -1;
    }

    /** Validation champ par champ, cote client, EN COMPLEMENT de celle (faite cote serveur) du TP1. */
    private boolean validate() {
        boolean valid = true;

        if (editCni.getText().toString().trim().isEmpty()) {
            editCni.setError(getString(R.string.error_required));
            valid = false;
        }
        if (editNom.getText().toString().trim().isEmpty()) {
            editNom.setError(getString(R.string.error_required));
            valid = false;
        }
        if (editPrenom.getText().toString().trim().isEmpty()) {
            editPrenom.setError(getString(R.string.error_required));
            valid = false;
        }
        String telephone = editTelephone.getText().toString().trim();
        if (!telephone.matches("^6\\d{8}$")) {
            editTelephone.setError(getString(R.string.error_telephone));
            valid = false;
        }
        if (selectedDate == null || selectedDate.isEmpty()) {
            Toast.makeText(this, R.string.error_required, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (editDepartement.getText().toString().trim().isEmpty()) {
            editDepartement.setError(getString(R.string.error_required));
            valid = false;
        }
        if (editArrondissement.getText().toString().trim().isEmpty()) {
            editArrondissement.setError(getString(R.string.error_required));
            valid = false;
        }
        if (editQuartier.getText().toString().trim().isEmpty()) {
            editQuartier.setError(getString(R.string.error_required));
            valid = false;
        }
        return valid;
    }

    private void onSaveClicked() {
        if (!validate()) {
            return;
        }

        Localisation localisation = new Localisation(
                (String) spinnerRegion.getSelectedItem(),
                editDepartement.getText().toString().trim(),
                editArrondissement.getText().toString().trim(),
                editQuartier.getText().toString().trim());

        Person person = new Person();
        person.setNumeroCni(editCni.getText().toString().trim());
        person.setNom(editNom.getText().toString().trim());
        person.setPrenom(editPrenom.getText().toString().trim());
        person.setDateNaissance(selectedDate);
        person.setSexe(radioMasculin.isChecked() ? "MASCULIN" : "FEMININ");
        person.setTelephone(editTelephone.getText().toString().trim());
        String profession = editProfession.getText().toString().trim();
        person.setProfession(profession.isEmpty() ? null : profession);
        person.setSituationMatrimoniale((String) spinnerSituation.getSelectedItem());
        person.setNombreEnfants(parseIntOrZero(editNombreEnfants.getText().toString()));
        person.setLocalisation(localisation);

        if (editingPerson != null) {
            update(editingPerson.getId(), person);
        } else {
            create(person);
        }
    }

    private int parseIntOrZero(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void create(Person person) {
        RetrofitClient.getApiService().recenser(person).enqueue(new Callback<Person>() {
            @Override
            public void onResponse(@NonNull Call<Person> call, @NonNull Response<Person> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FormActivity.this, "Personne recensée avec succès", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(FormActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Person> call, @NonNull Throwable t) {
                Toast.makeText(FormActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void update(long id, Person person) {
        RetrofitClient.getApiService().updatePerson(id, person).enqueue(new Callback<Person>() {
            @Override
            public void onResponse(@NonNull Call<Person> call, @NonNull Response<Person> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FormActivity.this, "Personne modifiée avec succès", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(FormActivity.this, ApiErrorUtils.extractMessage(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Person> call, @NonNull Throwable t) {
                Toast.makeText(FormActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }
}
