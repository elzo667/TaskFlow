package taskflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Interface console de TaskFlow (menu, saisies et affichages). */
public class ConsoleTaskFlow {
    private static final Logger LOG = LoggerFactory.getLogger(ConsoleTaskFlow.class);
    private final AppConfig config;
    private final Path fichierDonnees;
    private static final String CHOIX_AJOUTER = "1";
    private static final String CHOIX_AFFICHER = "2";
    private static final String CHOIX_TERMINER = "3";
    private static final String CHOIX_PRIORITE = "4";
    private static final String CHOIX_ECHEANCE = "5";
    private static final String CHOIX_SAUVEGARDER = "6";
    private static final String CHOIX_A_FAIRE = "7";
    private static final String CHOIX_RECHERCHER = "8";
    private static final String CHOIX_EXPORTER = "9";
    private static final String CHOIX_RESUME = "10";
    private static final String CHOIX_QUITTER = "0";
    private static final String FICHIER_EXPORT_PAR_DEFAUT = "export-taches.xlsx";
    private static final String EXTENSION_EXCEL = ".xlsx";
    private static final String CHOIX_DEFINIR_ECHEANCE = "1";
    private static final String CHOIX_RETIRER_ECHEANCE = "2";
    private static final String CHOIX_ANNULER_ECHEANCE = "0";

    private final StockageTaches stockage = new StockageTaches();
    private final SaisieConsole entree = new SaisieConsole();
    private final AffichageConsole affichage = new AffichageConsole();
    private final GestionTaches gestion = new GestionTaches();
    private final ExportExcel export = new ExportExcel();

    public ConsoleTaskFlow(AppConfig config) {
        this.config = config;
        this.fichierDonnees = Paths.get(config.donnees());
    }

    public void demarrer() {
        System.out.println("TASKFLOW — Gestion des tâches");
        LOG.info("Démarrage de TaskFlow");
        System.out.println();
        if (!chargerAuDemarrage()) {
            return;
        }

        boolean continuer = true;
        while (continuer) {
            affichage.afficherMenu();
            String choix = entree.lire("Votre choix : ");
            switch (choix) {
                case CHOIX_AJOUTER: ajouterTache(); break;
                case CHOIX_AFFICHER: afficherTaches(); break;
                case CHOIX_TERMINER: terminerTache(); break;
                case CHOIX_PRIORITE: modifierPriorite(); break;
                case CHOIX_ECHEANCE: gererEcheance(); break;
                case CHOIX_SAUVEGARDER: sauvegarder(); break;
                case CHOIX_A_FAIRE: afficherTachesAFaire(); break;
                case CHOIX_RECHERCHER: rechercherParTitre(); break;
                case CHOIX_EXPORTER: exporterExcel(); break;
                case CHOIX_RESUME: envoyerResume(); break;
                case CHOIX_QUITTER:
                    System.out.println("\nFermeture de TaskFlow. À bientôt.");
                    LOG.info("Arrêt de TaskFlow");
                    continuer = false;
                    break;
                default:
                    System.out.println("\nChoix invalide. Veuillez entrer un nombre du menu.");
                    LOG.warn("Saisie invalide refusée : choix du menu");
            }
        }
    }

    private boolean chargerAuDemarrage() {
        if (!Files.exists(fichierDonnees)) {
            System.out.println("Aucun fichier de données trouvé.");
            System.out.println("L'application démarre avec une liste vide.");
            return true;
        }
        try {
            List<Tache> chargees = stockage.charger(fichierDonnees);
            gestion.charger(chargees);
            System.out.println(chargees.size() + " tâche(s) chargée(s) depuis " + fichierDonnees + ".");
            return true;
        } catch (StockageTaches.FormatInvalideException | IOException e) {
            LOG.error("Fichier de données illisible", e);
            System.out.println("Le fichier " + fichierDonnees + " est illisible ou mal formé.");
            System.out.println("Détail : " + e.getMessage());
            System.out.println("Le fichier n'a pas été modifié. Corrigez-le ou supprimez-le, puis relancez TaskFlow.");
            return false;
        }
    }

    private void exporterExcel() {
        System.out.println("\nEXPORTER LES TÂCHES VERS EXCEL\n");
        String nom = entree.lire("Nom du fichier (Entrée pour " + FICHIER_EXPORT_PAR_DEFAUT + ") : ").trim();
        if (entree.estTerminee()) {
            return;
        }
        if (nom.isEmpty()) {
            nom = FICHIER_EXPORT_PAR_DEFAUT;
        } else if (!nom.toLowerCase(Locale.ROOT).endsWith(EXTENSION_EXCEL)) {
            nom = nom + EXTENSION_EXCEL;
        }
        Path dossierExports = Paths.get(config.exports());
        try {
            Files.createDirectories(dossierExports);
        } catch (IOException e) {
            LOG.error("Impossible de créer le dossier des exports", e);
            System.out.println("\nÉchec de l'export : impossible de créer le dossier " + config.exports() + ".");
            return;
        }
        Path fichier = dossierExports.resolve(nom);
        List<Tache> taches = gestion.lister();
        try {
            export.exporter(fichier, taches);
        } catch (IOException | InvalidPathException e) {
            LOG.error("Échec de l'export Excel", e);
            System.out.println("\nÉchec de l'export : impossible d'écrire le fichier " + nom + ".");
            System.out.println("Vérifiez que le dossier existe et que le fichier n'est pas ouvert dans Excel.");
            System.out.println("Aucune tâche n'a été exportée.");
            return;
        }
        LOG.info("Export Excel réussi ({} tâches)", taches.size());
        if (taches.isEmpty()) {
            System.out.println("\nAucune tâche à exporter : le classeur " + nom + " ne contient que la ligne d'en-tête.");
        } else {
            System.out.println("\nExport réussi : " + taches.size() + " tâche(s) exportée(s) dans " + nom + ".");
        }
    }

    private void sauvegarder() {
        try {
            stockage.sauvegarder(fichierDonnees, gestion.lister());
            System.out.println("\nSauvegarde réussie : " + gestion.lister().size()
                    + " tâche(s) enregistrée(s) dans " + fichierDonnees + ".");
        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde", e);
            System.out.println("\nÉchec de la sauvegarde : impossible d'écrire dans " + fichierDonnees + ".");
            System.out.println("Cause possible : fichier en lecture seule ou dossier protégé.");
            System.out.println("Vos données n'ont pas été enregistrées.");
        }
    }


    private void ajouterTache() {
        System.out.println("\nAJOUTER UNE TÂCHE\n");
        String titre = entree.lireTitre();
        if (titre == null) {
            annulerAjout();
            return;
        }

        Priorite priorite = entree.lirePriorite();
        if (priorite == null) {
            annulerAjout();
            return;
        }

        LocalDate echeance = entree.lireEcheance();
        if (entree.estTerminee()) {
            annulerAjout();
            return;
        }

        Tache tache = gestion.ajouter(titre, priorite, echeance);
        System.out.println("\nTâche ajoutée avec succès.\n");
        affichage.afficherDetail(tache);
    }

    private void annulerAjout() {
        System.out.println("\nAjout annulé. Aucune tâche n'a été ajoutée.");
    }

    /** Affiche un message et retourne true si aucune tâche n'existe. */
    private boolean signalerListeVide() {
        if (gestion.lister().isEmpty()) {
            System.out.println("\nAucune tâche à afficher.");
            return true;
        }
        return false;
    }

    private void afficherTaches() {
        if (signalerListeVide()) {
            return;
        }
        System.out.println("\nLISTE DES TÂCHES\n");
        affichage.afficherTableau(gestion.lister());
        System.out.println("\nNombre de tâches : " + gestion.lister().size());
    }

    private void afficherTachesAFaire() {
        if (signalerListeVide()) {
            return;
        }
        List<Tache> aFaire = gestion.listerAFaire();
        if (aFaire.isEmpty()) {
            System.out.println("\nAucune tâche à faire. Toutes les tâches sont terminées.");
            return;
        }
        System.out.println("\nTÂCHES À FAIRE\n");
        affichage.afficherTableau(aFaire);
        System.out.println("\nNombre de tâches à faire : " + aFaire.size());
    }

    private void rechercherParTitre() {
        if (signalerListeVide()) {
            return;
        }
        System.out.println("\nRECHERCHER UNE TÂCHE PAR UN MOT DU TITRE\n");
        String mot = entree.lire("Mot à rechercher : ");
        if (entree.estTerminee()) {
            return;
        }
        if (mot.trim().isEmpty()) {
            System.out.println("\nLe mot à rechercher ne peut pas être vide.");
            LOG.warn("Saisie invalide refusée : mot de recherche vide");
            return;
        }
        List<Tache> resultats = gestion.rechercherParTitre(mot);
        if (resultats.isEmpty()) {
            System.out.println("\nAucune tâche ne contient « " + mot.trim() + " » dans son titre.");
            return;
        }
        System.out.println("\nRÉSULTATS DE LA RECHERCHE « " + mot.trim() + " »\n");
        affichage.afficherTableau(resultats);
        System.out.println("\nNombre de résultats : " + resultats.size());
    }

    private void terminerTache() {
        System.out.println("\nMARQUER UNE TÂCHE COMME TERMINÉE\n");
        Tache tache = demanderTache();
        if (tache == null) {
            return;
        }
        if (tache.getStatut() == Statut.TERMINEE) {
            System.out.println("\nLa tâche « " + tache.getTitre() + " » est déjà terminée.");
            LOG.warn("Tâche {} déjà terminée", tache.getId());
        } else {
            gestion.terminer(tache.getId());
            System.out.println("\nLa tâche « " + tache.getTitre() + " » est maintenant terminée.");
        }
    }

    private void modifierPriorite() {
        System.out.println("\nMODIFIER LA PRIORITÉ D'UNE TÂCHE\n");
        Tache tache = demanderTache();
        if (tache == null) {
            return;
        }
        System.out.println("\nPriorité actuelle : " + tache.getPriorite().getLibelle());
        Priorite nouvelle = Priorite.depuisTexte(
                entree.lire("Nouvelle priorité (Basse, Normale, Élevée ou 1, 2, 3) : "));
        if (nouvelle == null) {
            System.out.println("\nPriorité invalide. La priorité actuelle est conservée.");
            LOG.warn("Saisie invalide refusée : priorité");
            return;
        }
        gestion.modifierPriorite(tache.getId(), nouvelle);
        System.out.println("\nLa priorité de la tâche « " + tache.getTitre()
                + " » est maintenant : " + nouvelle.getLibelle() + ".");
    }

    private void gererEcheance() {
        System.out.println("\nGÉRER L'ÉCHÉANCE D'UNE TÂCHE\n");
        Tache tache = demanderTache();
        if (tache == null) {
            return;
        }
        System.out.println("\nTâche : " + tache.getTitre());
        System.out.println("Échéance actuelle : " + tache.getEcheanceTexte());
        System.out.println();
        System.out.println(CHOIX_DEFINIR_ECHEANCE + ". Définir ou modifier l'échéance");
        System.out.println(CHOIX_RETIRER_ECHEANCE + ". Retirer l'échéance");
        System.out.println(CHOIX_ANNULER_ECHEANCE + ". Annuler");
        System.out.println();
        String choix = entree.lire("Votre choix : ").trim();
        switch (choix) {
            case CHOIX_DEFINIR_ECHEANCE: definirEcheance(tache); break;
            case CHOIX_RETIRER_ECHEANCE: retirerEcheance(tache); break;
            case CHOIX_ANNULER_ECHEANCE: System.out.println("\nOpération annulée."); break;
            default: System.out.println("\nChoix invalide. Aucune modification.");
                LOG.warn("Saisie invalide refusée : choix de l'échéance");
        }
    }

    private void definirEcheance(Tache tache) {
        String saisie = entree.lire("Nouvelle échéance (AAAA-MM-JJ) : ").trim();
        LocalDate date;
        try {
            date = LocalDate.parse(saisie, SaisieConsole.FORMAT_DATE);
        } catch (DateTimeParseException e) {
            System.out.println("\nDate invalide. L'échéance actuelle est conservée.");
            LOG.warn("Saisie invalide refusée : échéance");
            return;
        }
        String ancienne = tache.getEcheanceTexte();
        gestion.modifierEcheance(tache.getId(), date);
        System.out.println("\nÉchéance mise à jour : " + date + " (ancienne : " + ancienne + ").");
    }

    private void retirerEcheance(Tache tache) {
        if (tache.getEcheance() == null) {
            System.out.println("\nCette tâche n'a aucune échéance. Rien à retirer.");
            return;
        }
        gestion.retirerEcheance(tache.getId());
        System.out.println("\nL'échéance a été retirée. Échéance actuelle : Aucune.");
    }

    private Tache demanderTache() {
        Integer id = entree.lireIdentifiant();
        if (id == null) {
            return null;
        }
        Tache tache = gestion.trouver(id);
        if (tache == null) {
            System.out.println("\nAucune tâche ne porte l'identifiant " + id + ".");
            LOG.warn("Identifiant inconnu : {}", id);
        }
        return tache;
    }

    private void envoyerResume() {
        System.out.println("\nENVOYER LE RÉSUMÉ AU SERVICE DE RAPPORTS\n");
        List<Tache> toutes = gestion.lister();
        int aFaire = 0;
        int terminees = 0;
        for (Tache t : toutes) {
            if (t.getStatut() == Statut.A_FAIRE) {
                aFaire++;
            } else if (t.getStatut() == Statut.TERMINEE) {
                terminees++;
            }
        }
        int enRetard = gestion.tachesEnRetard(LocalDate.now()).size();
        String cle = config.cleRapports();
        String cleMasquee = cle.length() >= 4 ? cle.substring(0, 4) + "****" : "****";
        System.out.println("Résumé des tâches :");
        System.out.println("  Total          : " + toutes.size());
        System.out.println("  À faire        : " + aFaire);
        System.out.println("  Terminées      : " + terminees);
        System.out.println("  En retard      : " + enRetard);
        System.out.println();
        System.out.println("Service de rapports : " + config.urlRapports());
        System.out.println("Clé d'accès         : " + cleMasquee);
        System.out.println();
        System.out.println("Envoi simulé : aucun appel réseau n'a été effectué.");
        LOG.info("Résumé envoyé (simulation) : {} tâches, {} en retard", toutes.size(), enRetard);
    }
}
