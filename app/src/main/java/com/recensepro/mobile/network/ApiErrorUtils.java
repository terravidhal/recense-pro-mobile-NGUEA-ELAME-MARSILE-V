package com.recensepro.mobile.network;

import com.google.gson.Gson;
import com.recensepro.mobile.model.ErrorResponse;

import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Quand l'API repond 400/404/409 (cf GlobalExceptionHandler cote TP1), le corps de la
 * reponse contient un JSON structure (message, errors...) au lieu de l'objet attendu.
 * Retrofit place ca dans response.errorBody() : cette classe le decode en ErrorResponse
 * et en extrait un message lisible pour l'utilisateur, un peu comme on lirait
 * `error.response.data.message` apres un appel axios qui a leve une exception.
 */
public final class ApiErrorUtils {

    private ApiErrorUtils() {
    }

    public static String extractMessage(Response<?> response) {
        ResponseBody errorBody = response.errorBody();
        if (errorBody == null) {
            return "Erreur HTTP " + response.code();
        }
        try {
            ErrorResponse error = new Gson().fromJson(errorBody.string(), ErrorResponse.class);
            if (error == null) {
                return "Erreur HTTP " + response.code();
            }
            if (error.getErrors() != null && !error.getErrors().isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, String> entry : error.getErrors().entrySet()) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append("• ").append(entry.getValue());
                }
                return sb.toString();
            }
            return error.getMessage() != null ? error.getMessage() : "Erreur HTTP " + response.code();
        } catch (Exception e) {
            return "Erreur HTTP " + response.code();
        }
    }
}
