package taskflow;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestionTachesTest {

    private GestionTaches gestion;
    private final LocalDate aujourdhui = LocalDate.of(2026, 12, 1);

    @BeforeEach
    void initialiser() {
        gestion = new GestionTaches();
    }

    @Test
    @DisplayName("Ajouter une tâche valide la rend visible et lui attribue un identifiant")
    void ajouterTacheValide() {
        Tache tache = gestion.ajouter("Préparer le rapport", Priorite.ELEVEE, aujourdhui.plusDays(3));

        assertAll(
                () -> assertNotNull(tache, "la tâche doit être créée"),
                () -> assertEquals(1, tache.getId(), "le premier identifiant doit être 1"),
                () -> assertEquals("Préparer le rapport", tache.getTitre()),
                () -> assertEquals(Priorite.ELEVEE, tache.getPriorite()),
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut()),
                () -> assertEquals(1, gestion.lister().size())
        );
    }

    @Test
    @DisplayName("Ajouter une tâche avec un titre vide retourne null et n'ajoute rien")
    void ajouterTitreVideRetourneNull() {
        Tache tache = gestion.ajouter("   ", Priorite.BASSE, null);

        assertAll(
                () -> assertNull(tache, "un titre vide ne doit pas créer de tâche"),
                () -> assertTrue(gestion.lister().isEmpty(), "la liste doit rester vide")
        );
    }

    @Test
    @DisplayName("Terminer une tâche existante change son statut en TERMINEE")
    void terminerTacheExistante() {
        Tache tache = gestion.ajouter("Tâche à terminer", Priorite.NORMALE, null);

        boolean resultat = gestion.terminer(tache.getId());

        assertAll(
                () -> assertTrue(resultat, "terminer doit retourner true pour un identifiant connu"),
                () -> assertEquals(Statut.TERMINEE, tache.getStatut()),
                () -> assertTrue(gestion.listerAFaire().isEmpty(), "la tâche ne doit plus être à faire")
        );
    }

    @Test
    @DisplayName("Terminer une tâche inconnue retourne false sans modifier la liste")
    void terminerTacheInconnue() {
        boolean resultat = gestion.terminer(999);

        assertAll(
                () -> assertFalse(resultat, "terminer doit retourner false pour un identifiant inconnu"),
                () -> assertTrue(gestion.lister().isEmpty())
        );
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche connue met à jour sa priorité")
    void modifierPrioriteTacheConnue() {
        Tache tache = gestion.ajouter("Tâche prioritaire", Priorite.BASSE, null);

        boolean resultat = gestion.modifierPriorite(tache.getId(), Priorite.ELEVEE);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(Priorite.ELEVEE, tache.getPriorite())
        );
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche inconnue retourne false")
    void modifierPrioriteTacheInconnue() {
        assertFalse(gestion.modifierPriorite(42, Priorite.ELEVEE));
    }

    @Test
    @DisplayName("Modifier l'échéance d'une tâche connue met à jour la date")
    void modifierEcheanceTacheConnue() {
        Tache tache = gestion.ajouter("Tâche à échéance", Priorite.NORMALE, null);
        LocalDate nouvelleEcheance = aujourdhui.plusDays(10);

        boolean resultat = gestion.modifierEcheance(tache.getId(), nouvelleEcheance);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(nouvelleEcheance, tache.getEcheance())
        );
    }

    @Test
    @DisplayName("Retirer l'échéance d'une tâche connue remet la date à null")
    void retirerEcheanceTacheConnue() {
        Tache tache = gestion.ajouter("Tâche datée", Priorite.NORMALE, aujourdhui.plusDays(2));

        boolean resultat = gestion.retirerEcheance(tache.getId());

        assertAll(
                () -> assertTrue(resultat),
                () -> assertNull(tache.getEcheance(), "l'échéance doit être effacée")
        );
    }

    @Test
    @DisplayName("Détecter une tâche non terminée avec une échéance passée comme en retard")
    void tacheEcheancePasseeEstEnRetard() {
        Tache tache = gestion.ajouter("En retard", Priorite.ELEVEE, aujourdhui.minusDays(1));

        assertTrue(gestion.estEnRetard(tache, aujourdhui));
    }

    @Test
    @DisplayName("Une tâche terminée n'est jamais considérée en retard")
    void tacheTermineeNestPasEnRetard() {
        Tache tache = gestion.ajouter("Terminée en retard", Priorite.ELEVEE, aujourdhui.minusDays(5));
        gestion.terminer(tache.getId());

        assertFalse(gestion.estEnRetard(tache, aujourdhui));
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est jamais considérée en retard")
    void tacheSansEcheanceNestPasEnRetard() {
        Tache tache = gestion.ajouter("Sans échéance", Priorite.BASSE, null);

        assertFalse(gestion.estEnRetard(tache, aujourdhui));
    }

    @Test
    @DisplayName("La liste des tâches en retard ne contient que les tâches concernées")
    void listeTachesEnRetardFiltreCorrectement() {
        Tache enRetard = gestion.ajouter("En retard", Priorite.ELEVEE, aujourdhui.minusDays(1));
        gestion.ajouter("À venir", Priorite.NORMALE, aujourdhui.plusDays(1));
        gestion.ajouter("Sans échéance", Priorite.BASSE, null);

        List<Tache> resultat = gestion.tachesEnRetard(aujourdhui);

        assertAll(
                () -> assertEquals(1, resultat.size(), "une seule tâche doit être en retard"),
                () -> assertSame(enRetard, resultat.get(0))
        );
    }

    @Test
    @DisplayName("Trouver une tâche par identifiant retourne la bonne instance")
    void trouverParIdentifiant() {
        Tache tache = gestion.ajouter("Cherchable", Priorite.NORMALE, null);

        assertAll(
                () -> assertSame(tache, gestion.trouver(tache.getId())),
                () -> assertNull(gestion.trouver(999))
        );
    }

    @Test
    @DisplayName("Les tâches en retard sont triées par échéance croissante")
    void tachesEnRetardTrieesParEcheance() {
        Tache recente = gestion.ajouter("Récente", Priorite.NORMALE, aujourdhui.minusDays(1));
        Tache ancienne = gestion.ajouter("Ancienne", Priorite.ELEVEE, aujourdhui.minusDays(10));
        Tache moyenne = gestion.ajouter("Moyenne", Priorite.BASSE, aujourdhui.minusDays(5));

        List<Tache> resultat = gestion.tachesEnRetard(aujourdhui);

        assertAll(
                () -> assertEquals(3, resultat.size()),
                () -> assertSame(ancienne, resultat.get(0), "la plus ancienne doit venir en premier"),
                () -> assertSame(moyenne, resultat.get(1)),
                () -> assertSame(recente, resultat.get(2), "la plus récente doit venir en dernier")
        );
    }
}
