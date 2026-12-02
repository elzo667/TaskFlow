package taskflow;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Configuration de TaskFlow, lue depuis les fichiers application*.properties
 * puis surchargée par les variables d'environnement et les paramètres -D.
 *
 * <p>La classe reçoit explicitement les variables d'environnement et les
 * paramètres dans son constructeur, afin d'être testable sans modifier le
 * système. L'ordre de priorité, du plus fort au plus faible, est :
 * paramètre -D, variable d'environnement, fichier de l'environnement,
 * fichier de base.</p>
 */
public class AppConfig {

    public static final String CLE_DONNEES = "taskflow.donnees";
    public static final String CLE_EXPORTS = "taskflow.exports";
    public static final String CLE_URL_RAPPORTS = "rapports.url";
    public static final String CLE_CLE_RAPPORTS = "rapports.cle";
    public static final String VAR_APP_ENV = "APP_ENV";
    public static final String ENV_PAR_DEFAUT = "dev";

    private final String environnement;
    private final Map<String, String> valeurs;

    private AppConfig(String environnement, Map<String, String> valeurs) {
        this.environnement = environnement;
        this.valeurs = Collections.unmodifiableMap(valeurs);
    }

    /** Charge la configuration depuis les fichiers et les surcharges fournies. */
    public static AppConfig charger(Map<String, String> variablesEnv,
                                    Map<String, String> parametres)
            throws ConfigurationException {
        String env = variablesEnv.getOrDefault(VAR_APP_ENV, ENV_PAR_DEFAUT);
        Map<String, String> base = lireFichier("application.properties");
        String nomSpecifique = "application-" + env + ".properties";
        if (!fichierExiste(nomSpecifique)) {
            throw new ConfigurationException(
                    "Environnement inconnu : " + env + ". Définissez APP_ENV parmi dev, test, prod.");
        }
        Map<String, String> specifique = lireFichier(nomSpecifique);

        Map<String, String> resultat = new LinkedHashMap<>();
        resultat.putAll(base);
        resultat.putAll(specifique);
        for (Map.Entry<String, String> entree : variablesEnv.entrySet()) {
            String cle = mapperVariable(entree.getKey());
            if (cle != null) {
                resultat.put(cle, entree.getValue());
            }
        }
        resultat.putAll(parametres);
        String cle = resultat.get(CLE_CLE_RAPPORTS);
        if (cle == null || cle.trim().isEmpty()) {
            throw new ConfigurationException(
                    "La clé rapports.cle est absente ou vide. Définissez la variable d'environnement RAPPORTS_CLE.");
        }

        return new AppConfig(env, resultat);
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String get(String cle) {
        return valeurs.get(cle);
    }

    public String donnees() {
        return valeurs.get(CLE_DONNEES);
    }

    public String exports() {
        return valeurs.get(CLE_EXPORTS);
    }

    public String urlRapports() {
        return valeurs.get(CLE_URL_RAPPORTS);
    }

    public String cleRapports() {
        return valeurs.get(CLE_CLE_RAPPORTS);
    }

    /** Convertit une variable d'environnement en clé de configuration. */
    static String mapperVariable(String nom) {
        switch (nom) {
            case "TASKFLOW_DONNEES": return CLE_DONNEES;
            case "TASKFLOW_EXPORTS": return CLE_EXPORTS;
            case "RAPPORTS_URL": return CLE_URL_RAPPORTS;
            case "RAPPORTS_CLE": return CLE_CLE_RAPPORTS;
            case "APP_ENV": return VAR_APP_ENV;
            default: return null;
        }
    }

    private static Map<String, String> lireFichier(String nom) throws ConfigurationException {
        Map<String, String> resultat = new LinkedHashMap<>();
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(nom)) {
            if (in == null) {
                return resultat;
            }
            Properties props = new Properties();
            props.load(in);
            for (String nomCle : props.stringPropertyNames()) {
                resultat.put(nomCle, props.getProperty(nomCle));
            }
        } catch (IOException e) {
            throw new ConfigurationException("Impossible de lire " + nom + " : " + e.getMessage());
        }
        return resultat;
    }

    private static boolean fichierExiste(String nom) {
        return AppConfig.class.getClassLoader().getResource(nom) != null;
    }

    /** Signale une configuration invalide ou un environnement inconnu. */
    public static class ConfigurationException extends Exception {
        public ConfigurationException(String message) {
            super(message);
        }
    }
}
