package com.recensepro.mobile.model;

/** Miroir de la petite reponse JSON de GET /api/v1/persons/region/{region}/count. */
public class RegionCount {
    private String region;
    private long nombrePersonnes;

    public String getRegion() {
        return region;
    }

    public long getNombrePersonnes() {
        return nombrePersonnes;
    }
}
