import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * DAY 5 - Programmation Orientee Objet (POO) en Java.
 *
 * Au programme :
 *  1. Encapsulation : attributs private, getters et setters valides
 *  2. Constructeurs (dont surcharge et appel via this(...))
 *  3. Heritage et appel au constructeur parent avec super(...)
 *  4. @Override et polymorphisme
 *  5. Classe abstraite (abstract)
 *  6. Interface (implements) et methode default
 */
public class day5_ex {

    static String fmt(double valeur) {
        return String.format(Locale.US, "%.2f", valeur);
    }

    public static void main(String[] args) {
        // ==================================================
        // 1. ENCAPSULATION ET CONSTRUCTEURS
        // ==================================================
        System.out.println("=== 1. ENCAPSULATION ET CONSTRUCTEURS ===");

        Etudiant amina = new Etudiant(1, "Amina", 20, "Informatique");
        amina.ajouterNote(15.5);
        amina.ajouterNote(14);
        amina.ajouterNote(16);

        System.out.println("Nom (getter) : " + amina.getNom());
        System.out.println("Age (getter) : " + amina.getAge());
        System.out.println("Filiere (getter) : " + amina.getFiliere());
        System.out.println("Notes (getter, copie immuable) : " + amina.getNotes());
        System.out.println("Moyenne : " + fmt(amina.moyenne()));
        System.out.println("Valide : " + amina.estValide());
        System.out.println("Mention : " + amina.mention());

        amina.setNom("  Amina B.  ");
        amina.setAge(21);
        System.out.println("Apres setters : " + amina);

        // Les setters refusent les valeurs invalides (encapsulation)
        try {
            amina.setNom("   ");
        } catch (IllegalArgumentException erreur) {
            System.out.println("Nom refuse : " + erreur.getMessage());
        }

        try {
            amina.setAge(-5);
        } catch (IllegalArgumentException erreur) {
            System.out.println("Age refuse : " + erreur.getMessage());
        }

        try {
            amina.ajouterNote(25);
        } catch (IllegalArgumentException erreur) {
            System.out.println("Note refusee : " + erreur.getMessage());
        }

        // Surcharge de constructeur : filiere par defaut
        Etudiant amine = new Etudiant(4, "Amine", 23);
        amine.ajouterNote(11.4);
        amine.ajouterNote(8);
        System.out.println("Construit sans filiere : " + amine);

        // La liste des notes est protegee : la copie retournee est immuable
        List<Double> copie = amina.getNotes();
        try {
            copie.add(0.0);
        } catch (UnsupportedOperationException erreur) {
            System.out.println("Copie des notes non modifiable : OK");
        }

        // ==================================================
        // 2. HERITAGE ET SUPER
        // ==================================================
        System.out.println("\n=== 2. HERITAGE ET SUPER ===");

        EtudiantBoursier sofia = new EtudiantBoursier(
                3, "Sofia", 21, "Informatique", 450);
        sofia.ajouterNote(16.2);
        sofia.ajouterNote(15);

        Enseignant professeur = new Enseignant(
                10, "M. Diallo", 40, "Programmation Java");

        System.out.println("Boursier : " + sofia);
        System.out.println("Role (override + super.role()) : " + sofia.role());
        System.out.println("Bourse (getter) : " + sofia.getMontantBourse());
        sofia.setMontantBourse(500);
        System.out.println("Bourse apres setter : " + sofia.getMontantBourse());

        try {
            sofia.setMontantBourse(-10);
        } catch (IllegalArgumentException erreur) {
            System.out.println("Bourse refusee : " + erreur.getMessage());
        }

        System.out.println("Enseignant : " + professeur);
        System.out.println("Role : " + professeur.role());
        professeur.setMatiere("Algorithmique");
        System.out.println("Matiere modifiee : " + professeur.getMatiere());

        // ==================================================
        // 3. INTERFACE Evaluable
        // ==================================================
        System.out.println("\n=== 3. INTERFACE Evaluable ===");

        List<Evaluable> evaluables = List.of(amina, amine, sofia);
        for (Evaluable evaluable : evaluables) {
            System.out.println("- " + evaluable.getNom()
                    + " : moyenne=" + fmt(evaluable.moyenne())
                    + ", valide=" + evaluable.estValide()
                    + ", mention=" + evaluable.mention());
        }

        // ==================================================
        // 4. POLYMORPHISME (List<Personne>)
        // ==================================================
        System.out.println("\n=== 4. POLYMORPHISME (List<Personne>) ===");

        // Personne est abstraite : instanciation impossible.
        // Personne p = new Personne(0, "X", 0); // ERREUR de compilation

        List<Personne> personnes = List.of(amina, amine, sofia, professeur);
        for (Personne personne : personnes) {
            // role() est resolu dynamiquement selon le type reel de l'objet
            System.out.println(personne.getId() + " | "
                    + personne.getNom() + " | " + personne.role());
        }

        // ==================================================
        // 5. TYPAGE DYNAMIQUE (instanceof)
        // ==================================================
        System.out.println("\n=== 5. TYPAGE DYNAMIQUE (instanceof) ===");

        for (Personne personne : personnes) {
            if (personne instanceof Etudiant etudiant) {
                System.out.println(etudiant.getNom()
                        + " est un etudiant, moyenne="
                        + fmt(etudiant.moyenne()));
            } else if (personne instanceof Enseignant enseignant) {
                System.out.println(enseignant.getNom()
                        + " est un enseignant de " + enseignant.getMatiere());
            }
        }
    }
}

/**
 * Contrat commun aux objets qui peuvent etre evalues avec une moyenne.
 */
interface Evaluable {

    String getNom();

    double moyenne();

    boolean estValide();

    // Methode par defaut : comportement commun aux implementations
    default String mention() {
        double m = moyenne();
        if (m >= 16) {
            return "Tres bien";
        }
        if (m >= 14) {
            return "Bien";
        }
        if (m >= 12) {
            return "Assez bien";
        }
        if (m >= 10) {
            return "Passable";
        }
        return "Insuffisant";
    }
}

/**
 * Classe abstraite : factorise l'identite commune aux personnes.
 * Impossible de l'instancier directement.
 */
abstract class Personne {

    private final int id;
    private String nom;
    private int age;

    protected Personne(int id, String nom, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "L'id doit etre strictement positif.");
        }
        this.id = id;
        setNom(nom);
        setAge(age);
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom ne peut pas etre vide.");
        }
        this.nom = nom.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException(
                    "L'age doit etre entre 0 et 120.");
        }
        this.age = age;
    }

    // Methode abstraite : chaque sous-classe doit fournir son role
    public abstract String role();

    @Override
    public String toString() {
        return "id=" + id + ", nom=" + nom + ", age=" + age;
    }
}

/**
 * Etudiant : herite de Personne et respecte le contrat Evaluable.
 */
class Etudiant extends Personne implements Evaluable {

    private String filiere;
    private final List<Double> notes;

    // Constructeur avec filiere
    public Etudiant(int id, String nom, int age, String filiere) {
        super(id, nom, age); // appel au constructeur de Personne
        this.notes = new ArrayList<>();
        setFiliere(filiere);
    }

    // Surcharge de constructeur : filiere par defaut
    public Etudiant(int id, String nom, int age) {
        this(id, nom, age, "Non definie");
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        if (filiere == null || filiere.isBlank()) {
            throw new IllegalArgumentException(
                    "La filiere ne peut pas etre vide.");
        }
        this.filiere = filiere.trim();
    }

    // Copie immuable : protege la liste interne (encapsulation)
    public List<Double> getNotes() {
        return List.copyOf(notes);
    }

    public void ajouterNote(double note) {
        if (Double.isNaN(note) || note < 0 || note > 20) {
            throw new IllegalArgumentException(
                    "La note doit etre comprise entre 0 et 20.");
        }
        notes.add(note);
    }

    @Override
    public double moyenne() {
        if (notes.isEmpty()) {
            return 0.0;
        }
        double somme = 0.0;
        for (double note : notes) {
            somme += note;
        }
        return somme / notes.size();
    }

    @Override
    public boolean estValide() {
        return moyenne() >= 10;
    }

    @Override
    public String role() {
        return "Etudiant en " + filiere;
    }

    @Override
    public String toString() {
        return "Etudiant{" + super.toString()
                + ", filiere='" + filiere + "'"
                + ", notes=" + notes
                + ", moyenne=" + String.format(Locale.US, "%.2f", moyenne())
                + "}";
    }
}

/**
 * EtudiantBoursier : herite de Etudiant (donc de Personne).
 * Montre l'appel a super(...) et a super.role().
 */
class EtudiantBoursier extends Etudiant {

    private double montantBourse;

    public EtudiantBoursier(int id, String nom, int age,
                            String filiere, double montantBourse) {
        super(id, nom, age, filiere);
        setMontantBourse(montantBourse);
    }

    public double getMontantBourse() {
        return montantBourse;
    }

    public void setMontantBourse(double montantBourse) {
        if (Double.isNaN(montantBourse) || montantBourse < 0) {
            throw new IllegalArgumentException(
                    "Le montant de la bourse doit etre positif ou nul.");
        }
        this.montantBourse = montantBourse;
    }

    @Override
    public String role() {
        return super.role() + " (boursier)";
    }

    @Override
    public String toString() {
        return super.toString() + " [bourse="
                + String.format(Locale.US, "%.2f", montantBourse) + "]";
    }
}

/**
 * Enseignant : autre sous-classe de Personne pour illustrer le polymorphisme.
 */
class Enseignant extends Personne {

    private String matiere;

    public Enseignant(int id, String nom, int age, String matiere) {
        super(id, nom, age);
        setMatiere(matiere);
    }

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        if (matiere == null || matiere.isBlank()) {
            throw new IllegalArgumentException(
                    "La matiere ne peut pas etre vide.");
        }
        this.matiere = matiere.trim();
    }

    @Override
    public String role() {
        return "Enseignant de " + matiere;
    }

    @Override
    public String toString() {
        return "Enseignant{" + super.toString()
                + ", matiere='" + matiere + "'}";
    }
}
