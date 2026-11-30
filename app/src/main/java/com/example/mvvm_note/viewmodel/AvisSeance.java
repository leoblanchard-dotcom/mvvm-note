package com.example.mvvm_note.viewmodel;

import com.example.mvvm_note.data.model.AirPollution;
import com.example.mvvm_note.data.model.Weather;

// Décision de maintien des séances, à partir des deux critères
// définis par l'association : la qualité de l'air et la température.
//
// Les méthodes de calcul prennent des valeurs simples (int aqi,
// double température) et ne dépendent d'aucun composant Android :
// elles peuvent être testées par un test unitaire JVM, sans
// lancer l'application ni un émulateur.
public final class AvisSeance {

    public static final String MAINTENUE = "Maintenue";
    public static final String ANNULEE = "Annulée";

    // Températures minimales de maintien, par type de séance
    public static final double TEMP_MIN_TERRE = 5.0;   // °C
    public static final double TEMP_MIN_EAU = 10.0;    // °C

    private AvisSeance() {
        // classe utilitaire : pas d'instance
    }

    // Libellé français de l'indice OpenWeather (1 à 5)
    public static String libelleIndiceAir(int aqi) {
        switch (aqi) {
            case 1: return "Bon";
            case 2: return "Correct";
            case 3: return "Modéré";
            case 4: return "Médiocre";
            case 5: return "Très mauvais";
            default: return "Indice inconnu";
        }
    }

    // L'air est acceptable si l'indice est "Bon" (1) ou "Correct" (2)
    public static boolean airBonOuCorrect(int aqi) {
        return aqi == 1 || aqi == 2;
    }

    // Séance sur terre : air Bon ou Correct, et au moins 5 °C
    public static String avisTerre(int aqi, double temperature) {
        return (airBonOuCorrect(aqi) && temperature >= TEMP_MIN_TERRE)
                ? MAINTENUE : ANNULEE;
    }

    // Séance sur eau : air Bon ou Correct, et au moins 10 °C
    public static String avisEau(int aqi, double temperature) {
        return (airBonOuCorrect(aqi) && temperature >= TEMP_MIN_EAU)
                ? MAINTENUE : ANNULEE;
    }

    // Extraire l'indice aqi d'une réponse de l'API ; -1 si indisponible
    public static int extraireAqi(AirPollution air) {
        if (air == null || air.getMesure() == null
                || air.getMesure().getIndice() == null) {
            return -1;
        }
        return air.getMesure().getIndice().getAqi();
    }

    // Extraire la température d'une réponse de l'API ; -999 si indisponible
    public static double extraireTemperature(Weather meteo) {
        if (meteo == null || meteo.getMain() == null) {
            return -999;
        }
        return meteo.getMain().getTemperature();
    }
}
