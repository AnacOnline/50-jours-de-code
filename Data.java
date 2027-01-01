import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Modèle et données de base partagés entre les exercices Java.
 * Équivalent de data.h / data.cpp (C++) et des données de day4_ex.py (Python).
 */
public class Data {

    // Modèle d'un étudiant (équivalent du dictionnaire Python)
    public static class Etudiant {
        public int id;
        public String nom;
        public int age;
        public double moyenne_generale;

        public Etudiant(int id, String nom, int age, double moyenne_generale) {
            this.id = id;
            this.nom = nom;
            this.age = age;
            this.moyenne_generale = moyenne_generale;
        }

        @Override
        public String toString() {
            return "id=" + id + ", nom=" + nom +
                   ", age=" + age + ", moyenne=" + moyenne_generale;
        }
    }

    // Namedtuple Python -> record Java (id, nom, moyenne)
    public record EtudiantRecord(int id, String nom, double moyenne) {}

    // 1. Liste de dictionnaires Python -> liste d'objets Etudiant
    public static final List<Etudiant> etudiants_dict = List.of(
        new Etudiant(1, "Amina", 20, 15.5),
        new Etudiant(2, "Youssef", 22, 13.8),
        new Etudiant(3, "Sofia", 21, 16.2),
        new Etudiant(4, "Amine", 23, 11.4)
    );

    // 2. Liste de listes Python -> liste de listes Java
    public static final List<List<Object>> etudiants_listes = List.of(
        List.of(1, "Amina", 20, 15.5),
        List.of(2, "Youssef", 22, 13.8),
        List.of(3, "Sofia", 21, 16.2),
        List.of(4, "Amine", 23, 11.4)
    );

    // 3. Tuple Python -> liste immuable
    public static final List<List<Object>> etudiants_tuple = List.of(
        List.of(1, "Amina", 20, 15.5),
        List.of(2, "Youssef", 22, 13.8),
        List.of(3, "Sofia", 21, 16.2),
        List.of(4, "Amine", 23, 11.4)
    );

    // 4. Ensemble Python (set) -> TreeSet trié (les doublons sont supprimés)
    public static final Set<String> competences = new TreeSet<>(
        Arrays.asList("Python", "SQL", "Git", "Python", "Excel")
    );

    // 5. Dictionnaire imbriqué Python -> Map de Map (LinkedHashMap pour garder l'ordre)
    public static final Map<String, Map<String, String>> registre_etudiants =
        new LinkedHashMap<>();

    static {
        registre_etudiants.put("ETUD-001", infoEtudiant("Amina", "A"));
        registre_etudiants.put("ETUD-002", infoEtudiant("Youssef", "B"));
        registre_etudiants.put("ETUD-003", infoEtudiant("Sofia", "A"));
    }

    // 6. Date d'inscription
    public static final LocalDate date_inscription = LocalDate.of(2026, 9, 1);
    public static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // 7. Namedtuple : instance unique + liste d'étudiants
    public static final EtudiantRecord etudiant_1 =
        new EtudiantRecord(10, "Amine", 14.5);

    public static final List<EtudiantRecord> etudiants = List.of(
        new EtudiantRecord(1, "Amina", 15.5),
        new EtudiantRecord(2, "Youssef", 13.8),
        new EtudiantRecord(3, "Sofia", 16.2)
    );

    private static Map<String, String> infoEtudiant(String nom, String classe) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("nom", nom);
        info.put("classe", classe);
        return info;
    }

    private Data() {
    }
}
