import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * DAY 6 - Collections, generiques et exceptions en Java.
 *
 * Au programme :
 *  1. Listes : ArrayList, LinkedList, List.of immuable
 *  2. Ensembles : HashSet, LinkedHashSet, TreeSet et operations ensemblistes
 *  3. Maps : HashMap, LinkedHashMap, TreeMap, merge / computeIfAbsent
 *  4. Files, piles et file de priorite : ArrayDeque, PriorityQueue
 *  5. Generiques : classe generique, methodes generiques, wildcards bornes
 *  6. Comparable, Comparator, equals / hashCode (records et classes)
 *  7. Exceptions : checked / unchecked, try / catch / finally, try-with-resources,
 *     exceptions personnalisees
 *  8. Mini-projet : gestion d'une promotion (Map, collections, exceptions)
 */
public class day6_ex {

    static int testsReussis = 0;
    static int testsTotal = 0;

    static String fmt(double valeur) {
        return String.format(Locale.US, "%.2f", valeur);
    }

    static boolean proche(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    static void verifier(boolean condition, String description) {
        testsTotal++;
        if (!condition) {
            throw new AssertionError("Echec du test : " + description);
        }
        testsReussis++;
        System.out.println("  [OK] " + description);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("============================================================");
        System.out.println("DAY 6 - COLLECTIONS, GENERIQUES ET EXCEPTIONS");
        System.out.println("============================================================");

        listes();
        ensembles();
        maps();
        filesEtPiles();
        generiques();
        comparaisonObjets();
        exceptions();
        miniProjet();
        resume();
    }

    // ==================================================
    // 1. LISTES : ArrayList, LinkedList, List.of
    // ==================================================
    static void listes() {
        System.out.println("\n=== 1. LISTES (ArrayList, LinkedList, List.of) ===");

        // ArrayList : tableau redimensionnable, acces rapide par index
        List<String> filiere = new ArrayList<>(List.of("Amina", "Youssef", "Sofia"));
        filiere.add("Amine");          // ajout en fin de liste
        filiere.add(1, "Nadia");       // insertion a l'index 1
        System.out.println("Liste apres ajouts : " + filiere);
        System.out.println("Taille : " + filiere.size()
                + ", index de Sofia : " + filiere.indexOf("Sofia"));
        System.out.println("Element a l'index 2 : " + filiere.get(2));

        filiere.set(2, "Youssef B.");  // remplacement
        System.out.println("Apres set(2, \"Youssef B.\") : " + filiere);

        String retire = filiere.remove(1); // suppression par index
        System.out.println("Element retire a l'index 1 : " + retire + " -> " + filiere);
        System.out.println("Contient Amine ? " + filiere.contains("Amine"));
        System.out.println("Sous-liste [1, 3) : " + List.copyOf(filiere.subList(1, 3)));

        Collections.sort(filiere);
        System.out.println("Triee alphabetiquement : " + filiere);
        int position = Collections.binarySearch(filiere, "Sofia");
        System.out.println("Recherche binaire de Sofia : index " + position);

        verifier(filiere.size() == 4, "ArrayList : taille finale = 4");
        verifier(
                filiere.equals(List.of("Amina", "Amine", "Sofia", "Youssef B.")),
                "ArrayList : contenu trie attendu");
        verifier(position == 2, "Collections.binarySearch retrouve Sofia a l'index 2");
        verifier("Nadia".equals(retire), "remove(1) renvoie l'element supprime (Nadia)");

        // List.of cree une liste immuable
        List<String> immuable = List.of("Amina", "Sofia");
        Throwable erreurImmuable = capturer(() -> immuable.add("Amine"));
        System.out.println("List.of est immuable : "
                + erreurImmuable.getClass().getSimpleName());
        verifier(erreurImmuable instanceof UnsupportedOperationException,
                "List.of est immuable (UnsupportedOperationException)");

        // Pour modifier, on cree une copie modifiable
        List<String> copieModifiable = new ArrayList<>(immuable);
        copieModifiable.add("Amine");
        System.out.println("Copie modifiable : " + copieModifiable);
        verifier(copieModifiable.size() == 3,
                "new ArrayList<>(listeImmuable) produit une copie modifiable");

        // LinkedList : liste doublement chainee, utile pour ajouts en tete / queue
        LinkedList<String> listeChainee =
                new LinkedList<>(List.of("Amina", "Youssef", "Sofia"));
        listeChainee.addFirst("Nadia");
        listeChainee.addLast("Amine");
        System.out.println("LinkedList : " + listeChainee
                + " | premier=" + listeChainee.getFirst()
                + ", dernier=" + listeChainee.getLast());
        String premier = listeChainee.removeFirst();
        verifier("Nadia".equals(premier) && "Amina".equals(listeChainee.getFirst()),
                "LinkedList : addFirst / removeFirst");

        List<String> ordre = new ArrayList<>(List.of("Amina", "Youssef", "Sofia"));
        Collections.reverse(ordre);
        System.out.println("Collections.reverse : " + ordre);
        verifier(ordre.equals(List.of("Sofia", "Youssef", "Amina")),
                "Collections.reverse inverse la liste");
    }

    // ==================================================
    // 2. ENSEMBLES : HashSet, LinkedHashSet, TreeSet
    // ==================================================
    static void ensembles() {
        System.out.println("\n=== 2. ENSEMBLES (HashSet, LinkedHashSet, TreeSet) ===");

        List<String> brutes =
                List.of("Python", "SQL", "Git", "Python", "Excel", "SQL");
        Set<String> hashSet = new HashSet<>(brutes);
        Set<String> linkedHashSet = new LinkedHashSet<>(brutes);
        Set<String> treeSet = new TreeSet<>(brutes);

        System.out.println("HashSet : taille=" + hashSet.size()
                + " (ordre non garanti, non affiche)");
        System.out.println("HashSet contient Python ? " + hashSet.contains("Python")
                + ", contient Java ? " + hashSet.contains("Java"));
        System.out.println("LinkedHashSet (ordre d'insertion) : " + linkedHashSet);
        System.out.println("TreeSet (ordre alphabetique) : " + treeSet);

        verifier(hashSet.size() == 4, "HashSet supprime les doublons (4 elements)");
        verifier(new ArrayList<>(linkedHashSet)
                        .equals(List.of("Python", "SQL", "Git", "Excel")),
                "LinkedHashSet conserve l'ordre de premiere insertion");
        verifier(new ArrayList<>(treeSet)
                        .equals(List.of("Excel", "Git", "Python", "SQL")),
                "TreeSet trie les elements");

        // Operations ensemblistes : union, intersection, difference
        Set<String> a = new TreeSet<>(List.of("Python", "SQL", "Git"));
        Set<String> b = new TreeSet<>(List.of("SQL", "Git", "Java", "C++"));

        Set<String> union = new TreeSet<>(a);
        union.addAll(b);
        Set<String> intersection = new TreeSet<>(a);
        intersection.retainAll(b);
        Set<String> difference = new TreeSet<>(a);
        difference.removeAll(b);

        System.out.println("A = " + a);
        System.out.println("B = " + b);
        System.out.println("Union (A + B) : " + union);
        System.out.println("Intersection (A et B) : " + intersection);
        System.out.println("Difference (A - B) : " + difference);
        System.out.println("A et {Rust} disjoints ? "
                + Collections.disjoint(a, Set.of("Rust")));

        verifier(union.equals(Set.of("C++", "Git", "Java", "Python", "SQL")),
                "Union des ensembles");
        verifier(intersection.equals(Set.of("SQL", "Git")),
                "Intersection des ensembles");
        verifier(difference.equals(Set.of("Python")),
                "Difference A - B");
        verifier(Collections.disjoint(a, Set.of("Rust")),
                "Collections.disjoint detecte des ensembles sans element commun");
    }

    // ==================================================
    // 3. MAPS : HashMap, LinkedHashMap, TreeMap
    // ==================================================
    static void maps() {
        System.out.println("\n=== 3. MAPS (HashMap, LinkedHashMap, TreeMap) ===");

        // Comptage de frequences avec merge (equivalent de Counter en Python)
        List<String> mots = List.of(
                "Python", "SQL", "Git", "Python", "Excel", "SQL", "Python");
        Map<String, Integer> compteur = new LinkedHashMap<>();
        for (String mot : mots) {
            compteur.merge(mot, 1, Integer::sum);
        }
        System.out.println("Compteur (LinkedHashMap, ordre de rencontre) : " + compteur);
        System.out.println("Compteur trie (TreeMap) : " + new TreeMap<>(compteur));

        // getOrDefault, putIfAbsent, computeIfAbsent
        System.out.println("getOrDefault(\"Java\", 0) : "
                + compteur.getOrDefault("Java", 0));
        compteur.putIfAbsent("Java", 0);
        compteur.computeIfAbsent("Rust", cle -> 5);
        System.out.println("Apres putIfAbsent(\"Java\", 0) et "
                + "computeIfAbsent(\"Rust\", ...) : " + compteur);

        // computeIfAbsent ne remplace pas une valeur deja presente
        int avant = compteur.get("Python");
        compteur.computeIfAbsent("Python", cle -> 99);
        System.out.println("computeIfAbsent sur une cle existante : Python="
                + compteur.get("Python") + " (inchange : " + (avant == compteur.get("Python")) + ")");

        // Regroupement : Map<String, List<String>> construit avec computeIfAbsent
        Map<String, List<String>> parClasse = new TreeMap<>();
        Data.registre_etudiants.forEach((id, info) ->
                parClasse.computeIfAbsent(info.get("classe"), cle -> new ArrayList<>())
                        .add(info.get("nom")));
        System.out.println("Data.registre_etudiants groupe par classe : " + parClasse);

        // Map.of : dictionnaire immuable
        Map<String, Integer> seuils =
                Map.of("Passable", 10, "Assez bien", 12, "Bien", 14);
        System.out.println("Map.of (affiche via TreeMap) : " + new TreeMap<>(seuils));

        // Parcours d'une map avec entrySet / keySet / values
        int total = 0;
        for (Map.Entry<String, Integer> entree : compteur.entrySet()) {
            total += entree.getValue();
        }
        System.out.println("Somme des valeurs (entrySet) : " + total);
        System.out.println("Cles triees (keySet) : " + new TreeSet<>(compteur.keySet()));

        verifier(compteur.get("Python") == 3, "merge : Python compte 3 occurrences");
        verifier(compteur.getOrDefault("Java", 0) == 0, "putIfAbsent n'ecrase pas une valeur existante");
        verifier(compteur.get("Rust") == 5 && compteur.get("Python") == 3,
                "computeIfAbsent ajoute Rust sans modifier Python");
        verifier(compteur.containsKey("Git") && compteur.containsValue(1),
                "containsKey / containsValue");
        verifier(parClasse.get("A").equals(List.of("Amina", "Sofia"))
                        && parClasse.get("B").equals(List.of("Youssef")),
                "Regroupement par classe depuis Data.registre_etudiants");
        Throwable erreurMap = capturer(() -> seuils.put("Tres bien", 16));
        verifier(erreurMap instanceof UnsupportedOperationException,
                "Map.of est immuable (UnsupportedOperationException)");
    }

    // ==================================================
    // 4. FILES, PILES ET FILE DE PRIORITE
    // ==================================================
    record Tache(String libelle, int priorite) {
    }

    static void filesEtPiles() {
        System.out.println("\n=== 4. FILES, PILES ET FILE DE PRIORITE ===");

        // ArrayDeque comme file (FIFO) : offerLast pour entrer, pollFirst pour sortir
        Deque<String> file = new ArrayDeque<>();
        file.offerLast("Amina");
        file.offerLast("Youssef");
        file.offerLast("Sofia");
        System.out.println("File : " + file);
        String servi = file.pollFirst();
        System.out.println("pollFirst() : " + servi + " -> reste " + file);
        System.out.println("peekFirst() : " + file.peekFirst() + " (la file ne change pas)");

        verifier("Amina".equals(servi) && "Youssef".equals(file.peekFirst()),
                "ArrayDeque en file : FIFO (premier entre, premier sorti)");
        verifier(file.size() == 2, "La file contient encore 2 elements");

        // ArrayDeque comme pile (LIFO) : push pour empiler, pop pour depiler
        Deque<String> pile = new ArrayDeque<>();
        pile.push("Amina");
        pile.push("Youssef");
        pile.push("Sofia");
        System.out.println("Pile (sommet en premier) : " + pile);
        String sommet = pile.pop();
        System.out.println("pop() : " + sommet + " -> reste " + pile);
        verifier("Sofia".equals(sommet) && "Youssef".equals(pile.peek()),
                "ArrayDeque en pile : LIFO (dernier entre, premier sorti)");

        // ArrayDeque refuse null (contrairement a LinkedList)
        Throwable erreurNull = capturer(() -> file.offerLast(null));
        System.out.println("ArrayDeque et null : "
                + erreurNull.getClass().getSimpleName());
        verifier(erreurNull instanceof NullPointerException,
                "ArrayDeque n'accepte pas null");

        // PriorityQueue : les elements sortent par priorite croissante
        Queue<Tache> taches = new PriorityQueue<>(
                Comparator.comparingInt(Tache::priorite)
                        .thenComparing(Tache::libelle));
        taches.add(new Tache("Corriger bug", 1));
        taches.add(new Tache("Reunion", 3));
        taches.add(new Tache("Tests", 1));
        taches.add(new Tache("Documentation", 2));
        System.out.println("Taille de la file de priorite : " + taches.size());

        List<Tache> ordreTraitement = new ArrayList<>();
        while (!taches.isEmpty()) {
            ordreTraitement.add(taches.poll());
        }
        System.out.println("Ordre de traitement (priorite croissante puis libelle) : "
                + ordreTraitement);

        verifier(taches.isEmpty(), "PriorityQueue : tous les elements ont ete traites");
        verifier(ordreTraitement.get(0).equals(new Tache("Corriger bug", 1))
                        && ordreTraitement.get(1).equals(new Tache("Tests", 1)),
                "PriorityQueue : a priorite egale, tri par libelle");
        verifier(ordreTraitement.get(2).libelle().equals("Documentation")
                        && ordreTraitement.get(3).libelle().equals("Reunion"),
                "PriorityQueue : priorite 2 puis priorite 3");

        // Methodes utilitaires de Collections
        List<String> noms = new ArrayList<>(
                List.of("Amina", "Youssef", "Sofia", "Amina"));
        System.out.println("frequency(\"Amina\") : "
                + Collections.frequency(noms, "Amina"));
        System.out.println("max / min alphabetiques : "
                + Collections.max(noms) + " / " + Collections.min(noms));

        List<String> protegee = Collections.unmodifiableList(noms);
        Throwable erreurProtegee = capturer(() -> protegee.add("Amine"));
        System.out.println("Collections.unmodifiableList : "
                + erreurProtegee.getClass().getSimpleName());
        verifier(Collections.frequency(noms, "Amina") == 2,
                "Collections.frequency compte les occurrences");
        verifier("Youssef".equals(Collections.max(noms))
                        && "Amina".equals(Collections.min(noms)),
                "Collections.max / Collections.min");
        verifier(erreurProtegee instanceof UnsupportedOperationException,
                "Collections.unmodifiableList est en lecture seule");
    }

    // ==================================================
    // 5. GENERIQUES
    // ==================================================
    record Paire<A, B>(A premier, B second) {
    }

    static class Boite<T> {

        private T contenu;

        void deposer(T valeur) {
            this.contenu = Objects.requireNonNull(
                    valeur, "Le contenu ne peut pas etre null.");
        }

        T recuperer() {
            if (contenu == null) {
                throw new IllegalStateException("La boite est vide.");
            }
            return contenu;
        }

        Optional<T> contenu() {
            return Optional.ofNullable(contenu);
        }

        boolean estVide() {
            return contenu == null;
        }
    }

    static <T> T premierOuDefaut(List<T> liste, T defaut) {
        return liste.isEmpty() ? defaut : liste.get(0);
    }

    static <T extends Comparable<T>> T maximum(List<T> liste) {
        if (liste.isEmpty()) {
            throw new IllegalArgumentException("Liste vide : pas de maximum.");
        }
        T max = liste.get(0);
        for (T element : liste) {
            if (element.compareTo(max) > 0) {
                max = element;
            }
        }
        return max;
    }

    // Wildcard borne : accepte List<Integer>, List<Double>, List<Long>...
    static double sommeNombres(List<? extends Number> nombres) {
        double somme = 0.0;
        for (Number nombre : nombres) {
            somme += nombre.doubleValue();
        }
        return somme;
    }

    static <A, B> Paire<B, A> inverser(Paire<A, B> paire) {
        return new Paire<>(paire.second(), paire.premier());
    }

    static void generiques() {
        System.out.println("\n=== 5. GENERIQUES ===");

        // Classe generique : le type est choisi a l'utilisation
        Boite<String> boite = new Boite<>();
        System.out.println("Boite vide ? " + boite.estVide()
                + ", contenu=" + boite.contenu());
        boite.deposer("Python");
        System.out.println("Apres deposer(\"Python\") : " + boite.recuperer()
                + ", present=" + boite.contenu().isPresent());

        Boite<Integer> boiteEntiers = new Boite<>();
        boiteEntiers.deposer(42);
        int valeur = boiteEntiers.recuperer(); // pas de cast grace aux generiques
        System.out.println("Boite<Integer> : " + valeur);

        // Methodes generiques
        System.out.println("premierOuDefaut([], \"defaut\") : "
                + premierOuDefaut(List.of(), "defaut"));
        System.out.println("premierOuDefaut([Amina, Sofia], \"defaut\") : "
                + premierOuDefaut(List.of("Amina", "Sofia"), "defaut"));
        System.out.println("maximum([3, 1, 4, 1, 5]) : "
                + maximum(List.of(3, 1, 4, 1, 5)));
        System.out.println("maximum([Amina, Sofia, Youssef]) : "
                + maximum(List.of("Amina", "Sofia", "Youssef")));
        System.out.println("sommeNombres([1, 2.5, 3L]) : "
                + sommeNombres(List.<Number>of(1, 2.5, 3L)));

        // Paire generique et inversion de ses types
        Paire<String, Integer> paire = new Paire<>("Amina", 15);
        Paire<Integer, String> inversee = inverser(paire);
        System.out.println("Paire : " + paire + " -> inversee : " + inversee);

        verifier(boite.recuperer().equals("Python") && !boite.estVide(),
                "Boite<String> : deposer puis recuperer");
        verifier(boiteEntiers.recuperer() == 42,
                "Boite<Integer> : recuperer renvoie directement un int");
        verifier(capturer(() -> new Boite<String>().recuperer())
                        instanceof IllegalStateException,
                "Boite vide : recuperer leve IllegalStateException");
        verifier(Objects.equals(premierOuDefaut(List.of(), "defaut"), "defaut")
                        && Objects.equals(premierOuDefaut(List.of("Amina"), "defaut"), "Amina"),
                "Methode generique premierOuDefaut");
        verifier(maximum(List.of(3, 1, 4, 1, 5)) == 5
                        && maximum(List.of("Amina", "Sofia", "Youssef")).equals("Youssef"),
                "Methode generique maximum (<T extends Comparable<T>>)");
        verifier(proche(sommeNombres(List.<Number>of(1, 2.5, 3L)), 6.5),
                "Wildcard <? extends Number> : somme = 6.5");
        verifier(inversee.equals(new Paire<>(15, "Amina")),
                "Paire<A, B> inversee en Paire<B, A>");
    }

    // ==================================================
    // 6. COMPARABLE, COMPARATOR, EQUALS / HASHCODE
    // ==================================================
    record Candidat(String nom, double moyenne, int age)
            implements Comparable<Candidat> {

        // Ordre naturel : moyenne decroissante, puis nom croissant
        @Override
        public int compareTo(Candidat autre) {
            int comparaison = Double.compare(autre.moyenne, this.moyenne);
            if (comparaison != 0) {
                return comparaison;
            }
            return this.nom.compareTo(autre.nom);
        }
    }

    static class PointSimple {
        int x;
        int y;

        PointSimple(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    record PointRecord(int x, int y) {
    }

    static void comparaisonObjets() {
        System.out.println("\n=== 6. COMPARABLE, COMPARATOR, EQUALS / HASHCODE ===");

        List<Candidat> candidats = new ArrayList<>(List.of(
                new Candidat("Amina", 15.5, 20),
                new Candidat("Youssef", 13.8, 22),
                new Candidat("Sofia", 16.2, 21),
                new Candidat("Amine", 11.4, 23)));

        // Tri naturel : compareTo
        Collections.sort(candidats);
        List<String> nomsNaturel = candidats.stream().map(Candidat::nom).toList();
        System.out.println("Tri naturel (Comparable : moyenne desc, nom) : " + candidats);

        // Tri par age croissant : Comparator externe
        candidats.sort(Comparator.comparingInt(Candidat::age));
        System.out.println("Tri par age croissant (Comparator) : "
                + candidats.stream().map(Candidat::nom).toList());

        // Tri par moyenne croissante puis nom
        candidats.sort(Comparator.comparingDouble(Candidat::moyenne)
                .thenComparing(Candidat::nom));
        System.out.println("Tri par moyenne croissante puis nom : "
                + candidats.stream().map(Candidat::nom).toList());

        // Tri des donnees du fil rouge avec un Comparator
        List<Data.Etudiant> etudiantsTries = new ArrayList<>(Data.etudiants_dict);
        etudiantsTries.sort(Comparator
                .comparingDouble((Data.Etudiant e) -> e.moyenne_generale)
                .reversed()
                .thenComparing(e -> e.nom));
        System.out.println("Data.etudiants_dict par moyenne decroissante : "
                + etudiantsTries.stream().map(e -> e.nom).toList());

        // TreeSet : dedoublonne et trie grace a compareTo
        TreeSet<Candidat> classement = new TreeSet<>(List.of(
                new Candidat("Sofia", 16.2, 21),
                new Candidat("Amina", 15.5, 20),
                new Candidat("Amina", 15.5, 20)));
        System.out.println("TreeSet (dedoublonne selon compareTo) : " + classement);

        // equals / hashCode : record les genere, une classe simple non
        Set<PointRecord> records = new HashSet<>();
        records.add(new PointRecord(1, 2));
        records.add(new PointRecord(1, 2));
        Set<PointSimple> simples = new HashSet<>();
        simples.add(new PointSimple(1, 2));
        simples.add(new PointSimple(1, 2));
        System.out.println("HashSet de 2 records identiques : taille=" + records.size());
        System.out.println("HashSet de 2 objets simples identiques : taille="
                + simples.size() + " (pas d'equals/hashCode)");
        System.out.println("new PointRecord(1, 2).equals(new PointRecord(1, 2)) : "
                + new PointRecord(1, 2).equals(new PointRecord(1, 2)));

        verifier(nomsNaturel.equals(List.of("Sofia", "Amina", "Youssef", "Amine")),
                "Comparable : tri naturel des candidats");
        verifier(candidats.get(0).nom().equals("Amine")
                        && candidats.get(3).nom().equals("Sofia"),
                "Comparator : tri par moyenne croissante");
        verifier(etudiantsTries.get(0).nom.equals("Sofia")
                        && etudiantsTries.get(3).nom.equals("Amine"),
                "Comparator sur Data.etudiants_dict (moyenne decroissante)");
        verifier(classement.size() == 2
                        && classement.first().nom().equals("Sofia"),
                "TreeSet : doublon supprime et premier element = Sofia");
        verifier(records.size() == 1 && simples.size() == 2,
                "Record : equals/hashCode automatiques (dedoublonnage dans HashSet)");
        verifier(!new PointSimple(1, 2).equals(new PointSimple(1, 2)),
                "Classe sans equals : deux instances distinctes");
    }

    // ==================================================
    // 7. EXCEPTIONS
    // ==================================================
    @FunctionalInterface
    interface ActionTest {
        void executer() throws Exception;
    }

    static Throwable capturer(ActionTest action) {
        try {
            action.executer();
        } catch (Throwable erreur) {
            return erreur;
        }
        return null;
    }

    // Exception non verifiee (unchecked) : herite de RuntimeException
    static class MontantInvalideException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        MontantInvalideException(String message) {
            super(message);
        }
    }

    // Exception verifiee (checked) : herite de Exception
    static class SoldeInsuffisantException extends Exception {
        private static final long serialVersionUID = 1L;
        private final double manquant;

        SoldeInsuffisantException(String message, double manquant) {
            super(message);
            this.manquant = manquant;
        }

        double getManquant() {
            return manquant;
        }
    }

    static class CompteBancaire {
        private final String titulaire;
        private double solde;
        private final List<String> historique = new ArrayList<>();

        CompteBancaire(String titulaire, double soldeInitial) {
            if (titulaire == null || titulaire.isBlank()) {
                throw new IllegalArgumentException(
                        "Le titulaire ne peut pas etre vide.");
            }
            if (!Double.isFinite(soldeInitial) || soldeInitial < 0) {
                throw new MontantInvalideException(
                        "Le solde initial doit etre positif ou nul.");
            }
            this.titulaire = titulaire.trim();
            this.solde = soldeInitial;
        }

        void deposer(double montant) {
            if (!Double.isFinite(montant) || montant <= 0) {
                throw new MontantInvalideException(
                        "Le montant du depot doit etre strictement positif.");
            }
            solde += montant;
            historique.add(String.format(Locale.US,
                    "Depot +%.2f -> solde %.2f", montant, solde));
        }

        void retirer(double montant) throws SoldeInsuffisantException {
            if (!Double.isFinite(montant) || montant <= 0) {
                throw new MontantInvalideException(
                        "Le montant du retrait doit etre strictement positif.");
            }
            if (montant > solde) {
                double manquant = montant - solde;
                throw new SoldeInsuffisantException(
                        String.format(Locale.US,
                                "Retrait de %.2f impossible (solde %.2f)",
                                montant, solde),
                        manquant);
            }
            solde -= montant;
            historique.add(String.format(Locale.US,
                    "Retrait -%.2f -> solde %.2f", montant, solde));
        }

        double getSolde() {
            return solde;
        }

        List<String> getHistorique() {
            return List.copyOf(historique);
        }

        @Override
        public String toString() {
            return titulaire + " : solde=" + fmt(solde);
        }
    }

    static class Session implements AutoCloseable {
        private final String nom;
        private boolean ouverte = true;

        Session(String nom) {
            this.nom = nom;
            System.out.println("  Ouverture de la session " + nom);
        }

        void ecrire(String message) {
            if (!ouverte) {
                throw new IllegalStateException("Session deja fermee.");
            }
            System.out.println("  [" + nom + "] " + message);
        }

        boolean estOuverte() {
            return ouverte;
        }

        @Override
        public void close() {
            ouverte = false;
            System.out.println("  Fermeture de la session " + nom);
        }
    }

    static String analyserEntier(String texte) {
        try {
            int valeur = Integer.parseInt(texte);
            return "Valeur: " + (100 / valeur);
        } catch (NumberFormatException | ArithmeticException e) {
            // Multi-catch : deux exceptions non verifiees dans le meme bloc
            return "Erreur (" + e.getClass().getSimpleName() + ") : "
                    + e.getMessage();
        }
    }

    static String ordreExecution() {
        StringBuilder journal = new StringBuilder();
        try {
            journal.append("try;");
            throw new IllegalStateException("panne");
        } catch (IllegalStateException e) {
            journal.append("catch;");
        } finally {
            journal.append("finally");
        }
        return journal.toString();
    }

    static void exceptions() throws Exception {
        System.out.println("\n=== 7. EXCEPTIONS ===");

        // Exceptions non verifiees levees par la bibliotheque standard
        System.out.println("Integer.parseInt(\"abc\") :");
        try {
            Integer.parseInt("abc");
        } catch (NumberFormatException e) {
            System.out.println("  NumberFormatException (unchecked) : " + e.getMessage());
        }
        System.out.println("10 / 0 :");
        try {
            int diviseur = 0;
            int resultat = 10 / diviseur;
            System.out.println(resultat);
        } catch (ArithmeticException e) {
            System.out.println("  ArithmeticException (unchecked) : " + e.getMessage());
        }

        // Multi-catch : le programme ne plante pas et renvoie un message clair
        System.out.println("analyserEntier(\"25\") : " + analyserEntier("25"));
        System.out.println("analyserEntier(\"abc\") : " + analyserEntier("abc"));
        System.out.println("analyserEntier(\"0\") : " + analyserEntier("0"));

        verifier(analyserEntier("25").equals("Valeur: 4"),
                "Multi-catch : cas nominal (100 / 25 = 4)");
        verifier(analyserEntier("abc").startsWith("Erreur (NumberFormatException)"),
                "Multi-catch : NumberFormatException capturee");
        verifier(analyserEntier("0").startsWith("Erreur (ArithmeticException)"),
                "Multi-catch : ArithmeticException capturee");

        // Ordre try -> catch -> finally
        System.out.println("Ordre d'execution try/catch/finally : " + ordreExecution());
        verifier(ordreExecution().equals("try;catch;finally"),
                "try / catch / finally : finally s'execute toujours");

        // Exceptions personnalisees + checked / unchecked
        System.out.println("Hierarchie : SoldeInsuffisantException checked="
                + !RuntimeException.class.isAssignableFrom(SoldeInsuffisantException.class)
                + ", MontantInvalideException unchecked="
                + RuntimeException.class.isAssignableFrom(MontantInvalideException.class));
        verifier(!RuntimeException.class.isAssignableFrom(SoldeInsuffisantException.class),
                "SoldeInsuffisantException herite de Exception (checked)");
        verifier(RuntimeException.class.isAssignableFrom(MontantInvalideException.class),
                "MontantInvalideException herite de RuntimeException (unchecked)");

        CompteBancaire compte = new CompteBancaire("Amina", 100.0);
        compte.deposer(50.0);
        System.out.println("Compte apres depot de 50 : " + compte);
        compte.retirer(40.0);
        System.out.println("Compte apres retrait de 40 : " + compte);

        try {
            compte.retirer(200.0);
        } catch (SoldeInsuffisantException e) {
            System.out.println("Retrait refuse : " + e.getMessage()
                    + " | manquant=" + fmt(e.getManquant()));
        }
        try {
            compte.deposer(-5.0);
        } catch (MontantInvalideException e) {
            System.out.println("Depot refuse : " + e.getMessage());
        }

        System.out.println("Historique : " + compte.getHistorique());
        verifier(proche(compte.getSolde(), 110.0),
                "CompteBancaire : solde apres depot 50 et retrait 40 = 110");
        verifier(compte.getHistorique().equals(List.of(
                        "Depot +50.00 -> solde 150.00",
                        "Retrait -40.00 -> solde 110.00")),
                "CompteBancaire : historique des operations");
        Throwable erreurSolde = capturer(() -> compte.retirer(500.0));
        verifier(erreurSolde instanceof SoldeInsuffisantException
                        && proche(((SoldeInsuffisantException) erreurSolde).getManquant(), 390.0),
                "SoldeInsuffisantException : levee avec le montant manquant (390)");
        verifier(capturer(() -> compte.deposer(-5.0)) instanceof MontantInvalideException,
                "MontantInvalideException : depot negatif refuse");
        verifier(capturer(() -> compte.retirer(0.0)) instanceof MontantInvalideException,
                "MontantInvalideException : retrait nul refuse");
        verifier(capturer(() -> new CompteBancaire("   ", 10.0))
                        instanceof IllegalArgumentException,
                "IllegalArgumentException : titulaire vide refuse");
        verifier(capturer(() -> new CompteBancaire("X", -1.0))
                        instanceof MontantInvalideException,
                "MontantInvalideException : solde initial negatif refuse");

        // try-with-resources : close() est appele automatiquement
        Session session = new Session("audit");
        try (session) {
            session.ecrire("traitement en cours");
        }
        verifier(!session.estOuverte(),
                "try-with-resources : la session est fermee automatiquement");

        // Meme si le bloc leve une exception, close() est appele
        Session sessionErreur = new Session("gestion-erreur");
        try (sessionErreur) {
            sessionErreur.ecrire("avant l'erreur");
            throw new IllegalStateException("erreur simulee");
        } catch (IllegalStateException e) {
            System.out.println("  Exception rattrapee : " + e.getMessage());
        }
        verifier(!sessionErreur.estOuverte(),
                "try-with-resources : fermeture meme apres une exception");
    }

    // ==================================================
    // 8. MINI-PROJET : GESTION D'UNE PROMOTION
    // ==================================================
    static class NoteInvalideException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        NoteInvalideException(String message) {
            super(message);
        }
    }

    static class EtudiantIntrouvableException extends Exception {
        private static final long serialVersionUID = 1L;

        EtudiantIntrouvableException(String message) {
            super(message);
        }
    }

    record Resultat(String nom, double moyenne) implements Comparable<Resultat> {
        @Override
        public int compareTo(Resultat autre) {
            int comparaison = Double.compare(autre.moyenne, this.moyenne);
            if (comparaison != 0) {
                return comparaison;
            }
            return this.nom.compareTo(autre.nom);
        }
    }

    static class Promotion {
        private final String nom;
        private final Map<String, List<Double>> notes = new LinkedHashMap<>();

        Promotion(String nom) {
            if (nom == null || nom.isBlank()) {
                throw new IllegalArgumentException(
                        "Le nom de la promotion ne peut pas etre vide.");
            }
            this.nom = nom.trim();
        }

        void inscrire(String etudiant) {
            if (etudiant == null || etudiant.isBlank()) {
                throw new IllegalArgumentException(
                        "Le nom de l'etudiant ne peut pas etre vide.");
            }
            // putIfAbsent : un doublon d'inscription est ignore
            notes.putIfAbsent(etudiant.trim(), new ArrayList<>());
        }

        void ajouterNote(String etudiant, double note)
                throws EtudiantIntrouvableException {
            List<Double> notesEtudiant = notes.get(etudiant);
            if (notesEtudiant == null) {
                throw new EtudiantIntrouvableException(
                        "Etudiant inconnu : " + etudiant);
            }
            if (!Double.isFinite(note) || note < 0 || note > 20) {
                throw new NoteInvalideException(
                        "Note invalide : " + note + " (attendu entre 0 et 20)");
            }
            notesEtudiant.add(note);
        }

        double moyenne(String etudiant) throws EtudiantIntrouvableException {
            List<Double> notesEtudiant = notes.get(etudiant);
            if (notesEtudiant == null) {
                throw new EtudiantIntrouvableException(
                        "Etudiant inconnu : " + etudiant);
            }
            if (notesEtudiant.isEmpty()) {
                return 0.0;
            }
            double somme = 0.0;
            for (double note : notesEtudiant) {
                somme += note;
            }
            return somme / notesEtudiant.size();
        }

        String mention(String etudiant) throws EtudiantIntrouvableException {
            double moyenne = moyenne(etudiant);
            if (moyenne >= 16) {
                return "Tres bien";
            }
            if (moyenne >= 14) {
                return "Bien";
            }
            if (moyenne >= 12) {
                return "Assez bien";
            }
            if (moyenne >= 10) {
                return "Passable";
            }
            return "Insuffisant";
        }

        List<Resultat> classement() throws EtudiantIntrouvableException {
            List<Resultat> resultats = new ArrayList<>();
            for (String etudiant : notes.keySet()) {
                resultats.add(new Resultat(etudiant, moyenne(etudiant)));
            }
            Collections.sort(resultats);
            return resultats;
        }

        List<String> admis() throws EtudiantIntrouvableException {
            List<String> admis = new ArrayList<>();
            for (String etudiant : notes.keySet()) {
                if (moyenne(etudiant) >= 10) {
                    admis.add(etudiant);
                }
            }
            Collections.sort(admis);
            return admis;
        }

        double moyennePromotion() throws EtudiantIntrouvableException {
            if (notes.isEmpty()) {
                return 0.0;
            }
            double somme = 0.0;
            for (String etudiant : notes.keySet()) {
                somme += moyenne(etudiant);
            }
            return somme / notes.size();
        }

        int taille() {
            return notes.size();
        }

        @Override
        public String toString() {
            return nom + " (" + notes.size() + " etudiants)";
        }
    }

    static void miniProjet() throws Exception {
        System.out.println("\n=== 8. MINI-PROJET : GESTION D'UNE PROMOTION ===");

        Promotion promo = new Promotion("Promotion Java 2026");
        for (String nom : List.of("Amina", "Youssef", "Sofia", "Amine")) {
            promo.inscrire(nom);
        }
        promo.inscrire("Amina"); // doublon ignore

        promo.ajouterNote("Amina", 15.5);
        promo.ajouterNote("Amina", 14.0);
        promo.ajouterNote("Youssef", 13.8);
        promo.ajouterNote("Youssef", 12.0);
        promo.ajouterNote("Sofia", 16.2);
        promo.ajouterNote("Sofia", 17.0);
        promo.ajouterNote("Amine", 11.4);
        promo.ajouterNote("Amine", 8.0);

        System.out.println("Promotion : " + promo);
        for (Resultat resultat : promo.classement()) {
            System.out.println("  " + resultat.nom() + " : "
                    + fmt(resultat.moyenne()) + " / 20 -> "
                    + promo.mention(resultat.nom()));
        }
        System.out.println("Admis (>= 10, tries alphabetiquement) : " + promo.admis());
        System.out.println("Moyenne de la promotion : "
                + fmt(promo.moyennePromotion()));

        verifier(promo.taille() == 4,
                "Promotion : 4 etudiants (doublon d'inscription ignore)");
        List<String> nomsClassement = promo.classement().stream()
                .map(Resultat::nom).toList();
        verifier(nomsClassement.equals(List.of("Sofia", "Amina", "Youssef", "Amine")),
                "Promotion : classement par moyenne decroissante");
        verifier(proche(promo.classement().get(0).moyenne(), 16.6)
                        && proche(promo.classement().get(1).moyenne(), 14.75)
                        && proche(promo.classement().get(2).moyenne(), 12.9)
                        && proche(promo.classement().get(3).moyenne(), 9.7),
                "Promotion : moyennes correctes (16.6, 14.75, 12.9, 9.7)");
        verifier(promo.mention("Sofia").equals("Tres bien")
                        && promo.mention("Amina").equals("Bien")
                        && promo.mention("Youssef").equals("Assez bien")
                        && promo.mention("Amine").equals("Insuffisant"),
                "Promotion : mentions correctes");
        verifier(promo.admis().equals(List.of("Amina", "Sofia", "Youssef")),
                "Promotion : admis = Amina, Sofia, Youssef (tries)");
        verifier(fmt(promo.moyennePromotion()).equals("13.49"),
                "Promotion : moyenne generale = 13.49");
        verifier(capturer(() -> promo.ajouterNote("Nadia", 12.0))
                        instanceof EtudiantIntrouvableException,
                "Promotion : etudiant inconnu -> EtudiantIntrouvableException");
        verifier(capturer(() -> promo.ajouterNote("Amina", 25.0))
                        instanceof NoteInvalideException,
                "Promotion : note hors bornes -> NoteInvalideException");
        verifier(capturer(() -> promo.inscrire("   "))
                        instanceof IllegalArgumentException,
                "Promotion : nom vide -> IllegalArgumentException");
    }

    // ==================================================
    // RESUME
    // ==================================================
    static void resume() {
        System.out.println("\n=== RESUME ===");
        System.out.println("Tests reussis : " + testsReussis + " / " + testsTotal);
        if (testsReussis != testsTotal) {
            throw new AssertionError("Tous les tests doivent reussir.");
        }
        System.out.println("\n============================================================");
        System.out.println("EXERCICE DAY 6 TERMINE AVEC SUCCES !");
        System.out.println("============================================================");
    }
}
