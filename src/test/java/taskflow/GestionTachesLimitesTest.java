package taskflow;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestionTachesLimitesTest {

    private GestionTaches gestion;
    private final LocalDate aujourdhui = LocalDate.of(2026, 12, 1);

    @BeforeEach
    void initialiser() {
        gestion = new GestionTaches();
    }

    @ParameterizedTest(name = "échéance {0} : en retard attendu = {1}")
    @CsvSource({
            "-1, true",
            "0, false",
            "1, false"
    })
    @DisplayName("La détection de retard bascule autour de la date du jour")
    void detectionRetardAutourDeLaDateDuJour(int decalageJours, boolean attendu) {
        LocalDate echeance = aujourdhui.plusDays(decalageJours);
        Tache tache = gestion.ajouter("Tâche test", Priorite.NORMALE, echeance);

        boolean resultat = gestion.estEnRetard(tache, aujourdhui);

        assertAll(
                () -> assertNotNull(tache),
                () -> assertEquals(attendu, resultat,
                        "décalage " + decalageJours + " doit donner " + attendu)
        );
    }

    @ParameterizedTest(name = "titre \"{0}\" accepté = {1}")
    @CsvSource({
            "'A', true",
            "'AB', true",
            "'   ', false",
            "':', true"
    })
    @DisplayName("La validation du titre bascule autour de la longueur minimale")
    void validationTitreAutourDeLaLimite(String titre, boolean accepte) {
        Tache tache = gestion.ajouter(titre, Priorite.BASSE, null);

        assertEquals(accepte, tache != null,
                "le titre \"" + titre + "\" doit être accepté=" + accepte);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    @DisplayName("Un titre null, vide ou uniquement blanc est refusé")
    void titreNullVideOuBlancRefuse(String titre) {
        Tache tache = gestion.ajouter(titre, Priorite.BASSE, null);

        assertAll(
                () -> assertNull(tache, "aucune tâche ne doit être créée"),
                () -> assertTrue(gestion.lister().isEmpty())
        );
    }

    @ParameterizedTest(name = "identifiant {0} trouvé = {1}")
    @CsvSource({
            "0, false",
            "1, true",
            "2, false",
            "999, false"
    })
    @DisplayName("La recherche par identifiant respecte les bornes de la liste")
    void rechercheIdentifiantAuxBornes(int id, boolean attenduTrouve) {
        gestion.ajouter("Première", Priorite.NORMALE, null);

        Tache trouvee = gestion.trouver(id);

        assertEquals(attenduTrouve, trouvee != null,
                "l'identifiant " + id + " doit être trouvé=" + attenduTrouve);
    }

    @Test
    @DisplayName("Une échéance au jour même n'est pas considérée en retard")
    void echeanceAuJourMemePasEnRetard() {
        Tache tache = gestion.ajouter("Aujourd'hui", Priorite.ELEVEE, aujourdhui);

        assertFalse(gestion.estEnRetard(tache, aujourdhui));
    }

    @Test
    @DisplayName("Une échéance à J-1 est en retard, à J+1 ne l'est pas")
    void bornesDateRetard() {
        Tache hier = gestion.ajouter("Hier", Priorite.NORMALE, aujourdhui.minusDays(1));
        Tache demain = gestion.ajouter("Demain", Priorite.NORMALE, aujourdhui.plusDays(1));

        assertAll(
                () -> assertTrue(gestion.estEnRetard(hier, aujourdhui)),
                () -> assertFalse(gestion.estEnRetard(demain, aujourdhui))
        );
    }
}
