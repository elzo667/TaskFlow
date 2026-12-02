package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logique de gestion des tâches (sans entrée/sortie console). */
public class GestionTaches {
    private static final Logger LOG = LoggerFactory.getLogger(GestionTaches.class);
    private final List<Tache> taches = new ArrayList<>();
    private int prochainId = 1;

    /** Ajoute une tâche. Retourne null si le titre est vide ou composé d'espaces. */
    public Tache ajouter(String titre, Priorite priorite, LocalDate echeance) {
        if (titre == null || titre.trim().isEmpty()) {
            return null;
        }
        Tache tache = new Tache(prochainId++, titre.trim().replace('\t', ' '), priorite, echeance);
        taches.add(tache);
        LOG.info("Tâche {} ajoutée", tache.getId());
        return tache;
    }

    public List<Tache> lister() {
        return Collections.unmodifiableList(taches);
    }

    /** Retourne les tâches au statut À faire, dans l'ordre de la liste. */
    public List<Tache> listerAFaire() {
        List<Tache> aFaire = new ArrayList<>();
        for (Tache t : taches) {
            if (t.getStatut() == Statut.A_FAIRE) {
                aFaire.add(t);
            }
        }
        return aFaire;
    }

    /** Retourne les tâches dont le titre contient le mot, sans tenir compte des majuscules. */
    public List<Tache> rechercherParTitre(String mot) {
        String motMinuscule = mot.trim().toLowerCase(Locale.ROOT);
        List<Tache> resultats = new ArrayList<>();
        for (Tache t : taches) {
            if (t.getTitre().toLowerCase(Locale.ROOT).contains(motMinuscule)) {
                resultats.add(t);
            }
        }
        return resultats;
    }

    public Tache trouver(int id) {
        for (Tache t : taches) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    /** Marque la tâche terminée. Retourne false si l'identifiant est inconnu. */
    public boolean terminer(int id) {
        Tache t = trouver(id);
        if (t == null) {
            return false;
        }
        t.setStatut(Statut.TERMINEE);
        return true;
    }

    /** Modifie la priorité. Retourne false si l'identifiant est inconnu. */
    public boolean modifierPriorite(int id, Priorite priorite) {
        Tache t = trouver(id);
        if (t == null) {
            return false;
        }
        t.setPriorite(priorite);
        return true;
    }

    /** Définit ou modifie l'échéance. Retourne false si l'identifiant est inconnu. */
    public boolean modifierEcheance(int id, LocalDate echeance) {
        Tache t = trouver(id);
        if (t == null) {
            return false;
        }
        t.setEcheance(echeance);
        return true;
    }

    /** Retire l'échéance. Retourne false si l'identifiant est inconnu. */
    public boolean retirerEcheance(int id) {
        return modifierEcheance(id, null);
    }

    /** Remplace les tâches par celles chargées et calcule le prochain identifiant. */
    public void charger(List<Tache> chargees) {
        taches.clear();
        taches.addAll(chargees);
        int max = 0;
        for (Tache t : taches) {
            if (t.getId() > max) {
                max = t.getId();
            }
        }
        prochainId = max + 1;
    }

    /** Indique si la tâche est en retard à la date donnée. */
    public boolean estEnRetard(Tache tache, LocalDate aujourdhui) {
        if (tache == null || aujourdhui == null) {
            return false;
        }
        if (tache.getStatut() == Statut.TERMINEE || tache.getEcheance() == null) {
            return false;
        }
        return tache.getEcheance().isBefore(aujourdhui);
    }

    /** Retourne les tâches en retard à la date donnée. */
    public List<Tache> tachesEnRetard(LocalDate aujourdhui) {
        List<Tache> enRetard = new ArrayList<>();
        for (Tache t : taches) {
            if (estEnRetard(t, aujourdhui)) {
                enRetard.add(t);
            }
        }
        enRetard.sort(Comparator.comparing(Tache::getEcheance));
        return enRetard;
    }
}
