import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * DAY 7 - Programmation fonctionnelle, Streams, Optional, Java moderne et E/S.
 *
 * Au programme :
 *  1. Interfaces fonctionnelles et lambdas (Predicate, Function, BiFunction,
 *     Consumer, Supplier, UnaryOperator, references de methode, compositions)
 *  2. API Stream : creation, operations intermediaires et terminales, lazyness
 *  3. Collectors : toList, toSet, toMap, joining, groupingBy, partitioningBy...
 *  4. Optional : of, ofNullable, map, flatMap, filter, orElse, ifPresentOrElse...
 *  5. Java moderne : enum, record avec constructeur compact, sealed interface,
 *     switch expression avec pattern matching, record patterns
 *  6. E/S modernes (java.nio.file) : lecture CSV, fichiers temporaires propres
 *  7. Mini-projet : pipeline d'analyse des bulletins et rapport JSON en memoire
 *
 * Le programme n'ecrit aucun fichier dans le depot (uniquement dans un dossier
 * temporaire du systeme, supprime a la fin) et n'utilise que la JDK 21.
 */
public class day7_ex {

    static final double SEUIL_ADMISSION = 12.0;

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

    public static void main(String[] args) throws Exception {
        System.out.println("============================================================");
        System.out.println("DAY 7 - PROGRAMMATION FONCTIONNELLE, STREAMS, OPTIONAL ET JAVA MODERNE");
        System.out.println("============================================================");

        interfacesFonctionnelles();
        apiStream();
        collecteurs();
        optional();
        javaModerne();
        entreesSorties();
        miniProjet();
        resume();
    }

    // ==================================================
    // 1. INTERFACES FONCTIONNELLES ET LAMBDAS
    // ==================================================
    static <T, R> List<R> transformer(
            List<T> elements, Predicate<T> filtre, Function<T, R> transformation) {
        List<R> resultat = new ArrayList<>();
        for (T element : elements) {
            if (filtre.test(element)) {
                resultat.add(transformation.apply(element));
            }
        }
        return resultat;
    }

    static void interfacesFonctionnelles() {
        System.out.println("\n=== 1. INTERFACES FONCTIONNELLES ET LAMBDAS ===");

        // Predicate<T> : test booleen (test, and, or, negate)
        Predicate<Integer> estPair = n -> n % 2 == 0;
        Predicate<Integer> estPositif = n -> n > 0;
        Predicate<Integer> pairEtPositif = estPair.and(estPositif);
        Predicate<Integer> pairOuPositif = estPair.or(estPositif);
        System.out.println("estPair.test(4) : " + estPair.test(4));
        System.out.println("pairEtPositif.test(4) / test(-4) / test(3) : "
                + pairEtPositif.test(4) + " / " + pairEtPositif.test(-4)
                + " / " + pairEtPositif.test(3));
        System.out.println("pairOuPositif.test(3) : " + pairOuPositif.test(3)
                + ", estPair.negate().test(3) : " + estPair.negate().test(3));

        Predicate<String> nonVide = Predicate.not(String::isBlank);
        Predicate<String> commenceParA = s -> s.startsWith("A");
        Predicate<String> nomValide = nonVide.and(commenceParA);
        System.out.println("nonVide.and(commenceParA) sur \"Amina\" / \"  \" / \"Sofia\" : "
                + nomValide.test("Amina") + " / " + nomValide.test("  ")
                + " / " + nomValide.test("Sofia"));

        verifier(pairEtPositif.test(4) && !pairEtPositif.test(-4) && !pairEtPositif.test(3),
                "Predicate : and / test");
        verifier(pairOuPositif.test(3) && pairOuPositif.test(4) && !pairOuPositif.test(-3),
                "Predicate : or / test");
        verifier(estPair.negate().test(3) && !estPair.negate().test(2),
                "Predicate : negate");
        verifier(nomValide.test("Amina") && !nomValide.test("  ")
                        && !nomValide.test("Sofia"),
                "Predicate.not + and sur des chaines");

        // Function<T, R> : transformation (apply, andThen, compose, identity)
        Function<Integer, Integer> carre = n -> n * n;
        Function<Integer, Integer> doubler = n -> n * 2;
        Function<Integer, Integer> carrePuisDouble = carre.andThen(doubler);
        Function<Integer, Integer> doublePuisCarre = carre.compose(doubler);
        Function<String, Integer> longueur = String::length;
        Function<String, Integer> convertir = Integer::parseInt;
        Function<Integer, Integer> identite = Function.identity();
        System.out.println("carre.andThen(doubler).apply(5) : "
                + carrePuisDouble.apply(5));
        System.out.println("carre.compose(doubler).apply(5) : "
                + doublePuisCarre.apply(5));
        System.out.println("String::length(\"Python\") : " + longueur.apply("Python")
                + ", Integer::parseInt(\"2026\") : " + convertir.apply("2026"));

        verifier(carrePuisDouble.apply(5) == 50,
                "Function : andThen (carre puis double) = 50");
        verifier(doublePuisCarre.apply(5) == 100,
                "Function : compose (double puis carre) = 100");
        verifier(longueur.apply("Python") == 6 && convertir.apply("2026") == 2026,
                "Function : references String::length et Integer::parseInt");
        verifier(identite.apply(7) == 7,
                "Function.identity() renvoie son argument");

        // BiFunction<T, U, R> : deux arguments
        BiFunction<Integer, Integer, Integer> somme = Integer::sum;
        BiFunction<Integer, Integer, Integer> comparer = Integer::compare;
        BiFunction<String, String, String> joindre = (a, b) -> a + " " + b;
        BiFunction<String, Integer, String> repeter =
                (texte, fois) -> texte.repeat(fois);
        System.out.println("somme.apply(3, 4) : " + somme.apply(3, 4));
        System.out.println("joindre.apply(\"Java\", \"21\") : "
                + joindre.apply("Java", "21"));
        System.out.println("repeter.apply(\"ab\", 3) : " + repeter.apply("ab", 3));

        verifier(somme.apply(3, 4) == 7 && comparer.apply(3, 5) < 0,
                "BiFunction : Integer::sum et Integer::compare");
        verifier(joindre.apply("Java", "21").equals("Java 21"),
                "BiFunction : lambda (a, b) -> a + \" \" + b");
        verifier(repeter.apply("ab", 3).equals("ababab"),
                "BiFunction : String.repeat");

        // Consumer<T> : action sans resultat (accept, andThen)
        List<String> recus = new ArrayList<>();
        Consumer<String> ajouter = recus::add;
        Consumer<String> ajouterMajuscules = s -> recus.add(s.toUpperCase(Locale.ROOT));
        Consumer<String> lesDeux = ajouter.andThen(ajouterMajuscules);
        lesDeux.accept("java");
        System.out.println("Consumer.andThen : " + recus);

        verifier(recus.equals(List.of("java", "JAVA")),
                "Consumer : andThen enchaine les deux traitements");

        // Supplier<T> : fournisseur sans argument (get)
        Supplier<List<String>> fabriqueListe = ArrayList::new;
        Supplier<String> salutation = () -> "Bonjour";
        List<String> nouvelleListe = fabriqueListe.get();
        nouvelleListe.add("Amina");
        System.out.println("Supplier : " + salutation.get()
                + ", liste=" + nouvelleListe);
        verifier(fabriqueListe.get().isEmpty() && salutation.get().equals("Bonjour"),
                "Supplier : reference de constructeur et lambda");

        // UnaryOperator<T> : cas particulier de Function<T, T>
        UnaryOperator<String> exclamation = s -> s + "!";
        UnaryOperator<Integer> doublerOp = n -> n * 2;
        UnaryOperator<String> majuscules = String::toUpperCase;
        System.out.println("UnaryOperator : " + exclamation.apply("Bravo")
                + ", " + doublerOp.apply(21) + ", " + majuscules.apply("sofia"));
        verifier(exclamation.apply("Bravo").equals("Bravo!")
                        && doublerOp.apply(21) == 42
                        && majuscules.apply("sofia").equals("SOFIA"),
                "UnaryOperator : lambda et reference de methode");

        // References de methode : instance liee, methode non liee, constructeur
        String prefixe = "Java ";
        Function<String, String> concatener = prefixe::concat;
        BiFunction<String, String, String> concatener2 = String::concat;
        Supplier<StringBuilder> fabriqueBuilder = StringBuilder::new;
        StringBuilder sb = fabriqueBuilder.get();
        sb.append("ok");
        System.out.println("prefixe::concat(\"21\") : " + concatener.apply("21")
                + " | String::concat(\"Java \", \"21\") : "
                + concatener2.apply("Java ", "21"));
        verifier(concatener.apply("21").equals("Java 21")
                        && concatener2.apply("Java ", "21").equals("Java 21"),
                "References de methode : instance liee et methode non liee");
        verifier(sb.toString().equals("ok") && sb.length() == 2,
                "Supplier : reference de constructeur StringBuilder::new");

        // Methode generique acceptant un Predicate et une Function
        List<String> transformes = transformer(
                List.of("Amina", "Youssef", "Sofia", "Amine"),
                nom -> nom.startsWith("A"),
                String::toUpperCase);
        System.out.println("transformer(...) : " + transformes);
        verifier(transformes.equals(List.of("AMINA", "AMINE")),
                "Methode generique acceptant Predicate et Function en parametres");
    }

    // ==================================================
    // 2. API STREAM
    // ==================================================
    static void apiStream() {
        System.out.println("\n=== 2. API STREAM ===");

        // --- Creation ---
        List<String> depuisOf = Stream.of("Amina", "Youssef", "Sofia").toList();
        int[] tableau = {3, 1, 2};
        int sommeTableau = Arrays.stream(tableau).sum();
        List<Data.Etudiant> depuisCollection = Data.etudiants_dict.stream().toList();
        List<Integer> puissances = Stream.iterate(1, n -> n * 2).limit(6).toList();
        List<String> repetitions = Stream.generate(() -> "x").limit(3).toList();
        int somme1a5 = IntStream.rangeClosed(1, 5).sum();
        List<Integer> entiers = IntStream.range(1, 5).boxed().toList();
        List<String> concatene = Stream.concat(
                Stream.of("Amina", "Sofia"), Stream.of("Youssef")).toList();
        System.out.println("Stream.of : " + depuisOf);
        System.out.println("Arrays.stream({3, 1, 2}).sum() : " + sommeTableau);
        System.out.println("Data.etudiants_dict.stream() : " + depuisCollection.size()
                + " etudiants");
        System.out.println("Stream.iterate(1, n -> n * 2).limit(6) : " + puissances);
        System.out.println("Stream.generate(() -> \"x\").limit(3) : " + repetitions);
        System.out.println("IntStream.rangeClosed(1, 5).sum() : " + somme1a5);
        System.out.println("IntStream.range(1, 5).boxed() : " + entiers);
        System.out.println("Stream.concat(...) : " + concatene);

        verifier(depuisOf.equals(List.of("Amina", "Youssef", "Sofia")),
                "Stream.of + toList");
        verifier(sommeTableau == 6 && depuisCollection.size() == 4,
                "Arrays.stream et Collection.stream");
        verifier(puissances.equals(List.of(1, 2, 4, 8, 16, 32)),
                "Stream.iterate + limit (flux infini borne)");
        verifier(repetitions.equals(List.of("x", "x", "x")),
                "Stream.generate + limit");
        verifier(somme1a5 == 15 && entiers.equals(List.of(1, 2, 3, 4)),
                "IntStream.rangeClosed / range + boxed");
        verifier(concatene.equals(List.of("Amina", "Sofia", "Youssef")),
                "Stream.concat");

        // --- Operations intermediaires ---
        List<String> admis = Data.etudiants_dict.stream()
                .filter(e -> e.moyenne_generale >= 14)
                .map(e -> e.nom)
                .toList();
        int sommeAges = Data.etudiants_dict.stream().mapToInt(e -> e.age).sum();
        int ageMax = Data.etudiants_dict.stream().mapToInt(e -> e.age).max().orElse(-1);
        int ageMin = Data.etudiants_dict.stream().mapToInt(e -> e.age).min().orElse(-1);
        List<String> mots = Stream.of("Python SQL", "Git Java")
                .flatMap(phrase -> Arrays.stream(phrase.split(" ")))
                .toList();
        List<String> distincts = Stream.of("SQL", "Python", "SQL", "Git", "Python")
                .distinct().sorted().toList();
        List<Integer> debut = Stream.of(1, 2, 3, 10, 4, 5)
                .takeWhile(n -> n < 5).toList();
        List<Integer> reste = Stream.of(1, 2, 3, 10, 4, 5)
                .dropWhile(n -> n < 5).toList();
        List<Integer> apres5 = Stream.iterate(1, n -> n + 1).skip(5).limit(3).toList();
        List<String> parMoyenne = Data.etudiants_dict.stream()
                .sorted(Comparator.comparingDouble(
                                (Data.Etudiant e) -> e.moyenne_generale)
                        .reversed().thenComparing(e -> e.nom))
                .map(e -> e.nom)
                .toList();
        System.out.println("filter + map (moyenne >= 14) : " + admis);
        System.out.println("mapToInt : somme ages=" + sommeAges
                + ", min=" + ageMin + ", max=" + ageMax);
        System.out.println("flatMap : " + mots);
        System.out.println("distinct + sorted : " + distincts);
        System.out.println("takeWhile (< 5) : " + debut
                + " | dropWhile (< 5) : " + reste);
        System.out.println("skip(5).limit(3) : " + apres5);
        System.out.println("sorted (moyenne desc, nom) : " + parMoyenne);

        verifier(admis.equals(List.of("Amina", "Sofia")),
                "filter + map + toList sur Data.etudiants_dict");
        verifier(sommeAges == 86 && ageMin == 20 && ageMax == 23,
                "mapToInt : sum / min / max des ages (86, 20, 23)");
        verifier(mots.equals(List.of("Python", "SQL", "Git", "Java")),
                "flatMap : aplatit deux phrases en mots");
        verifier(distincts.equals(List.of("Git", "Python", "SQL")),
                "distinct + sorted");
        verifier(debut.equals(List.of(1, 2, 3)) && reste.equals(List.of(10, 4, 5)),
                "takeWhile / dropWhile");
        verifier(apres5.equals(List.of(6, 7, 8)),
                "skip(5).limit(3) sur un flux infini");
        verifier(parMoyenne.equals(List.of("Sofia", "Amina", "Youssef", "Amine")),
                "sorted avec Comparator sur Data.etudiants_dict");

        // --- Lazyness : rien ne s'execute sans operation terminale ---
        List<String> trace = new ArrayList<>();
        Stream<String> paresseux = Stream.of("A", "B", "C", "D")
                .peek(trace::add)
                .limit(2);
        System.out.println("Trace avant l'operation terminale : " + trace);
        verifier(trace.isEmpty(),
                "Stream paresseux : aucun peek avant l'operation terminale");
        List<String> deuxPremiers = paresseux.toList();
        System.out.println("Apres toList() : " + deuxPremiers + ", trace=" + trace);
        verifier(deuxPremiers.equals(List.of("A", "B"))
                        && trace.equals(List.of("A", "B")),
                "limit(2) : seuls A et B traversent le pipeline (C, D jamais lus)");

        // --- Un stream ne se reutilise pas ---
        Stream<String> usageUnique = Stream.of("Amina", "Sofia");
        long compte = usageUnique.count();
        Throwable deuxiemeUsage = capturer(() -> usageUnique.count());
        System.out.println("Premier count : " + compte + " | deuxieme usage : "
                + deuxiemeUsage.getClass().getSimpleName());
        verifier(compte == 2 && deuxiemeUsage instanceof IllegalStateException,
                "Un stream consomme ne peut pas etre reutilise (IllegalStateException)");

        // --- Operations terminales ---
        int sommeReduce = Stream.of(1, 2, 3, 4).reduce(0, Integer::sum);
        Optional<Integer> produit = Stream.of(2, 3, 4).reduce((a, b) -> a * b);
        Optional<Data.Etudiant> premierAdmis = Data.etudiants_dict.stream()
                .filter(e -> e.moyenne_generale >= 14)
                .findFirst();
        Optional<Data.Etudiant> meilleur = Data.etudiants_dict.stream()
                .max(Comparator.comparingDouble((Data.Etudiant e) -> e.moyenne_generale));
        Optional<Data.Etudiant> moinsBon = Data.etudiants_dict.stream()
                .min(Comparator.comparingDouble((Data.Etudiant e) -> e.moyenne_generale));
        boolean tousAdmis = Data.etudiants_dict.stream()
                .allMatch(e -> e.moyenne_generale >= 10);
        boolean unAge23 = Data.etudiants_dict.stream().anyMatch(e -> e.age == 23);
        boolean aucunEchecSous5 = Data.etudiants_dict.stream()
                .noneMatch(e -> e.moyenne_generale < 5);
        StringBuilder journal = new StringBuilder();
        Stream.of("Amina", "Sofia").forEach(nom -> journal.append(nom).append(";"));
        System.out.println("reduce(0, Integer::sum) : " + sommeReduce
                + " | reduce((a, b) -> a * b) : " + produit);
        System.out.println("findFirst (moyenne >= 14) : "
                + premierAdmis.map(e -> e.nom).orElse("aucun"));
        System.out.println("max / min moyenne : "
                + meilleur.map(e -> e.nom).orElse("aucun") + " / "
                + moinsBon.map(e -> e.nom).orElse("aucun"));
        System.out.println("allMatch / anyMatch / noneMatch : "
                + tousAdmis + " / " + unAge23 + " / " + aucunEchecSous5);
        System.out.println("forEach : " + journal);

        verifier(sommeReduce == 10 && produit.orElse(0) == 24,
                "reduce : somme = 10 et produit = 24");
        verifier(premierAdmis.map(e -> e.nom).orElse("").equals("Amina"),
                "findFirst (premier etudiant avec moyenne >= 14)");
        verifier(meilleur.map(e -> e.nom).orElse("").equals("Sofia")
                        && moinsBon.map(e -> e.nom).orElse("").equals("Amine"),
                "max / min avec Comparator");
        verifier(tousAdmis && unAge23 && aucunEchecSous5,
                "allMatch / anyMatch / noneMatch");
        verifier(journal.toString().equals("Amina;Sofia;"),
                "forEach avec effet de bord (StringBuilder)");
    }

    // ==================================================
    // 3. COLLECTORS
    // ==================================================
    record Bulletin(String nom, String filiere, double moyenne) {
        Bulletin {
            if (nom == null || nom.isBlank()) {
                throw new IllegalArgumentException("Le nom ne peut pas etre vide.");
            }
            if (filiere == null || filiere.isBlank()) {
                throw new IllegalArgumentException("La filiere ne peut pas etre vide.");
            }
            if (!Double.isFinite(moyenne) || moyenne < 0 || moyenne > 20) {
                throw new IllegalArgumentException("Moyenne invalide : " + moyenne);
            }
            nom = nom.trim();
            filiere = filiere.trim();
        }
    }

    static List<Bulletin> bulletinsExemple() {
        return List.of(
                new Bulletin("Amina", "Informatique", 15.5),
                new Bulletin("Youssef", "Informatique", 13.8),
                new Bulletin("Sofia", "Mathematiques", 16.2),
                new Bulletin("Amine", "Physique", 11.4),
                new Bulletin("Nadia", "Informatique", 14.7));
    }

    static void collecteurs() {
        System.out.println("\n=== 3. COLLECTORS ===");

        List<Bulletin> bulletins = bulletinsExemple();

        List<String> nomsAdmis = bulletins.stream()
                .filter(b -> b.moyenne() >= SEUIL_ADMISSION)
                .map(Bulletin::nom)
                .sorted()
                .collect(Collectors.toList());
        Set<String> competences = Stream.of("Python", "SQL", "Python", "Git")
                .collect(Collectors.toSet());
        TreeSet<String> competencesTriees = Stream.of("Python", "SQL", "Python", "Git")
                .collect(Collectors.toCollection(TreeSet::new));
        Map<String, Double> moyennesParNom = Data.etudiants_dict.stream()
                .collect(Collectors.toMap(
                        e -> e.nom,
                        e -> e.moyenne_generale,
                        (a, b) -> a,
                        TreeMap::new));
        String nomsJoint = Data.etudiants_dict.stream()
                .map(e -> e.nom)
                .sorted()
                .collect(Collectors.joining(", ", "[", "]"));
        long effectif = Data.etudiants_dict.stream().collect(Collectors.counting());
        double sommeMoyennes = Data.etudiants_dict.stream()
                .collect(Collectors.summingDouble(e -> e.moyenne_generale));
        double moyenneMoyennes = Data.etudiants_dict.stream()
                .collect(Collectors.averagingDouble(e -> e.moyenne_generale));
        DoubleSummaryStatistics stats = Data.etudiants_dict.stream()
                .collect(Collectors.summarizingDouble(e -> e.moyenne_generale));

        System.out.println("toList (admis tries) : " + nomsAdmis);
        System.out.println("toSet (HashSet) : taille=" + competences.size()
                + ", contains(Python)=" + competences.contains("Python"));
        System.out.println("toCollection(TreeSet) : " + competencesTriees);
        System.out.println("toMap (TreeMap nom -> moyenne) : " + moyennesParNom);
        System.out.println("joining : " + nomsJoint);
        System.out.println("counting : " + effectif
                + " | summingDouble : " + fmt(sommeMoyennes)
                + " | averagingDouble : " + fmt(moyenneMoyennes));
        System.out.println("summarizingDouble : count=" + stats.getCount()
                + ", min=" + fmt(stats.getMin()) + ", max=" + fmt(stats.getMax())
                + ", somme=" + fmt(stats.getSum())
                + ", moyenne=" + fmt(stats.getAverage()));

        verifier(nomsAdmis.equals(List.of("Amina", "Nadia", "Sofia", "Youssef")),
                "Collectors.toList : admis (>= 12) tries");
        verifier(competences.size() == 3 && competences.contains("Python"),
                "Collectors.toSet : doublons supprimes");
        verifier(competencesTriees.equals(
                        new TreeSet<>(List.of("Git", "Python", "SQL"))),
                "Collectors.toCollection(TreeSet::new) : ensemble trie");
        verifier(moyennesParNom instanceof TreeMap
                        && proche(moyennesParNom.get("Sofia"), 16.2)
                        && proche(moyennesParNom.get("Amine"), 11.4),
                "Collectors.toMap : Map triee nom -> moyenne");
        verifier(nomsJoint.equals("[Amina, Amine, Sofia, Youssef]"),
                "Collectors.joining avec prefixe, suffixe et separateur");
        verifier(effectif == 4 && proche(sommeMoyennes, 56.9)
                        && proche(moyenneMoyennes, 14.225),
                "counting / summingDouble / averagingDouble");
        verifier(stats.getCount() == 4 && proche(stats.getMin(), 11.4)
                        && proche(stats.getMax(), 16.2)
                        && proche(stats.getAverage(), 14.225),
                "summarizingDouble : DoubleSummaryStatistics");

        // groupingBy avec downstream : comptage, moyenne, noms
        Map<String, Long> effectifParFiliere = bulletins.stream()
                .collect(Collectors.groupingBy(
                        Bulletin::filiere, TreeMap::new, Collectors.counting()));
        Map<String, Double> moyenneParFiliere = bulletins.stream()
                .collect(Collectors.groupingBy(
                        Bulletin::filiere,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.averagingDouble(Bulletin::moyenne),
                                v -> Math.round(v * 100.0) / 100.0)));
        Map<String, List<String>> nomsParFiliere = bulletins.stream()
                .collect(Collectors.groupingBy(
                        Bulletin::filiere,
                        TreeMap::new,
                        Collectors.mapping(Bulletin::nom, Collectors.toList())));
        Map<String, String> nomsJointParFiliere = bulletins.stream()
                .collect(Collectors.groupingBy(
                        Bulletin::filiere,
                        TreeMap::new,
                        Collectors.mapping(Bulletin::nom, Collectors.joining(", "))));
        System.out.println("groupingBy + counting : " + effectifParFiliere);
        System.out.println("groupingBy + averagingDouble (arrondi) : " + moyenneParFiliere);
        System.out.println("groupingBy + mapping(toList) : " + nomsParFiliere);
        System.out.println("groupingBy + mapping(joining) : " + nomsJointParFiliere);

        verifier(effectifParFiliere.equals(
                        Map.of("Informatique", 3L, "Mathematiques", 1L, "Physique", 1L))
                        && effectifParFiliere instanceof TreeMap,
                "groupingBy + counting : effectif par filiere");
        verifier(proche(moyenneParFiliere.get("Informatique"), 14.67)
                        && proche(moyenneParFiliere.get("Mathematiques"), 16.2)
                        && proche(moyenneParFiliere.get("Physique"), 11.4),
                "groupingBy + averagingDouble : moyenne par filiere");
        verifier(nomsParFiliere.get("Informatique")
                        .equals(List.of("Amina", "Youssef", "Nadia")),
                "groupingBy + mapping(toList) : noms par filiere");
        verifier(nomsJointParFiliere.get("Informatique").equals("Amina, Youssef, Nadia")
                        && nomsJointParFiliere.get("Physique").equals("Amine"),
                "groupingBy + mapping(joining) : noms joints par filiere");

        // partitioningBy : deux groupes (true / false)
        Map<Boolean, List<Bulletin>> partition = bulletins.stream()
                .collect(Collectors.partitioningBy(
                        b -> b.moyenne() >= SEUIL_ADMISSION));
        Map<Boolean, Long> partitionComptee = bulletins.stream()
                .collect(Collectors.partitioningBy(
                        b -> b.moyenne() >= SEUIL_ADMISSION, Collectors.counting()));
        List<String> admisNoms = partition.get(true).stream()
                .map(Bulletin::nom).toList();
        List<String> refusesNoms = partition.get(false).stream()
                .map(Bulletin::nom).toList();
        System.out.println("partitioningBy >= 12 : admis=" + admisNoms
                + ", refuses=" + refusesNoms);
        System.out.println("partitioningBy + counting : true="
                + partitionComptee.get(true) + ", false=" + partitionComptee.get(false));

        verifier(admisNoms.equals(List.of("Amina", "Youssef", "Sofia", "Nadia"))
                        && refusesNoms.equals(List.of("Amine")),
                "partitioningBy : groupe admis / refuse");
        verifier(partitionComptee.get(true) == 4L && partitionComptee.get(false) == 1L,
                "partitioningBy + counting : 4 admis, 1 refuse");
    }

    // ==================================================
    // 4. OPTIONAL
    // ==================================================
    static Optional<Double> parserDouble(String texte) {
        if (texte == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Double.parseDouble(texte.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    static void optional() {
        System.out.println("\n=== 4. OPTIONAL ===");

        Optional<String> present = Optional.of("Amina");
        Optional<String> vide = Optional.empty();
        Optional<String> nullableVide = Optional.ofNullable(null);
        Optional<String> nullablePlein = Optional.ofNullable("Git");
        Throwable ofNull = capturer(() -> Optional.<String>of(null));
        System.out.println("Optional.of(\"Amina\") : " + present
                + ", present=" + present.isPresent() + ", vide=" + present.isEmpty());
        System.out.println("Optional.ofNullable(null) : " + nullableVide
                + " | ofNullable(\"Git\") : " + nullablePlein);
        System.out.println("Optional.of(null) : " + ofNull.getClass().getSimpleName());

        verifier(present.isPresent() && present.get().equals("Amina") && !present.isEmpty(),
                "Optional.of : present / get / isPresent");
        verifier(vide.isEmpty() && nullableVide.isEmpty() && nullablePlein.isPresent(),
                "Optional.empty et Optional.ofNullable");
        verifier(ofNull instanceof NullPointerException,
                "Optional.of(null) leve NullPointerException");

        // map / filter / flatMap
        Optional<String> majuscule = Optional.of("amina").map(String::toUpperCase);
        Optional<String> videMappe = Optional.<String>empty().map(String::toUpperCase);
        Optional<Integer> filtre = Optional.of(15).filter(n -> n >= 10);
        Optional<Integer> filtreVide = Optional.of(8).filter(n -> n >= 10);
        Optional<Double> note = parserDouble(" 15.5 ");
        Optional<Double> noteInvalide = parserDouble("abc");
        double noteOuDefaut = Optional.of("abc")
                .flatMap(day7_ex::parserDouble)
                .orElse(-1.0);
        System.out.println("map(String::toUpperCase) : " + majuscule
                + " | sur vide : " + videMappe);
        System.out.println("filter(n -> n >= 10) : " + filtre
                + " | 8 -> " + filtreVide);
        System.out.println("flatMap(parserDouble) : \" 15.5 \" -> " + note
                + ", \"abc\" -> " + noteInvalide);
        verifier(majuscule.orElse("").equals("AMINA") && videMappe.isEmpty(),
                "map : transformation si present, vide propage");
        verifier(filtre.orElse(0) == 15 && filtreVide.isEmpty(),
                "filter : conserve ou vide selon le predicat");
        verifier(note.orElse(-1.0) == 15.5 && noteInvalide.isEmpty(),
                "flatMap : parserDouble renvoie Optional<Double>");
        verifier(noteOuDefaut == -1.0,
                "flatMap + orElse : valeur par defaut si le parsing echoue");

        // orElse / orElseGet / orElseThrow
        int[] compteur = {0};
        Supplier<Double> fournisseur = () -> {
            compteur[0]++;
            return 0.0;
        };
        double avecPresent = Optional.of(12.5).orElseGet(fournisseur);
        double avecVide = Optional.<Double>empty().orElseGet(fournisseur);
        Throwable absent = capturer(() -> Optional.<String>empty()
                .orElseThrow(() -> new IllegalStateException("valeur absente")));
        String valeurPresente = Optional.of("ok").orElseThrow();
        System.out.println("orElseGet : present=" + avecPresent + ", vide=" + avecVide
                + ", appels du supplier=" + compteur[0]);
        System.out.println("orElseThrow sur vide : " + absent.getClass().getSimpleName()
                + " - " + absent.getMessage() + " | sur present : " + valeurPresente);
        verifier(avecPresent == 12.5 && avecVide == 0.0 && compteur[0] == 1,
                "orElseGet : le Supplier n'est appele que si l'Optional est vide");
        verifier(absent instanceof IllegalStateException
                        && absent.getMessage().equals("valeur absente")
                        && valeurPresente.equals("ok"),
                "orElseThrow : exception fournie ou valeur presente");

        // ifPresent / ifPresentOrElse
        StringBuilder journal = new StringBuilder();
        Optional.of("Amina").ifPresent(n -> journal.append("present:").append(n));
        Optional.<String>empty().ifPresentOrElse(
                n -> journal.append("present:").append(n),
                () -> journal.append("absent"));
        System.out.println("ifPresent / ifPresentOrElse : " + journal);
        verifier(journal.toString().equals("present:Aminaabsent"),
                "ifPresent et ifPresentOrElse");

        // Optional.stream : integration dans un pipeline Stream
        List<String> presents = Stream.of(
                        Optional.of("Amina"), Optional.<String>empty(), Optional.of("Sofia"))
                .flatMap(Optional::stream)
                .toList();
        System.out.println("Optional.stream : " + presents);
        verifier(presents.equals(List.of("Amina", "Sofia")),
                "Optional.stream : ignore les vides dans un Stream");

        // Optional + Stream + findFirst sur le fil rouge
        String premierS = Data.etudiants_dict.stream()
                .filter(e -> e.nom.startsWith("S"))
                .findFirst()
                .map(e -> e.nom + " " + fmt(e.moyenne_generale))
                .orElse("aucun");
        System.out.println("findFirst + map + orElse : " + premierS);
        verifier(premierS.equals("Sofia 16.20"),
                "findFirst / map / orElse sur Data.etudiants_dict");
    }

    // ==================================================
    // 5. JAVA MODERNE : ENUM, RECORD, SEALED, PATTERN MATCHING
    // ==================================================
    enum Mention {
        TRES_BIEN(16, "Tres bien"),
        BIEN(14, "Bien"),
        ASSEZ_BIEN(12, "Assez bien"),
        PASSABLE(10, "Passable"),
        INSUFFISANT(0, "Insuffisant");

        private final double seuil;
        private final String libelle;

        Mention(double seuil, String libelle) {
            this.seuil = seuil;
            this.libelle = libelle;
        }

        double seuil() {
            return seuil;
        }

        String libelle() {
            return libelle;
        }

        static Mention pourMoyenne(double moyenne) {
            for (Mention mention : values()) {
                if (moyenne >= mention.seuil) {
                    return mention;
                }
            }
            return INSUFFISANT;
        }
    }

    static String conseil(Mention mention) {
        return switch (mention) {
            case TRES_BIEN, BIEN -> "Continuer sur cette lancee";
            case ASSEZ_BIEN -> "Consolider les acquis";
            case PASSABLE -> "Travailler les fondamentaux";
            case INSUFFISANT -> "Remediation necessaire";
        };
    }

    sealed interface Forme permits Cercle, Rectangle, Triangle {
        double aire();

        double perimetre();
    }

    record Cercle(double rayon) implements Forme {
        Cercle {
            if (!Double.isFinite(rayon) || rayon <= 0) {
                throw new IllegalArgumentException("Rayon invalide : " + rayon);
            }
        }

        @Override
        public double aire() {
            return Math.PI * rayon * rayon;
        }

        @Override
        public double perimetre() {
            return 2 * Math.PI * rayon;
        }
    }

    record Rectangle(double largeur, double hauteur) implements Forme {
        Rectangle {
            if (!Double.isFinite(largeur) || largeur <= 0
                    || !Double.isFinite(hauteur) || hauteur <= 0) {
                throw new IllegalArgumentException("Dimensions invalides.");
            }
        }

        @Override
        public double aire() {
            return largeur * hauteur;
        }

        @Override
        public double perimetre() {
            return 2 * (largeur + hauteur);
        }
    }

    record Triangle(double a, double b, double c) implements Forme {
        Triangle {
            if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(c)
                    || a <= 0 || b <= 0 || c <= 0) {
                throw new IllegalArgumentException("Cotes invalides.");
            }
            if (a + b <= c || a + c <= b || b + c <= a) {
                throw new IllegalArgumentException(
                        "Inegalite triangulaire non respectee.");
            }
        }

        @Override
        public double aire() {
            double demiPerimetre = perimetre() / 2.0;
            return Math.sqrt(demiPerimetre * (demiPerimetre - a)
                    * (demiPerimetre - b) * (demiPerimetre - c));
        }

        @Override
        public double perimetre() {
            return a + b + c;
        }
    }

    static double aireAvecSwitch(Forme forme) {
        return switch (forme) {
            case Cercle c -> c.aire();
            case Rectangle r -> r.aire();
            case Triangle t -> t.aire();
        };
    }

    static double perimetreAvecSwitch(Forme forme) {
        return switch (forme) {
            case Cercle c -> c.perimetre();
            case Rectangle r -> r.perimetre();
            case Triangle t -> t.perimetre();
        };
    }

    static String decrire(Forme forme) {
        return switch (forme) {
            case Cercle c -> "Cercle de rayon " + fmt(c.rayon());
            case Rectangle r when r.largeur() == r.hauteur() ->
                    "Carre de cote " + fmt(r.largeur());
            case Rectangle r -> "Rectangle " + fmt(r.largeur())
                    + " x " + fmt(r.hauteur());
            case Triangle t -> "Triangle de cotes " + fmt(t.a())
                    + ", " + fmt(t.b()) + ", " + fmt(t.c());
        };
    }

    static void javaModerne() {
        System.out.println("\n=== 5. JAVA MODERNE : ENUM, RECORD, SEALED, PATTERN MATCHING ===");

        // Enum avec champs, constructeur et methodes
        Mention m1 = Mention.pourMoyenne(16.6);
        Mention m2 = Mention.pourMoyenne(14.75);
        Mention m3 = Mention.pourMoyenne(12.9);
        Mention m4 = Mention.pourMoyenne(9.7);
        System.out.println("Mention.pourMoyenne(16.6) : " + m1 + " (" + m1.libelle()
                + ", seuil " + fmt(m1.seuil()) + ")");
        System.out.println("Mentions : 14.75 -> " + m2.libelle()
                + ", 12.9 -> " + m3.libelle() + ", 9.7 -> " + m4.libelle());
        System.out.println("values() : " + Arrays.toString(Mention.values()));
        System.out.println("valueOf(\"BIEN\") : " + Mention.valueOf("BIEN")
                + ", ordinal=" + Mention.BIEN.ordinal());
        System.out.println("conseil(BIEN) : " + conseil(Mention.BIEN)
                + " | conseil(INSUFFISANT) : " + conseil(Mention.INSUFFISANT));

        verifier(Mention.values().length == 5, "Enum Mention : 5 constantes");
        verifier(m1 == Mention.TRES_BIEN && m2 == Mention.BIEN
                        && m3 == Mention.ASSEZ_BIEN && m4 == Mention.INSUFFISANT,
                "Enum Mention : pourMoyenne place correctement les seuils");
        verifier(Mention.pourMoyenne(10).name().equals("PASSABLE")
                        && Mention.pourMoyenne(0).name().equals("INSUFFISANT"),
                "Enum Mention : bornes PASSABLE (10) et INSUFFISANT (0)");
        verifier(Mention.valueOf("BIEN") == Mention.BIEN
                        && Mention.BIEN.ordinal() == 1
                        && Mention.BIEN.seuil() == 14.0
                        && Mention.BIEN.libelle().equals("Bien"),
                "Enum : valueOf, ordinal, champs et accesseurs");
        verifier(conseil(Mention.TRES_BIEN).equals("Continuer sur cette lancee")
                        && conseil(Mention.INSUFFISANT).equals("Remediation necessaire"),
                "Switch expression sur un enum (exhaustif)");

        // Record avec constructeur compact : validation + normalisation
        Bulletin valide = new Bulletin("  Amina  ", " Informatique ", 15.5);
        Bulletin memeValeur = new Bulletin("Amina", "Informatique", 15.5);
        System.out.println("Bulletin valide : " + valide + " | nom=\"" + valide.nom()
                + "\", filiere=\"" + valide.filiere() + "\", moyenne=" + valide.moyenne());
        System.out.println("new Bulletin(\"Amina\", ...).equals(valide) : "
                + memeValeur.equals(valide));
        Throwable nomVide = capturer(() -> new Bulletin("   ", "Informatique", 12.0));
        Throwable filiereVide = capturer(() -> new Bulletin("Amina", "", 12.0));
        Throwable moyenneTropGrande = capturer(() -> new Bulletin("Amina", "Info", 20.5));
        Throwable moyenneNaN = capturer(() -> new Bulletin("Amina", "Info", Double.NaN));
        System.out.println("Validations du record : nom="
                + nomVide.getClass().getSimpleName() + ", filiere="
                + filiereVide.getClass().getSimpleName() + ", moyenne="
                + moyenneTropGrande.getClass().getSimpleName() + ", NaN="
                + moyenneNaN.getClass().getSimpleName());

        verifier(valide.nom().equals("Amina") && valide.filiere().equals("Informatique")
                        && valide.moyenne() == 15.5,
                "Record Bulletin : constructeur compact (trim) et accesseurs");
        verifier(memeValeur.equals(valide) && memeValeur.hashCode() == valide.hashCode(),
                "Record : equals / hashCode generes automatiquement");
        verifier(nomVide instanceof IllegalArgumentException
                        && filiereVide instanceof IllegalArgumentException
                        && moyenneTropGrande instanceof IllegalArgumentException
                        && moyenneNaN instanceof IllegalArgumentException,
                "Record Bulletin : validations du constructeur compact");
        verifier(capturer(() -> new Bulletin("Amina", "Info", -1.0))
                        instanceof IllegalArgumentException,
                "Record Bulletin : moyenne negative refusee");

        // Sealed interface + switch expression avec pattern matching
        List<Forme> formes = List.of(
                new Cercle(1),
                new Rectangle(3, 4),
                new Rectangle(5, 5),
                new Triangle(3, 4, 5));
        for (Forme forme : formes) {
            System.out.println("  " + decrire(forme)
                    + " | aire=" + fmt(aireAvecSwitch(forme))
                    + " | perimetre=" + fmt(perimetreAvecSwitch(forme)));
        }
        double aireTotale = formes.stream().mapToDouble(day7_ex::aireAvecSwitch).sum();
        double perimetreTotal = formes.stream()
                .mapToDouble(day7_ex::perimetreAvecSwitch).sum();
        System.out.println("Aire totale : " + fmt(aireTotale)
                + " | perimetre total : " + fmt(perimetreTotal));

        verifier(Forme.class.isSealed()
                        && Forme.class.getPermittedSubclasses().length == 3,
                "Sealed interface Forme : 3 sous-types autorises");
        verifier(proche(aireAvecSwitch(new Cercle(1)), Math.PI)
                        && proche(perimetreAvecSwitch(new Cercle(1)), 2 * Math.PI),
                "Switch pattern matching : Cercle (aire pi, perimetre 2*pi)");
        verifier(aireAvecSwitch(new Rectangle(3, 4)) == 12.0
                        && perimetreAvecSwitch(new Rectangle(3, 4)) == 14.0,
                "Switch pattern matching : Rectangle 3 x 4 (aire 12, perimetre 14)");
        verifier(proche(aireAvecSwitch(new Triangle(3, 4, 5)), 6.0)
                        && perimetreAvecSwitch(new Triangle(3, 4, 5)) == 12.0,
                "Switch pattern matching : Triangle 3-4-5 (aire 6, perimetre 12)");
        verifier(decrire(new Cercle(2)).equals("Cercle de rayon 2.00")
                        && decrire(new Rectangle(5, 5)).equals("Carre de cote 5.00")
                        && decrire(new Rectangle(3, 4)).equals("Rectangle 3.00 x 4.00")
                        && decrire(new Triangle(3, 4, 5))
                                .equals("Triangle de cotes 3.00, 4.00, 5.00"),
                "Switch expression : clause when (carre vs rectangle) et descriptions");
        verifier(proche(aireTotale, Math.PI + 12 + 25 + 6)
                        && proche(perimetreTotal, 2 * Math.PI + 14 + 20 + 12),
                "Stream + switch pattern matching : totaux des aires et perimetres");

        // Record patterns dans instanceof (Java 21)
        Object objet = new Rectangle(3, 4);
        String resultatPattern = "aucun";
        if (objet instanceof Rectangle(double largeur, double hauteur)) {
            resultatPattern = "Rectangle " + fmt(largeur) + " x " + fmt(hauteur);
        }
        System.out.println("Record pattern instanceof : " + resultatPattern);
        verifier(resultatPattern.equals("Rectangle 3.00 x 4.00"),
                "Record pattern : instanceof Rectangle(double l, double h)");

        verifier(capturer(() -> new Cercle(0)) instanceof IllegalArgumentException
                        && capturer(() -> new Rectangle(-1, 2))
                                instanceof IllegalArgumentException,
                "Cercle / Rectangle : dimensions strictement positives");
        verifier(capturer(() -> new Triangle(1, 2, 3)) instanceof IllegalArgumentException
                        && capturer(() -> new Triangle(1, 1, 5))
                                instanceof IllegalArgumentException,
                "Triangle : inegalite triangulaire verifiee");
    }

    // ==================================================
    // 6. E/S MODERNES (java.nio.file)
    // ==================================================
    record LigneEtudiant(int id, String nom, int age, double moyenne) {
    }

    static void entreesSorties() throws Exception {
        System.out.println("\n=== 6. E/S MODERNES (java.nio.file) ===");

        // --- Lecture en lecture seule du CSV suivi (aucune ecriture) ---
        Path csv = Path.of("sauvegarde", "csv", "etudiants_dict.csv");
        System.out.println("Fichier CSV : " + csv + " | existe=" + Files.exists(csv)
                + " | lisible=" + Files.isReadable(csv));
        verifier(Files.exists(csv) && Files.isReadable(csv) && Files.isRegularFile(csv),
                "CSV suivi accessible en lecture (sauvegarde/csv/etudiants_dict.csv)");

        List<String> lignesCsv = Files.readAllLines(csv, StandardCharsets.UTF_8);
        String contenuCsv = Files.readString(csv, StandardCharsets.UTF_8);
        verifier(lignesCsv.size() == 5
                        && lignesCsv.get(0).equals("id,nom,age,moyenne_generale")
                        && lignesCsv.get(4).equals("4,Amine,23,11.4"),
                "Files.readAllLines : en-tete + 4 lignes d'etudiants");
        verifier(contenuCsv.contains("Sofia,21,16.2")
                        && contenuCsv.contains("Amina,20,15.5"),
                "Files.readString : lecture du contenu complet");

        List<LigneEtudiant> etudiantsCsv = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            String entete = reader.readLine();
            if (!"id,nom,age,moyenne_generale".equals(entete)) {
                throw new IOException("En-tete CSV inattendu : " + entete);
            }
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                if (ligne.isBlank()) {
                    continue;
                }
                String[] champs = ligne.split(",");
                etudiantsCsv.add(new LigneEtudiant(
                        Integer.parseInt(champs[0]),
                        champs[1],
                        Integer.parseInt(champs[2]),
                        Double.parseDouble(champs[3])));
            }
        }
        System.out.println("Etudiants parses depuis le CSV : " + etudiantsCsv);
        verifier(etudiantsCsv.equals(List.of(
                        new LigneEtudiant(1, "Amina", 20, 15.5),
                        new LigneEtudiant(2, "Youssef", 22, 13.8),
                        new LigneEtudiant(3, "Sofia", 21, 16.2),
                        new LigneEtudiant(4, "Amine", 23, 11.4))),
                "BufferedReader + try-with-resources : parsing du CSV en records");
        double sommeCsv = etudiantsCsv.stream()
                .mapToDouble(LigneEtudiant::moyenne).sum();
        verifier(proche(sommeCsv, 56.9),
                "Stream sur les records issus du CSV : somme des moyennes = 56.9");

        // --- Ecriture / lecture dans un dossier temporaire hors depot ---
        Path dossier = Files.createTempDirectory("java50-day7-");
        System.out.println("Dossier temporaire cree (prefixe java50-day7-, chemin aleatoire non affiche)");
        verifier(dossier.isAbsolute() && Files.isDirectory(dossier)
                        && dossier.getFileName().toString().startsWith("java50-day7-"),
                "Files.createTempDirectory : dossier temporaire hors depot");
        try {
            Path fichier = dossier.resolve("bulletin.txt");
            Files.writeString(fichier,
                    "Premiere ligne\nDeuxieme ligne\n", StandardCharsets.UTF_8);
            String contenu = Files.readString(fichier, StandardCharsets.UTF_8);
            List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);
            System.out.println("Files.writeString / readString : "
                    + contenu.replace("\n", " | "));
            verifier(contenu.equals("Premiere ligne\nDeuxieme ligne\n")
                            && lignes.equals(List.of("Premiere ligne", "Deuxieme ligne")),
                    "Files.writeString + readString / readAllLines");

            Path journalPath = dossier.resolve("journal.txt");
            try (BufferedWriter writer = Files.newBufferedWriter(
                    journalPath, StandardCharsets.UTF_8)) {
                writer.write("ligne 1");
                writer.newLine();
                writer.write("ligne 2");
            }
            List<String> journal = Files.readAllLines(journalPath, StandardCharsets.UTF_8);
            System.out.println("BufferedWriter (try-with-resources) : " + journal);
            verifier(journal.equals(List.of("ligne 1", "ligne 2")),
                    "BufferedWriter + newLine : deux lignes ecrites et relues");

            Path copie = dossier.resolve("bulletin-copie.txt");
            Files.copy(fichier, copie, StandardCopyOption.REPLACE_EXISTING);
            Path deplace = dossier.resolve("bulletin-deplace.txt");
            Files.move(copie, deplace, StandardCopyOption.REPLACE_EXISTING);
            verifier(!Files.exists(copie) && Files.exists(deplace)
                            && Files.size(deplace) == Files.size(fichier),
                    "Files.copy puis Files.move (REPLACE_EXISTING)");
            verifier(Files.isRegularFile(deplace) && Files.isReadable(deplace)
                            && Files.isWritable(deplace),
                    "Files.isRegularFile / isReadable / isWritable");

            long nbFichiers;
            try (Stream<Path> fichiers = Files.list(dossier)) {
                nbFichiers = fichiers.filter(Files::isRegularFile).count();
            }
            System.out.println("Fichiers dans le dossier temporaire : " + nbFichiers);
            verifier(nbFichiers == 3,
                    "Files.list : 3 fichiers presents dans le dossier temporaire");
        } finally {
            // Nettoyage complet : fichiers puis dossier (rien ne reste)
            if (Files.exists(dossier)) {
                try (Stream<Path> chemins = Files.walk(dossier)) {
                    chemins.sorted(Comparator.reverseOrder()).forEach(chemin -> {
                        try {
                            Files.deleteIfExists(chemin);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    });
                }
            }
        }
        System.out.println("Dossier temporaire supprime ? " + !Files.exists(dossier));
        verifier(!Files.exists(dossier),
                "finally : dossier temporaire et fichiers supprimes");
    }

    // ==================================================
    // 7. MINI-PROJET : PIPELINE D'ANALYSE ET RAPPORT JSON
    // ==================================================
    static String construireRapportJson(List<Bulletin> bulletins) {
        long nombre = bulletins.size();
        double moyenneGenerale = bulletins.stream()
                .collect(Collectors.averagingDouble(Bulletin::moyenne));
        String admis = bulletins.stream()
                .filter(b -> b.moyenne() >= SEUIL_ADMISSION)
                .map(Bulletin::nom)
                .sorted()
                .map(nom -> "\"" + nom + "\"")
                .collect(Collectors.joining(", "));
        String nonAdmis = bulletins.stream()
                .filter(b -> b.moyenne() < SEUIL_ADMISSION)
                .map(Bulletin::nom)
                .sorted()
                .map(nom -> "\"" + nom + "\"")
                .collect(Collectors.joining(", "));
        String meilleur = bulletins.stream()
                .min(Comparator.comparingDouble(Bulletin::moyenne)
                        .reversed()
                        .thenComparing(Bulletin::nom))
                .map(Bulletin::nom)
                .orElse("aucun");
        String lignes = bulletins.stream()
                .sorted(Comparator.comparing(Bulletin::nom))
                .map(b -> String.format(Locale.US,
                        "    {\"nom\": \"%s\", \"filiere\": \"%s\", "
                                + "\"moyenne\": %.2f, \"mention\": \"%s\"}",
                        b.nom(), b.filiere(), b.moyenne(),
                        Mention.pourMoyenne(b.moyenne()).name()))
                .collect(Collectors.joining(",\n"));
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"nom\": \"Promotion Java 2026\",\n");
        json.append("  \"nombre_etudiants\": ").append(nombre).append(",\n");
        json.append(String.format(Locale.US,
                "  \"moyenne_generale\": %.2f,\n", moyenneGenerale));
        json.append("  \"admis\": [").append(admis).append("],\n");
        json.append("  \"non_admis\": [").append(nonAdmis).append("],\n");
        json.append("  \"meilleur\": \"").append(meilleur).append("\",\n");
        json.append("  \"etudiants\": [\n");
        if (!lignes.isEmpty()) {
            json.append(lignes).append("\n");
        }
        json.append("  ]\n");
        json.append("}");
        return json.toString();
    }

    static void miniProjet() throws Exception {
        System.out.println("\n=== 7. MINI-PROJET : PIPELINE D'ANALYSE ET RAPPORT JSON ===");

        List<Bulletin> bulletins = bulletinsExemple();

        long nombre = bulletins.size();
        double moyenneGenerale = bulletins.stream()
                .collect(Collectors.averagingDouble(Bulletin::moyenne));
        List<Bulletin> classement = bulletins.stream()
                .sorted(Comparator.comparingDouble(Bulletin::moyenne)
                        .reversed()
                        .thenComparing(Bulletin::nom))
                .toList();
        List<String> admis = bulletins.stream()
                .filter(b -> b.moyenne() >= SEUIL_ADMISSION)
                .map(Bulletin::nom)
                .sorted()
                .toList();
        List<String> nonAdmis = bulletins.stream()
                .filter(b -> b.moyenne() < SEUIL_ADMISSION)
                .map(Bulletin::nom)
                .sorted()
                .toList();
        Optional<Bulletin> meilleur = bulletins.stream()
                .min(Comparator.comparingDouble(Bulletin::moyenne)
                        .reversed()
                        .thenComparing(Bulletin::nom));
        List<String> filieres = bulletins.stream()
                .map(Bulletin::filiere)
                .distinct()
                .sorted()
                .toList();
        Map<Mention, Long> repartition = bulletins.stream()
                .collect(Collectors.groupingBy(
                        b -> Mention.pourMoyenne(b.moyenne()),
                        () -> new EnumMap<Mention, Long>(Mention.class),
                        Collectors.counting()));
        Map<String, Double> moyenneParFiliere = bulletins.stream()
                .collect(Collectors.groupingBy(
                        Bulletin::filiere,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.averagingDouble(Bulletin::moyenne),
                                v -> Math.round(v * 100.0) / 100.0)));
        Map<String, Optional<Bulletin>> meilleurParFiliere = bulletins.stream()
                .collect(Collectors.groupingBy(
                        Bulletin::filiere,
                        TreeMap::new,
                        Collectors.maxBy(
                                Comparator.comparingDouble(Bulletin::moyenne))));

        System.out.println("Nombre d'etudiants : " + nombre);
        System.out.println("Moyenne generale : " + fmt(moyenneGenerale));
        for (int i = 0; i < classement.size(); i++) {
            Bulletin b = classement.get(i);
            System.out.println("  " + (i + 1) + ". " + b.nom() + " (" + b.filiere()
                    + ") : " + fmt(b.moyenne()) + " -> "
                    + Mention.pourMoyenne(b.moyenne()).libelle());
        }
        System.out.println("Admis : " + admis + " | non admis : " + nonAdmis);
        System.out.println("Meilleur etudiant : "
                + meilleur.map(b -> b.nom() + " (" + fmt(b.moyenne()) + ")")
                        .orElse("aucun"));
        System.out.println("Filieres distinctes (triees) : " + filieres);
        System.out.println("Repartition par mention : " + repartition);
        System.out.println("Moyenne par filiere : " + moyenneParFiliere);
        System.out.println("Meilleur par filiere : " + meilleurParFiliere.entrySet()
                .stream()
                .map(e -> e.getKey() + "="
                        + e.getValue().map(Bulletin::nom).orElse("aucun"))
                .collect(Collectors.joining(", ")));

        verifier(nombre == 5 && proche(moyenneGenerale, 14.32),
                "Mini-projet : 5 etudiants, moyenne generale = 14.32");
        verifier(classement.stream().map(Bulletin::nom).toList()
                        .equals(List.of("Sofia", "Amina", "Nadia", "Youssef", "Amine")),
                "Mini-projet : classement complet (moyenne desc, nom)");
        verifier(admis.equals(List.of("Amina", "Nadia", "Sofia", "Youssef"))
                        && nonAdmis.equals(List.of("Amine")),
                "Mini-projet : admis (>= 12) et non admis tries");
        verifier(meilleur.map(Bulletin::nom).orElse("").equals("Sofia"),
                "Mini-projet : meilleur etudiant = Sofia (Optional)");
        verifier(filieres.equals(List.of("Informatique", "Mathematiques", "Physique")),
                "Mini-projet : filieres distinctes triees");
        verifier(repartition.get(Mention.TRES_BIEN) == 1L
                        && repartition.get(Mention.BIEN) == 2L
                        && repartition.get(Mention.ASSEZ_BIEN) == 1L
                        && repartition.get(Mention.PASSABLE) == 1L
                        && !repartition.containsKey(Mention.INSUFFISANT),
                "Mini-projet : repartition par mention (EnumMap + counting)");
        verifier(proche(moyenneParFiliere.get("Informatique"), 14.67)
                        && proche(moyenneParFiliere.get("Mathematiques"), 16.2)
                        && proche(moyenneParFiliere.get("Physique"), 11.4),
                "Mini-projet : moyenne par filiere");
        verifier(meilleurParFiliere.get("Informatique").map(Bulletin::nom)
                                .orElse("").equals("Amina")
                        && meilleurParFiliere.get("Mathematiques").map(Bulletin::nom)
                                .orElse("").equals("Sofia")
                        && meilleurParFiliere.get("Physique").map(Bulletin::nom)
                                .orElse("").equals("Amine"),
                "Mini-projet : meilleur par filiere (Optional)");

        // Rapport JSON genere en memoire (sans bibliotheque externe)
        String json = construireRapportJson(bulletins);
        System.out.println("Rapport JSON :\n" + json);
        verifier(json.startsWith("{") && json.endsWith("}"),
                "JSON : accolades ouvrantes et fermantes");
        verifier(json.contains("\"nombre_etudiants\": 5")
                        && json.contains("\"moyenne_generale\": 14.32")
                        && json.contains("\"meilleur\": \"Sofia\""),
                "JSON : nombre, moyenne generale et meilleur");
        verifier(json.contains("\"admis\": [\"Amina\", \"Nadia\", \"Sofia\", \"Youssef\"]")
                        && json.contains("\"non_admis\": [\"Amine\"]"),
                "JSON : listes admis et non_admis");
        verifier(json.contains(
                        "\"nom\": \"Amina\", \"filiere\": \"Informatique\", "
                                + "\"moyenne\": 15.50, \"mention\": \"BIEN\""),
                "JSON : ligne etudiante triee avec mention");
        verifier(json.lines().filter(l -> l.contains("\"nom\":")).count() == 6,
                "JSON : 1 ligne promotion + 5 lignes etudiants");
        String jsonVide = construireRapportJson(List.of());
        verifier(jsonVide.contains("\"nombre_etudiants\": 0")
                        && jsonVide.contains("\"moyenne_generale\": 0.00")
                        && jsonVide.contains("\"meilleur\": \"aucun\"")
                        && jsonVide.contains("\"admis\": []"),
                "JSON : liste vide geree sans erreur");

        // Export du rapport dans un dossier temporaire, puis relecture et nettoyage
        Path dossier = Files.createTempDirectory("java50-day7-rapport-");
        try {
            Path fichier = dossier.resolve("rapport.json");
            Files.writeString(fichier, json, StandardCharsets.UTF_8);
            String relu = Files.readString(fichier, StandardCharsets.UTF_8);
            verifier(relu.equals(json),
                    "Export JSON : ecrit puis relu a l'identique dans le dossier temporaire");
        } finally {
            Files.deleteIfExists(dossier.resolve("rapport.json"));
            Files.deleteIfExists(dossier);
        }
        verifier(!Files.exists(dossier),
                "Nettoyage : dossier temporaire du rapport supprime");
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
        System.out.println("EXERCICE DAY 7 TERMINE AVEC SUCCES !");
        System.out.println("============================================================");
    }
}
