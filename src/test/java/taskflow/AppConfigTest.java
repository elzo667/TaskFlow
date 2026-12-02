package taskflow;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppConfigTest {

    @Test
    @DisplayName("L'environnement par défaut est dev quand APP_ENV est absent")
    void environnementParDefautDev() throws AppConfig.ConfigurationException {
        Map<String, String> env = new HashMap<>();
        env.put("RAPPORTS_CLE", "cle-test");
        Map<String, String> params = new HashMap<>();

        AppConfig config = AppConfig.charger(env, params);

        assertAll(
                () -> assertEquals("dev", config.getEnvironnement()),
                () -> assertEquals("taches.txt", config.donnees()),
                () -> assertEquals("exports", config.exports()),
                () -> assertEquals("http://localhost:8080/rapports", config.urlRapports())
        );
    }

    @Test
    @DisplayName("Le fichier de l'environnement remplace la valeur du fichier de base")
    void fichierEnvironnementRemplaceBase() throws AppConfig.ConfigurationException {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "test");
        env.put("RAPPORTS_CLE", "cle-test");

        AppConfig config = AppConfig.charger(env, new HashMap<>());

        assertAll(
                () -> assertEquals("test", config.getEnvironnement()),
                () -> assertEquals("http://test.local/rapports", config.urlRapports()),
                () -> assertEquals("taches.txt", config.donnees())
        );
    }

    @Test
    @DisplayName("La priorité est -D > variable d'environnement > fichier de l'environnement > fichier de base")
    void ordreDePriorite() throws AppConfig.ConfigurationException {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "test");
        env.put("RAPPORTS_CLE", "cle-env");
        env.put("RAPPORTS_URL", "http://env.example/rapports");
        Map<String, String> params = new HashMap<>();
        params.put("rapports.url", "http://param.example/rapports");

        AppConfig config = AppConfig.charger(env, params);

        assertAll(
                () -> assertEquals("http://param.example/rapports", config.urlRapports(),
                        "-D doit primer sur la variable d'environnement"),
                () -> assertEquals("cle-env", config.cleRapports())
        );
    }

    @Test
    @DisplayName("La variable d'environnement prime sur le fichier de l'environnement")
    void variableEnvironnementPrimeSurFichier() throws AppConfig.ConfigurationException {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "test");
        env.put("RAPPORTS_CLE", "cle-env");
        env.put("RAPPORTS_URL", "http://env.example/rapports");

        AppConfig config = AppConfig.charger(env, new HashMap<>());

        assertEquals("http://env.example/rapports", config.urlRapports());
    }

    @Test
    @DisplayName("Un secret manquant est refusé au démarrage avec un message clair")
    void secretManquantRefuse() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "dev");

        AppConfig.ConfigurationException exception = assertThrows(
                AppConfig.ConfigurationException.class,
                () -> AppConfig.charger(env, new HashMap<>()));

        assertAll(
                () -> assertTrue(exception.getMessage().contains("rapports.cle")),
                () -> assertTrue(exception.getMessage().contains("RAPPORTS_CLE"))
        );
    }

    @Test
    @DisplayName("Un secret vide est refusé au démarrage")
    void secretVideRefuse() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "dev");
        env.put("RAPPORTS_CLE", "   ");

        assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.charger(env, new HashMap<>()));
    }

    @Test
    @DisplayName("Un environnement inconnu est refusé au démarrage")
    void environnementInconnuRefuse() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "inconnu");
        env.put("RAPPORTS_CLE", "cle-test");

        AppConfig.ConfigurationException exception = assertThrows(
                AppConfig.ConfigurationException.class,
                () -> AppConfig.charger(env, new HashMap<>()));

        assertAll(
                () -> assertTrue(exception.getMessage().contains("inconnu")),
                () -> assertTrue(exception.getMessage().contains("APP_ENV"))
        );
    }

    @Test
    @DisplayName("Les variables d'environnement sont mappées vers les clés de configuration")
    void mappingVariablesEnvironnement() {
        assertAll(
                () -> assertEquals(AppConfig.CLE_DONNEES, AppConfig.mapperVariable("TASKFLOW_DONNEES")),
                () -> assertEquals(AppConfig.CLE_EXPORTS, AppConfig.mapperVariable("TASKFLOW_EXPORTS")),
                () -> assertEquals(AppConfig.CLE_URL_RAPPORTS, AppConfig.mapperVariable("RAPPORTS_URL")),
                () -> assertEquals(AppConfig.CLE_CLE_RAPPORTS, AppConfig.mapperVariable("RAPPORTS_CLE")),
                () -> assertEquals(AppConfig.VAR_APP_ENV, AppConfig.mapperVariable("APP_ENV"))
        );
    }
}
