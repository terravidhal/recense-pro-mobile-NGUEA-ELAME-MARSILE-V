package com.recensepro.mobile.model;

/** Petites listes fixes utilisees dans les Spinners des formulaires. */
public final class Constants {

    private Constants() {
    }

    public static final String[] REGIONS = {
            "Adamaoua", "Centre", "Est", "Extrême-Nord", "Littoral",
            "Nord", "Nord-Ouest", "Ouest", "Sud", "Sud-Ouest"
    };

    // Doit correspondre exactement aux valeurs de l'enum SituationMatrimoniale cote API.
    public static final String[] SITUATIONS = {
            "CELIBATAIRE", "MARIE", "DIVORCE", "VEUF"
    };
}
