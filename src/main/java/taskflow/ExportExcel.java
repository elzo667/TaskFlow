package taskflow;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Export des tâches dans un classeur Excel (.xlsx) : une ligne d'en-tête, puis une ligne par tâche. */
public class ExportExcel {
    public static final String NOM_FEUILLE = "Tâches";
    private static final String[] ENTETES = {"Identifiant", "Titre", "Priorité", "Échéance", "Statut"};
    private static final int COL_ID = 0;
    private static final int COL_TITRE = 1;
    private static final int COL_PRIORITE = 2;
    private static final int COL_ECHEANCE = 3;
    private static final int COL_STATUT = 4;
    private static final int LARGEUR_TITRE = 50 * 256; // en 1/256 de caractère
    private static final int LARGEUR_COLONNE = 14 * 256;

    /**
     * Écrit les tâches dans le fichier. Le classeur est entièrement construit en mémoire avant
     * l'ouverture du fichier : en cas d'échec d'ouverture, aucun fichier n'est créé ni modifié.
     */
    public void exporter(Path fichier, List<Tache> taches) throws IOException {
        try (Workbook classeur = new XSSFWorkbook()) {
            Sheet feuille = classeur.createSheet(NOM_FEUILLE);
            ecrireEntete(feuille);
            int numeroLigne = 1;
            for (Tache tache : taches) {
                ecrireTache(feuille.createRow(numeroLigne++), tache);
            }
            for (int colonne = 0; colonne < ENTETES.length; colonne++) {
                feuille.setColumnWidth(colonne, colonne == COL_TITRE ? LARGEUR_TITRE : LARGEUR_COLONNE);
            }
            try (OutputStream sortie = Files.newOutputStream(fichier)) {
                classeur.write(sortie);
            }
        }
    }

    private void ecrireEntete(Sheet feuille) {
        Row entete = feuille.createRow(0);
        for (int colonne = 0; colonne < ENTETES.length; colonne++) {
            entete.createCell(colonne).setCellValue(ENTETES[colonne]);
        }
    }

    private void ecrireTache(Row ligne, Tache tache) {
        ligne.createCell(COL_ID).setCellValue(tache.getId());
        ligne.createCell(COL_TITRE).setCellValue(tache.getTitre());
        ligne.createCell(COL_PRIORITE).setCellValue(tache.getPriorite().getLibelle());
        if (tache.getEcheance() != null) {
            ligne.createCell(COL_ECHEANCE).setCellValue(tache.getEcheance().toString());
        }
        ligne.createCell(COL_STATUT).setCellValue(tache.getStatut().getLibelle());
    }
}
