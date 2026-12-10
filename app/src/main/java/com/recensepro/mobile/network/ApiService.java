package com.recensepro.mobile.network;

import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.Person;
import com.recensepro.mobile.model.RegionCount;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Decrit l'API en declarant juste des methodes Java annotees : Retrofit ecrit lui-meme le
 * code qui fabrique la requete HTTP correspondante. Comparable a un client genere
 * automatiquement depuis une spec OpenAPI (exactement celle qu'on a exposee cote TP1 avec
 * springdoc !) plutot qu'a des appels fetch/axios ecrits a la main.
 *
 * Call<T> : represente un appel HTTP "pas encore lance". On l'execute de facon
 * asynchrone avec .enqueue(...) (jamais .execute() qui est bloquant) pour ne jamais geler
 * le thread principal (l'UI thread) — cf RetrofitClient pour le detail.
 */
public interface ApiService {

    // ---- Persons ----

    @POST("api/v1/persons")
    Call<Person> recenser(@Body Person person);

    @GET("api/v1/persons")
    Call<List<Person>> getAllPersons();

    @GET("api/v1/persons/{id}")
    Call<Person> getPersonById(@Path("id") long id);

    @GET("api/v1/persons/search")
    Call<List<Person>> searchPersonsByNom(@Query("nom") String nom);

    @GET("api/v1/persons/region/{region}/count")
    Call<RegionCount> countByRegion(@Path("region") String region);

    @PUT("api/v1/persons/{id}")
    Call<Person> updatePerson(@Path("id") long id, @Body Person person);

    @DELETE("api/v1/persons/{id}")
    Call<Void> deletePerson(@Path("id") long id);

    // ---- Localisations ----

    @POST("api/v1/localisations")
    Call<Localisation> createLocalisation(@Body Localisation localisation);

    @GET("api/v1/localisations")
    Call<List<Localisation>> getAllLocalisations();

    @DELETE("api/v1/localisations/{id}")
    Call<Void> deleteLocalisation(@Path("id") long id);
}
