package com.recensepro.mobile.model;

import java.io.Serializable;

/**
 * Miroir Java du LocalisationRequestDto / LocalisationResponseDto cote API.
 * Gson lit le JSON recu et remplit automatiquement ces champs en se basant sur leur NOM
 * (pas besoin d'annotation particuliere si les noms correspondent) : c'est l'equivalent
 * d'un JSON.parse() mais type, comme le ferait un schema Zod cote Express/Next.
 *
 * id est null quand on ENVOIE une localisation (creation), et rempli quand on la RECOIT
 * (reponse de l'API) — exactement comme un objet qui n'a pas encore d'_id Mongo avant
 * insertion.
 */
public class Localisation implements Serializable {

    private Long id;
    private String region;
    private String departement;
    private String arrondissement;
    private String quartier;

    public Localisation() {
    }

    public Localisation(String region, String departement, String arrondissement, String quartier) {
        this.region = region;
        this.departement = departement;
        this.arrondissement = arrondissement;
        this.quartier = quartier;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getArrondissement() {
        return arrondissement;
    }

    public void setArrondissement(String arrondissement) {
        this.arrondissement = arrondissement;
    }

    public String getQuartier() {
        return quartier;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    @Override
    public String toString() {
        return quartier + ", " + arrondissement + ", " + departement + " (" + region + ")";
    }
}
