package taskflow;

import java.util.List;

/** Affichages de TaskFlow : menu principal, tableau des tâches et détail d'une tâche. */
public class AffichageConsole {
    private static final String FORMAT_ENTETE_TABLEAU = "%-6s %-55s %-10s %-13s %s%n";
    private static final String FORMAT_LIGNE_TABLEAU = "%-6d %-55s %-10s %-13s %s%n";

    public void afficherMenu() {
        System.out.println();
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Modifier la priorité d'une tâche");
        System.out.println("5. Gérer l'échéance d'une tâche");
        System.out.println("6. Sauvegarder les données");
        System.out.println("7. Afficher seulement les tâches à faire");
        System.out.println("8. Rechercher une tâche par un mot du titre");
        System.out.println("9. Exporter les tâches vers Excel");
        System.out.println("10. Envoyer le résumé au service de rapports");
        System.out.println("0. Quitter");
        System.out.println();
    }

    public void afficherTableau(List<Tache> taches) {
        System.out.printf(FORMAT_ENTETE_TABLEAU, "ID", "Titre", "Priorité", "Échéance", "Statut");
        for (Tache tache : taches) {
            System.out.printf(FORMAT_LIGNE_TABLEAU, tache.getId(), tache.getTitre(),
                    tache.getPriorite().getLibelle(), tache.getEcheanceTexte(), tache.getStatut().getLibelle());
        }
    }

    public void afficherDetail(Tache tache) {
        System.out.println("Identifiant : " + tache.getId());
        System.out.println("Titre       : " + tache.getTitre());
        System.out.println("Priorité    : " + tache.getPriorite().getLibelle());
        System.out.println("Échéance    : " + tache.getEcheanceTexte());
        System.out.println("Statut      : " + tache.getStatut().getLibelle());
    }
}
