package com.recensepro.mobile.model;

import java.io.Serializable;

/**
 * Miroir du PersonRequestDto / PersonResponseDto. Les enums cote Java (Sexe,
 * SituationMatrimoniale) sont serialises par l'API en simples chaines ("MASCULIN",
 * "CELIBATAIRE"...) : on les recoit donc ici comme des String plutot que de redefinir
 * un enum Java (plus simple pour cette couche mobile, et suffisant pour l'affichage).
 *
 * Implements Serializable : permet de passer un objet Person complet d'une Activity a
 * une autre via Intent.putExtra(...), sans repasser par un appel reseau (ex. de
 * DetailActivity vers FormActivity pour pre-remplir le formulaire de modification).
 */
public class Person implements Serializable {

    private Long id;
    private String numeroCni;
    private String nom;
    private String prenom;
    private String dateNaissance; // format "aaaa-MM-jj", tel que renvoye par l'API (LocalDate -> JSON)
    private Integer age;          // calcule par l'API, present seulement en reponse
    private String sexe;          // "MASCULIN" ou "FEMININ"
    private String telephone;
    private String profession;
    private String situationMatrimoniale; // peut etre null
    private Integer nombreEnfants;
    private Localisation localisation;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroCni() {
        return numeroCni;
    }

    public void setNumeroCni(String numeroCni) {
        this.numeroCni = numeroCni;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(String dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public Integer getAge() {
        return age;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getSituationMatrimoniale() {
        return situationMatrimoniale;
    }

    public void setSituationMatrimoniale(String situationMatrimoniale) {
        this.situationMatrimoniale = situationMatrimoniale;
    }

    public Integer getNombreEnfants() {
        return nombreEnfants;
    }

    public void setNombreEnfants(Integer nombreEnfants) {
        this.nombreEnfants = nombreEnfants;
    }

    public Localisation getLocalisation() {
        return localisation;
    }

    public void setLocalisation(Localisation localisation) {
        this.localisation = localisation;
    }
}
