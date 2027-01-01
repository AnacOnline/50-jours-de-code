import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * DAY 4 - Mise en pratique de Data.java et Sauvegarde.java.
 *
 * Objectifs :
 *  - parcourir les differentes structures de Data.java ;
 *  - filtrer, trier et rechercher des donnees ;
 *  - calculer quelques statistiques ;
 *  - sauvegarder les donnees en CSV et JSON avec Sauvegarde.java.
 */
public class day4_ex {

    public static void main(String[] args) throws IOException {
        parcourir();
        filtrer();
        trier();
        rechercher();
        statistiques();
        sauvegarder();
    }

    // ==================================================
    // 1. PARCOURIR
    // ==================================================
    static void parcourir() {
        System.out.println("=== 1. PARCOURIR LES DONNEES ===");

        System.out.println("\n--- etudiants_dict (List<Etudiant>) ---");
        for (Data.Etudiant etudiant : Data.etudiants_dict) {
            System.out.println(etudiant);
        }

        System.out.println("\n--- etudiants_listes (List<List<Object>>) ---");
        for (int i = 0; i < Data.etudiants_listes.size(); i++) {
            System.out.println("[" + i + "] " + Data.etudiants_listes.get(i));
        }

        System.out.println("\n--- etudiants_tuple (liste immuable) ---");
        for (List<Object> ligne : Data.etudiants_tuple) {
            System.out.println(ligne);
        }

        System.out.println("\n--- competences (TreeSet trie) ---");
        for (String competence : Data.competences) {
            System.out.println("- " + competence);
        }

        System.out.println("\n--- registre_etudiants (Map imbriquee) ---");
        for (Map.Entry<String, Map<String, String>> entree
                : Data.registre_etudiants.entrySet()) {
            Map<String, String> info = entree.getValue();
            System.out.println(entree.getKey()
                    + " -> nom=" + info.get("nom")
                    + ", classe=" + info.get("classe"));
        }

        System.out.println("\n--- date_inscription ---");
        System.out.println("Inscription : "
                + Data.date_inscription.format(Data.DATE_FORMAT));

        System.out.println("\n--- etudiants (record EtudiantRecord) ---");
        System.out.println("etudiant_1 : " + Data.etudiant_1);
        for (Data.EtudiantRecord etudiant : Data.etudiants) {
            System.out.println(etudiant.id() + " - " + etudiant.nom()
                    + " : " + etudiant.moyenne());
        }
    }

    // ==================================================
    // 2. FILTRER
    // ==================================================
    static void filtrer() {
        System.out.println("\n=== 2. FILTRER LES DONNEES ===");

        List<Data.Etudiant> majors = Data.etudiants_dict.stream()
                .filter(e -> e.moyenne_generale >= 15)
                .collect(Collectors.toList());
        System.out.println("Moyenne >= 15 : " + majors);

        List<Data.Etudiant> agesPlusDe21 = Data.etudiants_dict.stream()
                .filter(e -> e.age > 21)
                .collect(Collectors.toList());
        System.out.println("Age > 21 : " + agesPlusDe21);

        List<String> nomsClasseA = Data.registre_etudiants.entrySet().stream()
                .filter(entree -> "A".equals(entree.getValue().get("classe")))
                .map(entree -> entree.getValue().get("nom"))
                .collect(Collectors.toList());
        System.out.println("Etudiants de la classe A : " + nomsClasseA);

        List<String> competencesAvecP = Data.competences.stream()
                .filter(competence -> competence.startsWith("P"))
                .collect(Collectors.toList());
        System.out.println("Competences commencant par P : " + competencesAvecP);

        List<Data.EtudiantRecord> recordsMoyenne14 = Data.etudiants.stream()
                .filter(e -> e.moyenne() >= 14)
                .collect(Collectors.toList());
        System.out.println("Records avec moyenne >= 14 : " + recordsMoyenne14);
    }

    // ==================================================
    // 3. TRIER
    // ==================================================
    static void trier() {
        System.out.println("\n=== 3. TRIER LES DONNEES ===");

        List<Data.Etudiant> parMoyenne = new ArrayList<>(Data.etudiants_dict);
        parMoyenne.sort(
                Comparator.comparingDouble((Data.Etudiant e) -> e.moyenne_generale)
                        .reversed()
                        .thenComparing(e -> e.nom));
        System.out.println("Par moyenne decroissante : " + parMoyenne);

        List<Data.Etudiant> parAge = Data.etudiants_dict.stream()
                .sorted(Comparator.comparingInt((Data.Etudiant e) -> e.age)
                        .thenComparing(e -> e.nom))
                .collect(Collectors.toList());
        System.out.println("Par age croissant : " + parAge);

        List<String> nomsTries = Data.etudiants_dict.stream()
                .map(e -> e.nom)
                .sorted()
                .collect(Collectors.toList());
        System.out.println("Noms tries alphabetiquement : " + nomsTries);

        List<Data.EtudiantRecord> recordsTries = Data.etudiants.stream()
                .sorted(Comparator.comparingDouble(Data.EtudiantRecord::moyenne)
                        .reversed())
                .collect(Collectors.toList());
        System.out.println("Records par moyenne decroissante : " + recordsTries);

        Map<String, Map<String, String>> registreTrie =
                new TreeMap<>(Data.registre_etudiants);
        System.out.println("Registre trie par identifiant : "
                + registreTrie.keySet());
    }

    // ==================================================
    // 4. RECHERCHER
    // ==================================================
    static void rechercher() {
        System.out.println("\n=== 4. RECHERCHER DANS LES DONNEES ===");

        int idRecherche = 3;
        Data.Etudiant etudiantParId = Data.etudiants_dict.stream()
                .filter(e -> e.id == idRecherche)
                .findFirst()
                .orElse(null);
        System.out.println("Etudiant id " + idRecherche + " : "
                + (etudiantParId != null ? etudiantParId : "introuvable"));

        String nomRecherche = "sofia";
        Optional<Data.Etudiant> etudiantParNom = Data.etudiants_dict.stream()
                .filter(e -> e.nom.equalsIgnoreCase(nomRecherche))
                .findFirst();
        etudiantParNom.ifPresentOrElse(
                e -> System.out.println("Etudiant nomme " + nomRecherche
                        + " : " + e),
                () -> System.out.println("Aucun etudiant nomme " + nomRecherche));

        System.out.println("Competence Python presente ? "
                + Data.competences.contains("Python"));
        System.out.println("Competence Java presente ? "
                + Data.competences.contains("Java"));

        Data.Etudiant meilleur = Collections.max(
                Data.etudiants_dict,
                Comparator.comparingDouble((Data.Etudiant e) -> e.moyenne_generale));
        Data.Etudiant moinsBon = Collections.min(
                Data.etudiants_dict,
                Comparator.comparingDouble((Data.Etudiant e) -> e.moyenne_generale));
        System.out.println("Meilleure moyenne : " + meilleur);
        System.out.println("Moyenne la plus basse : " + moinsBon);

        Optional<Data.EtudiantRecord> recordTrouve = Data.etudiants.stream()
                .filter(e -> e.nom().equalsIgnoreCase("youssef"))
                .findFirst();
        recordTrouve.ifPresent(e -> System.out.println("Record trouve : " + e));

        String cleRegistre = "ETUD-002";
        System.out.println("Registre " + cleRegistre + " : "
                + Data.registre_etudiants.get(cleRegistre));
    }

    // ==================================================
    // 5. STATISTIQUES
    // ==================================================
    static void statistiques() {
        System.out.println("\n=== 5. STATISTIQUES ===");

        double moyenneDesMoyennes = Data.etudiants_dict.stream()
                .mapToDouble(e -> e.moyenne_generale)
                .average()
                .orElse(0.0);
        System.out.printf(Locale.US, "Moyenne des moyennes : %.2f%n",
                moyenneDesMoyennes);

        DoubleSummaryStatistics statsMoyennes = Data.etudiants_dict.stream()
                .mapToDouble(e -> e.moyenne_generale)
                .summaryStatistics();
        System.out.printf(Locale.US,
                "Moyennes : min=%.1f, max=%.1f, somme=%.1f%n",
                statsMoyennes.getMin(),
                statsMoyennes.getMax(),
                statsMoyennes.getSum());

        IntSummaryStatistics statsAges = Data.etudiants_dict.stream()
                .mapToInt(e -> e.age)
                .summaryStatistics();
        System.out.printf(Locale.US,
                "Ages : min=%d, max=%d, moyenne=%.2f%n",
                statsAges.getMin(),
                statsAges.getMax(),
                statsAges.getAverage());

        long nbValides = Data.etudiants_dict.stream()
                .filter(e -> e.moyenne_generale >= 10)
                .count();
        System.out.println("Etudiants avec moyenne >= 10 : "
                + nbValides + " / " + Data.etudiants_dict.size());

        Map<String, Long> effectifParClasse = Data.registre_etudiants.values()
                .stream()
                .collect(Collectors.groupingBy(
                        info -> info.get("classe"),
                        TreeMap::new,
                        Collectors.counting()));
        System.out.println("Effectif par classe : " + effectifParClasse);
    }

    // ==================================================
    // 6. SAUVEGARDER
    // ==================================================
    static void sauvegarder() throws IOException {
        System.out.println("\n=== 6. SAUVEGARDER AVEC Sauvegarde.java ===");
        Sauvegarde.sauvegarderTout();
        System.out.println("\nSauvegarde terminee : "
                + "6 jeux de donnees exportes en CSV et JSON.");
    }
}
