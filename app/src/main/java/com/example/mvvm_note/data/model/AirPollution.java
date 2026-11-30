package com.example.mvvm_note.data.model;

import com.squareup.moshi.Json;

import java.util.List;

// Réponse de https://api.openweathermap.org/data/2.5/air_pollution
public class AirPollution {

    @Json(name = "list")
    private List<Mesure> mesures;

    // La liste ne contient qu'une seule mesure pour l'appel "actuel"
    public Mesure getMesure() {
        return (mesures == null || mesures.isEmpty()) ? null : mesures.get(0);
    }

    // Une mesure = un indice global + les concentrations de polluants
    public static class Mesure {

        @Json(name = "main")
        private Indice indice;

        @Json(name = "components")
        private Composants composants;

        public Indice getIndice() { return indice; }
        public Composants getComposants() { return composants; }
    }

    public static class Indice {

        @Json(name = "aqi")
        private int aqi;   // 1 = Bon ... 5 = Très mauvais

        public int getAqi() { return aqi; }
    }

    public static class Composants {

        @Json(name = "pm2_5")
        private double pm25;   // µg/m³

        public double getPm25() { return pm25; }
    }
}
