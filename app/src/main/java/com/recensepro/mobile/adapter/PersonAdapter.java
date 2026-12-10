package com.recensepro.mobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Person;

import java.util.ArrayList;
import java.util.List;

/**
 * Un RecyclerView.Adapter fait le pont entre une liste de donnees Java (ici List<Person>)
 * et les vues affichees a l'ecran. C'est l'equivalent conceptuel d'un `.map()` qui rend un
 * composant par element d'un tableau (comme on ferait en JSX), sauf qu'Android RECYCLE les
 * vues qui sortent de l'ecran au lieu d'en recreer sans cesse (bien plus econome en
 * memoire sur une tres longue liste) : onCreateViewHolder ne s'appelle donc qu'un petit
 * nombre de fois (une fois par vue visible a l'ecran + quelques unes de marge), tandis
 * qu'onBindViewHolder s'appelle a chaque fois qu'une vue recyclee doit afficher un NOUVEL
 * element de la liste.
 */
public class PersonAdapter extends RecyclerView.Adapter<PersonAdapter.PersonViewHolder> {

    public interface OnPersonClickListener {
        void onPersonClick(Person person);
    }

    private final List<Person> persons = new ArrayList<>();
    private final OnPersonClickListener listener;

    public PersonAdapter(OnPersonClickListener listener) {
        this.listener = listener;
    }

    public void setPersons(List<Person> newPersons) {
        persons.clear();
        if (newPersons != null) {
            persons.addAll(newPersons);
        }
        // notifyDataSetChanged() : methode la plus simple pour dire a RecyclerView "tout a
        // peut-etre change, redessine tout". Moins performant que DiffUtil sur une tres
        // grosse liste, mais largement suffisant pour ce projet.
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PersonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person, parent, false);
        return new PersonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonViewHolder holder, int position) {
        Person person = persons.get(position);
        holder.textNom.setText(person.getNom() + " " + person.getPrenom());
        holder.textCni.setText("CNI " + person.getNumeroCni() + " · " + person.getTelephone());
        if (person.getLocalisation() != null) {
            holder.textLocalisation.setText(person.getLocalisation().toString());
        } else {
            holder.textLocalisation.setText("");
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPersonClick(person);
        });
    }

    @Override
    public int getItemCount() {
        return persons.size();
    }

    static class PersonViewHolder extends RecyclerView.ViewHolder {
        final TextView textNom;
        final TextView textCni;
        final TextView textLocalisation;

        PersonViewHolder(@NonNull View itemView) {
            super(itemView);
            textNom = itemView.findViewById(R.id.textNom);
            textCni = itemView.findViewById(R.id.textCni);
            textLocalisation = itemView.findViewById(R.id.textLocalisation);
        }
    }
}
