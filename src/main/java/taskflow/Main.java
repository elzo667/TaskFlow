package taskflow;

import java.util.HashMap;
import java.util.Map;

/** Point d'entrée de l'application TaskFlow. */
public class Main {

    public static void main(String[] args) {
        Map<String, String> parametres = extraireParametres();
        try {
            AppConfig config = AppConfig.charger(System.getenv(), parametres);
            new ConsoleTaskFlow(config).demarrer();
        } catch (AppConfig.ConfigurationException e) {
            System.err.println("Configuration invalide : " + e.getMessage());
            System.exit(1);
        }
    }

    /** Extrait les paires clé=valeur passées en -D sur la ligne de commande. */
    static Map<String, String> extraireParametres() {
        Map<String, String> parametres = new HashMap<>();
        for (String nom : System.getProperties().stringPropertyNames()) {
            if (nom.startsWith("taskflow.") || nom.startsWith("rapports.")) {
                parametres.put(nom, System.getProperty(nom));
            }
        }
        return parametres;
    }
}
