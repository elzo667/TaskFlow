package taskflow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PrioriteTest {

    @ParameterizedTest(name = "\"{0}\" → {1}")
    @CsvSource({
            "Basse, BASSE",
            "basse, BASSE",
            "BASSE, BASSE",
            "Normale, NORMALE",
            "normale, NORMALE",
            "Élevée, ELEVEE",
            "elevee, ELEVEE",
            "ELEVEE, ELEVEE",
            "1, BASSE",
            "2, NORMALE",
            "3, ELEVEE"
    })
    @DisplayName("depuisTexte reconnaît les libellés, la casse, les accents et les numéros")
    void depuisTexteReconnaitLesFormesValides(String saisie, Priorite attendu) {
        assertEquals(attendu, Priorite.depuisTexte(saisie));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("depuisTexte retourne null pour une saisie null ou vide")
    void depuisTexteRefuseNullEtVide(String saisie) {
        assertNull(Priorite.depuisTexte(saisie));
    }

    @Test
    @DisplayName("depuisTexte retourne null pour une saisie inconnue")
    void depuisTexteRefuseInconnu() {
        assertAll(
                () -> assertNull(Priorite.depuisTexte("Urgente")),
                () -> assertNull(Priorite.depuisTexte("4")),
                () -> assertNull(Priorite.depuisTexte("0"))
        );
    }

    @Test
    @DisplayName("Chaque priorité expose son libellé français")
    void libellesFrancais() {
        assertAll(
                () -> assertEquals("Basse", Priorite.BASSE.getLibelle()),
                () -> assertEquals("Normale", Priorite.NORMALE.getLibelle()),
                () -> assertEquals("Élevée", Priorite.ELEVEE.getLibelle())
        );
    }
}
