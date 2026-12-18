import com.google.gson.FormattingStyle;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Sauvegarde des données de Data.java en CSV et JSON.
 * Mêmes fichiers que la branche Python (day6_ex.py) :
 *   sauvegarde/csv/*.csv et sauvegarde/json/*.json
 */
public class Sauvegarde {

    // Indentation de 4 espaces, comme json.dump(..., indent=4) en Python
    static final Gson gson = new GsonBuilder()
            .setFormattingStyle(FormattingStyle.PRETTY.withIndent("    "))
            .disableHtmlEscaping()
            .create();

    // ==================================================
    // ECRITURE GENERIQUE (CSV / JSON)
    // ==================================================

    public static void sauvegarderJSON(
            String nomFichier, Object donnees) throws IOException {

        Files.createDirectories(Paths.get("sauvegarde/json"));

        String chemin = "sauvegarde/json/" + nomFichier + ".json";

        try (Writer writer = Files.newBufferedWriter(
                Paths.get(chemin), StandardCharsets.UTF_8)) {
            gson.toJson(donnees, writer);
        }

        System.out.println("JSON sauvegardé : " + chemin);
    }

    public static void sauvegarderCSV(
            String nomFichier, String contenu) throws IOException {

        Files.createDirectories(Paths.get("sauvegarde/csv"));

        String chemin = "sauvegarde/csv/" + nomFichier + ".csv";

        Files.writeString(Paths.get(chemin), contenu, StandardCharsets.UTF_8);

        System.out.println("CSV sauvegardé : " + chemin);
    }

    // ==================================================
    // OUTILS CSV
    // ==================================================

    static String ligne(List<?> valeurs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valeurs.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(valeurs.get(i));
        }
        return sb.append('\n').toString();
    }

    static String csv(String entete, List<? extends List<?>> lignes) {
        StringBuilder sb = new StringBuilder();
        sb.append(entete).append('\n');
        for (List<?> ligne : lignes) {
            sb.append(ligne(ligne));
        }
        return sb.toString();
    }

    // ==================================================
    // 1. LIST OF LISTS
    // ==================================================

    public static void etudiantsListesCSV() throws IOException {
        System.out.println("\n--- LIST CSV ---");
        sauvegarderCSV("etudiants_listes",
                csv("id,nom,age,moyenne", Data.etudiants_listes));
    }

    public static void etudiantsListesJSON() throws IOException {
        System.out.println("\n--- LIST JSON ---");
        sauvegarderJSON("etudiants_listes", Data.etudiants_listes);
    }

    // ==================================================
    // 2. TUPLE
    // ==================================================

    public static void etudiantsTupleCSV() throws IOException {
        System.out.println("\n--- TUPLE CSV ---");
        sauvegarderCSV("etudiants_tuple",
                csv("id,nom,age,moyenne", Data.etudiants_tuple));
    }

    public static void etudiantsTupleJSON() throws IOException {
        System.out.println("\n--- TUPLE JSON ---");
        sauvegarderJSON("etudiants_tuple", Data.etudiants_tuple);
    }

    // ==================================================
    // 3. LIST OF DICTIONARIES
    // ==================================================

    public static void etudiantsDictCSV() throws IOException {
        System.out.println("\n--- DICTIONARY CSV ---");
        StringBuilder sb = new StringBuilder("id,nom,age,moyenne_generale\n");
        for (Data.Etudiant e : Data.etudiants_dict) {
            sb.append(ligne(List.of(e.id, e.nom, e.age, e.moyenne_generale)));
        }
        sauvegarderCSV("etudiants_dict", sb.toString());
    }

    public static void etudiantsDictJSON() throws IOException {
        System.out.println("\n--- DICTIONARY JSON ---");
        sauvegarderJSON("etudiants_dict", Data.etudiants_dict);
    }

    // ==================================================
    // 4. SET
    // ==================================================

    public static void competencesCSV() throws IOException {
        System.out.println("\n--- SET CSV ---");
        StringBuilder sb = new StringBuilder("competence\n");
        for (String competence : Data.competences) { // TreeSet : déjà trié
            sb.append(ligne(List.of(competence)));
        }
        sauvegarderCSV("competences", sb.toString());
    }

    public static void competencesJSON() throws IOException {
        System.out.println("\n--- SET JSON ---");
        sauvegarderJSON("competences", Data.competences);
    }

    // ==================================================
    // 5. NESTED DICTIONARY
    // ==================================================

    public static void registreEtudiantsCSV() throws IOException {
        System.out.println("\n--- NESTED DICTIONARY CSV ---");
        StringBuilder sb = new StringBuilder("id,nom,classe\n");
        for (Map.Entry<String, Map<String, String>> entry
                : Data.registre_etudiants.entrySet()) {
            Map<String, String> info = entry.getValue();
            sb.append(ligne(List.of(
                    entry.getKey(), info.get("nom"), info.get("classe"))));
        }
        sauvegarderCSV("registre_etudiants", sb.toString());
    }

    public static void registreEtudiantsJSON() throws IOException {
        System.out.println("\n--- NESTED DICTIONARY JSON ---");
        sauvegarderJSON("registre_etudiants", Data.registre_etudiants);
    }

    // ==================================================
    // 6. NAMEDTUPLE
    // ==================================================

    public static void etudiantsNamedtupleCSV() throws IOException {
        System.out.println("\n--- NAMEDTUPLE CSV ---");
        StringBuilder sb = new StringBuilder("id,nom,moyenne\n");
        for (Data.EtudiantRecord e : Data.etudiants) {
            sb.append(ligne(List.of(e.id(), e.nom(), e.moyenne())));
        }
        sauvegarderCSV("etudiants_namedtuple", sb.toString());
    }

    public static void etudiantsNamedtupleJSON() throws IOException {
        System.out.println("\n--- NAMEDTUPLE JSON ---");
        sauvegarderJSON("etudiants_namedtuple", Data.etudiants);
    }

    // ==================================================
    // EXECUTION
    // ==================================================

    public static void sauvegarderTout() throws IOException {
        etudiantsListesCSV();
        etudiantsListesJSON();

        etudiantsTupleCSV();
        etudiantsTupleJSON();

        etudiantsDictCSV();
        etudiantsDictJSON();

        competencesCSV();
        competencesJSON();

        registreEtudiantsCSV();
        registreEtudiantsJSON();

        etudiantsNamedtupleCSV();
        etudiantsNamedtupleJSON();
    }

    public static void main(String[] args) throws IOException {
        sauvegarderTout();

        System.out.println("\n===================================");
        System.out.println("SAUVEGARDE TERMINEE AVEC SUCCES !");
        System.out.println("===================================");
        System.out.println("Fichiers CSV : sauvegarde/csv/");
        System.out.println("Fichiers JSON : sauvegarde/json/");
    }
}
