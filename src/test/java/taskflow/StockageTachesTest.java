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
}
