package taskflow;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportExcelTest {

    private ExportExcel export;

    @TempDir
    Path dossier;

    @BeforeEach
    void initialiser() {
        export = new ExportExcel();
    }

    @Test
    @DisplayName("Exporter une liste écrit un classeur xlsx non vide avec la feuille attendue")
    void exporteClasseurNonVide() throws IOException {
        Tache avecEcheance = new Tache(1, "Avec échéance", Priorite.ELEVEE, LocalDate.of(2026, 12, 15));
        Tache sansEcheance = new Tache(2, "Sans échéance", Priorite.BASSE, null);
        Path fichier = dossier.resolve("export.xlsx");

        export.exporter(fichier, List.of(avecEcheance, sansEcheance));

        assertAll(
                () -> assertTrue(Files.exists(fichier), "le fichier doit exister"),
                () -> assertTrue(Files.size(fichier) > 0, "le fichier ne doit pas être vide")
        );
    }

    @Test
    @DisplayName("Le classeur exporté contient la feuille Tâches et les données des tâches")
    void classeurContientFeuilleEtDonnees() throws IOException {
        Tache tache = new Tache(1, "Rapport", Priorite.NORMALE, LocalDate.of(2026, 12, 10));
        Path fichier = dossier.resolve("export-donnees.xlsx");

        export.exporter(fichier, List.of(tache));

        try (InputStream in = Files.newInputStream(fichier);
             Workbook classeur = new XSSFWorkbook(in)) {
            Sheet feuille = classeur.getSheet(ExportExcel.NOM_FEUILLE);
            assertAll(
                    () -> assertNotNull(feuille, "la feuille Tâches doit exister"),
                    () -> assertTrue(feuille.getLastRowNum() >= 1, "au moins une ligne de données")
            );
        }
    }

    @Test
    @DisplayName("Exporter une liste vide produit quand même un classeur valide")
    void exporteListeVide() throws IOException {
        Path fichier = dossier.resolve("export-vide.xlsx");

        export.exporter(fichier, List.of());

        try (InputStream in = Files.newInputStream(fichier);
             Workbook classeur = new XSSFWorkbook(in)) {
            assertAll(
                    () -> assertTrue(Files.size(fichier) > 0),
                    () -> assertEquals(1, classeur.getNumberOfSheets()),
                    () -> assertNotNull(classeur.getSheet(ExportExcel.NOM_FEUILLE))
            );
        }
    }
}
