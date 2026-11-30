package com.example.mvvm_note.viewmodel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.mvvm_note.data.model.AirPollution;

import org.junit.Test;

// Test unitaire JVM pur : le calcul de l'avis s'exécute sans
// lancer l'application (aucun composant Android nécessaire).
// Lancement : ./gradlew testDebugUnitTest
public class AvisSeanceTest {

    // --- Air "Bon ou Correct" ---

    @Test
    public void airBon_estAcceptable() {
        assertTrue(AvisSeance.airBonOuCorrect(1));
    }

    @Test
    public void airCorrect_estAcceptable() {
        assertTrue(AvisSeance.airBonOuCorrect(2));
    }

    @Test
    public void airModere_nEstPasAcceptable() {
        assertFalse(AvisSeance.airBonOuCorrect(3));
    }

    @Test
    public void airTresMauvais_nEstPasAcceptable() {
        assertFalse(AvisSeance.airBonOuCorrect(5));
    }

    // --- Séance sur terre (air Bon/Correct et >= 5 °C) ---

    @Test
    public void terre_maintenueSiAirCorrectEt10Degres() {
        assertEquals(AvisSeance.MAINTENUE,
                AvisSeance.avisTerre(2, 10.0));
    }

    @Test
    public void terre_maintenueA5DegresExactement() {
        assertEquals(AvisSeance.MAINTENUE,
                AvisSeance.avisTerre(1, 5.0));
    }

    @Test
    public void terre_annuleeSiTropFroid() {
        assertEquals(AvisSeance.ANNULEE,
                AvisSeance.avisTerre(1, 4.9));
    }

    @Test
    public void terre_annuleeSiAirModere() {
        assertEquals(AvisSeance.ANNULEE,
                AvisSeance.avisTerre(3, 20.0));
    }

    // --- Séance sur eau (air Bon/Correct et >= 10 °C) ---

    @Test
    public void eau_maintenueSiAirBonEt10DegresExactement() {
        assertEquals(AvisSeance.MAINTENUE,
                AvisSeance.avisEau(1, 10.0));
    }

    @Test
    public void eau_annuleeEntre5Et10Degres() {
        // 7 °C : suffisant pour la terre, pas pour l'eau
        assertEquals(AvisSeance.ANNULEE,
                AvisSeance.avisEau(1, 7.0));
    }

    @Test
    public void eau_annuleeSiAirMediocre() {
        assertEquals(AvisSeance.ANNULEE,
                AvisSeance.avisEau(4, 22.0));
    }

    // --- Libellés français de l'indice ---

    @Test
    public void libellesIndiceAir_enFrancais() {
        assertEquals("Bon", AvisSeance.libelleIndiceAir(1));
        assertEquals("Correct", AvisSeance.libelleIndiceAir(2));
        assertEquals("Modéré", AvisSeance.libelleIndiceAir(3));
        assertEquals("Médiocre", AvisSeance.libelleIndiceAir(4));
        assertEquals("Très mauvais", AvisSeance.libelleIndiceAir(5));
        assertEquals("Indice inconnu", AvisSeance.libelleIndiceAir(7));
    }

    // --- Extraction des données de l'API ---

    @Test
    public void extraireAqi_renvoieMoinsUnSiDonneeAbsente() {
        assertEquals(-1, AvisSeance.extraireAqi(null));
        assertEquals(-1, AvisSeance.extraireAqi(new AirPollution()));
    }
}
