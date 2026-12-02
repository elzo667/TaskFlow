package taskflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockageTachesTest {

    private StockageTaches stockage;

    @TempDir
    Path dossier;

    @BeforeEach
    void initialiser() {
        stockage = new StockageTaches();
    }

    @Test
    @DisplayName("Un en-tête manquant lève une StockageTaches.FormatInvalideException")
    void enteteManquantLeveException() throws IOException {
        Path fichier = dossier.resolve("sans-entete.txt");
        Files.write(fichier, List.of("1\tTitre\tNORMALE\t\tA_FAIRE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertTrue(exception.getMessage().contains("en-tête"),
                "le message doit mentionner l'en-tête");
    }

    @Test
    @DisplayName("Un identifiant non numérique lève une StockageTaches.FormatInvalideException")
    void identifiantNonNumeriqueLeveException() throws IOException {
        Path fichier = dossier.resolve("id-invalide.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "abc\tTitre\tNORMALE\t\tA_FAIRE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertAll(
                () -> assertTrue(exception.getMessage().contains("identifiant")),
                () -> assertTrue(exception.getMessage().contains("ligne 2"))
        );
    }

    @Test
    @DisplayName("Un titre vide lève une StockageTaches.FormatInvalideException")
    void titreVideLeveException() throws IOException {
        Path fichier = dossier.resolve("titre-vide.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\t   \tNORMALE\t\tA_FAIRE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertTrue(exception.getMessage().contains("titre vide"));
    }

    @Test
    @DisplayName("Une date invalide lève une StockageTaches.FormatInvalideException")
    void dateInvalideLeveException() throws IOException {
        Path fichier = dossier.resolve("date-invalide.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\tTitre\tNORMALE\t2026-02-30\tA_FAIRE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertTrue(exception.getMessage().contains("échéance invalide"));
    }

    @Test
    @DisplayName("Un identifiant en double lève une StockageTaches.FormatInvalideException")
    void identifiantEnDoubleLeveException() throws IOException {
        Path fichier = dossier.resolve("id-double.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\tPremière\tNORMALE\t\tA_FAIRE",
                "1\tDeuxième\tNORMALE\t\tA_FAIRE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertTrue(exception.getMessage().contains("double"));
    }

    @Test
    @DisplayName("Un nombre de champs incorrect lève une StockageTaches.FormatInvalideException")
    void nombreChampsIncorrectLeveException() throws IOException {
        Path fichier = dossier.resolve("champs.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\tTitre\tNORMALE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertTrue(exception.getMessage().contains("5 champs attendus"));
    }

    @Test
    @DisplayName("Une priorité inconnue lève une StockageTaches.FormatInvalideException")
    void prioriteInconnueLeveException() throws IOException {
        Path fichier = dossier.resolve("priorite.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\tTitre\tURGENTE\t\tA_FAIRE"), StandardCharsets.UTF_8);

        StockageTaches.FormatInvalideException exception = assertThrows(
                StockageTaches.FormatInvalideException.class,
                () -> stockage.charger(fichier));

        assertTrue(exception.getMessage().contains("priorité invalide"));
    }

    @Test
    @DisplayName("Un fichier inexistant lève une IOException")
    void fichierInexistantLeveIOException() {
        Path fichier = dossier.resolve("absent.txt");

        assertThrows(IOException.class, () -> stockage.charger(fichier));
    }

    @Test
    @DisplayName("Un fichier valide se recharge avec ses tâches et leurs champs")
    void fichierValideSeRecharge() throws IOException, StockageTaches.FormatInvalideException {
        Path fichier = dossier.resolve("valide.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\tPremière\tNORMALE\t2026-12-01\tA_FAIRE",
                "2\tDeuxième\tELEVEE\t\tTERMINEE"), StandardCharsets.UTF_8);

        List<Tache> taches = stockage.charger(fichier);

        assertAll(
                () -> assertEquals(2, taches.size()),
                () -> assertEquals("Première", taches.get(0).getTitre()),
                () -> assertEquals(LocalDate.of(2026, 12, 1), taches.get(0).getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, taches.get(0).getStatut()),
                () -> assertNull(taches.get(1).getEcheance()),
                () -> assertEquals(Statut.TERMINEE, taches.get(1).getStatut()),
                () -> assertNotNull(stockage)
        );
    }

    @Test
    @DisplayName("Une liste sauvegardée puis rechargée est identique champ par champ")
    void sauvegardePuisRechargementEstIdentique() throws IOException, StockageTaches.FormatInvalideException {
        Tache avecEcheance = new Tache(1, "Avec échéance", Priorite.ELEVEE, LocalDate.of(2026, 12, 15));
        Tache sansEcheance = new Tache(2, "Sans échéance", Priorite.BASSE, null);
        Tache terminee = new Tache(3, "Terminée", Priorite.NORMALE, LocalDate.of(2026, 11, 30));
        terminee.setStatut(Statut.TERMINEE);
        List<Tache> originales = List.of(avecEcheance, sansEcheance, terminee);

        Path fichier = dossier.resolve("aller-retour.txt");
        stockage.sauvegarder(fichier, originales);
        List<Tache> rechargees = stockage.charger(fichier);

        assertAll(
                () -> assertEquals(originales.size(), rechargees.size()),
                () -> assertEquals(originales.get(0).getId(), rechargees.get(0).getId()),
                () -> assertEquals(originales.get(0).getTitre(), rechargees.get(0).getTitre()),
                () -> assertEquals(originales.get(0).getPriorite(), rechargees.get(0).getPriorite()),
                () -> assertEquals(originales.get(0).getEcheance(), rechargees.get(0).getEcheance()),
                () -> assertEquals(originales.get(0).getStatut(), rechargees.get(0).getStatut()),
                () -> assertEquals(originales.get(1).getId(), rechargees.get(1).getId()),
                () -> assertEquals(originales.get(1).getTitre(), rechargees.get(1).getTitre()),
                () -> assertEquals(originales.get(1).getPriorite(), rechargees.get(1).getPriorite()),
                () -> assertNull(rechargees.get(1).getEcheance()),
                () -> assertEquals(originales.get(1).getStatut(), rechargees.get(1).getStatut()),
                () -> assertEquals(originales.get(2).getId(), rechargees.get(2).getId()),
                () -> assertEquals(originales.get(2).getTitre(), rechargees.get(2).getTitre()),
                () -> assertEquals(originales.get(2).getPriorite(), rechargees.get(2).getPriorite()),
                () -> assertEquals(originales.get(2).getEcheance(), rechargees.get(2).getEcheance()),
                () -> assertEquals(Statut.TERMINEE, rechargees.get(2).getStatut())
        );
    }

    @Test
    @DisplayName("Un fichier de données de la version 1.0.0 se recharge sans perte")
    void fichierV100SeRechargeSansPerte() throws IOException, StockageTaches.FormatInvalideException {
        Path fichier = dossier.resolve("v1.0.0.txt");
        Files.write(fichier, List.of(
                "TASKFLOW-V1",
                "1\tPremière tâche\tNORMALE\t2026-01-10\tA_FAIRE",
                "2\tDeuxième tâche\tELEVEE\t\tTERMINEE"), StandardCharsets.UTF_8);

        List<Tache> taches = stockage.charger(fichier);

        assertAll(
                () -> assertEquals(2, taches.size()),
                () -> assertEquals(1, taches.get(0).getId()),
                () -> assertEquals("Première tâche", taches.get(0).getTitre()),
                () -> assertEquals(Priorite.NORMALE, taches.get(0).getPriorite()),
                () -> assertEquals(LocalDate.of(2026, 1, 10), taches.get(0).getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, taches.get(0).getStatut()),
                () -> assertEquals(2, taches.get(1).getId()),
                () -> assertNull(taches.get(1).getEcheance()),
                () -> assertEquals(Statut.TERMINEE, taches.get(1).getStatut())
        );
    }
}
