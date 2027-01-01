// ============================================================
// DAY 6 - POO MODERNE : CLASSES, HERITAGE, ENCAPSULATION ET EXCEPTIONS
// ============================================================
// Au programme :
// 1. Classes, constructeur, attributs et methodes
// 2. Getters, setters et validation
// 3. Encapsulation avec champs et methodes prives (#)
// 4. Methodes statiques et fabriques
// 5. Heritage, super et redefinition
// 6. Polymorphisme et duck typing
// 7. Exceptions personnalisees et try/catch/finally
// 8. Serialisation JSON (toJSON / depuisJSON)
// 9. Mini-projet : promotion iterable, classement et statistiques
//
// Fil rouge : les etudiants des days precedents (Amina, Youssef, Sofia, Amine, Nadia).
// Programme autonome, deterministe, sans dependance ni fichier genere.

// ============================================================
// OUTILS DE TEST
// ============================================================

let testsReussis = 0;
let testsTotal = 0;

function fmt(valeur) {
    return Number(valeur).toFixed(2);
}

function proche(a, b, tolerance = 1e-9) {
    return Math.abs(a - b) < tolerance;
}

function verifier(condition, description) {
    testsTotal += 1;
    if (!condition) {
        throw new Error(`Echec du test : ${description}`);
    }
    testsReussis += 1;
    console.log(`  [OK] ${description}`);
}

function capturer(action) {
    try {
        action();
        return null;
    } catch (erreur) {
        return erreur;
    }
}

console.log("============================================================");
console.log("DAY 6 - POO MODERNE : CLASSES, HERITAGE, ENCAPSULATION ET EXCEPTIONS");
console.log("============================================================");

// ============================================================
// EXCEPTIONS PERSONNALISEES
// ============================================================

class ErreurEtudiant extends Error {
    constructor(message) {
        super(message);
        this.name = new.target.name;
    }
}

class AgeInvalideError extends ErreurEtudiant {}
class MoyenneInvalideError extends ErreurEtudiant {}
class MontantBourseInvalideError extends ErreurEtudiant {}

class ErreurPromotion extends Error {
    constructor(message) {
        super(message);
        this.name = new.target.name;
    }
}

class AjoutEtudiantInvalideError extends ErreurPromotion {}

// ============================================================
// CLASSE ETUDIANT
// ============================================================

class Etudiant {
    static SEUIL_ADMISSION = 12.0;

    // Champs prives : accessibles uniquement depuis la classe.
    #id;
    #nom;
    #age;
    #moyenne;
    #classe;
    #commentaire;

    constructor(id, nom, age, moyenne, { classe = "Non definie" } = {}) {
        this.#id = id;
        this.#nom = nom;
        this.#age = age;
        this.#moyenne = moyenne;
        this.#classe = classe;
        this.#commentaire = "Aucun commentaire";
        this.#verifierDonnees();
    }

    // Getters : lecture controlee des champs prives.
    get id() {
        return this.#id;
    }

    get nom() {
        return this.#nom;
    }

    get age() {
        return this.#age;
    }

    get moyenne() {
        return this.#moyenne;
    }

    get classe() {
        return this.#classe;
    }

    get commentaire() {
        return this.#commentaire;
    }

    // Setters : validation avant modification (l'etat reste intact si erreur).
    set age(nouvelAge) {
        this.#verifierAge(nouvelAge);
        this.#age = nouvelAge;
    }

    set moyenne(nouvelleMoyenne) {
        this.#verifierMoyenne(nouvelleMoyenne);
        this.#moyenne = nouvelleMoyenne;
    }

    set classe(nouvelleClasse) {
        this.#verifierClasse(nouvelleClasse);
        this.#classe = nouvelleClasse;
    }

    set commentaire(valeur) {
        if (typeof valeur !== "string" || valeur.trim().length === 0) {
            throw new ErreurEtudiant("Commentaire invalide : texte non vide attendu");
        }
        this.#commentaire = valeur.trim();
    }

    // Methodes d'instance.
    resume() {
        return `${this.nom} - ${this.#commentaire}`;
    }

    admis() {
        return this.moyenne >= Etudiant.SEUIL_ADMISSION;
    }

    mention() {
        if (this.moyenne >= 14) {
            return "Bien";
        }
        if (this.moyenne >= 12) {
            return "Assez bien";
        }
        return "Insuffisant";
    }

    statut() {
        return this.admis() ? "Admis" : "Non admis";
    }

    afficher() {
        return `${this.nom} (${this.age} ans, classe ${this.classe}) - moyenne : ${fmt(this.moyenne)}/20`;
    }

    toString() {
        return `${this.nom} (${this.moyenne}/20)`;
    }

    toJSON() {
        return {
            type: "Etudiant",
            id: this.#id,
            nom: this.#nom,
            age: this.#age,
            moyenne: this.#moyenne,
            classe: this.#classe,
            commentaire: this.#commentaire
        };
    }

    // Methodes statiques : fabrique, tri, meilleur et moyenne.
    static depuisJSON(donnees) {
        if (!donnees || typeof donnees !== "object") {
            throw new ErreurEtudiant("Donnees JSON invalides");
        }
        if (donnees.type === "EtudiantBoursier") {
            return EtudiantBoursier.depuisJSON(donnees);
        }

        const etudiant = new Etudiant(
            donnees.id,
            donnees.nom,
            donnees.age,
            donnees.moyenne,
            { classe: donnees.classe ?? "Non definie" }
        );
        if (typeof donnees.commentaire === "string" && donnees.commentaire !== "Aucun commentaire") {
            etudiant.commentaire = donnees.commentaire;
        }
        return etudiant;
    }

    static trierParMoyenne(etudiants) {
        return [...etudiants].sort((a, b) => b.moyenne - a.moyenne || a.id - b.id);
    }

    static meilleur(etudiants) {
        return Etudiant.trierParMoyenne(etudiants)[0] ?? null;
    }

    static moyenneGenerale(etudiants) {
        if (etudiants.length === 0) {
            return 0;
        }
        const total = etudiants.reduce((acc, etudiant) => acc + etudiant.moyenne, 0);
        return Number((total / etudiants.length).toFixed(2));
    }

    // Methodes privees : validation interne, inaccessibles depuis l'exterieur.
    #verifierDonnees() {
        if (typeof this.#nom !== "string" || this.#nom.trim().length === 0) {
            throw new ErreurEtudiant(`Nom invalide : ${JSON.stringify(this.#nom)}`);
        }
        this.#verifierAge(this.#age);
        this.#verifierMoyenne(this.#moyenne);
        this.#verifierClasse(this.#classe);
    }

    #verifierAge(age) {
        if (!Number.isInteger(age) || age < 15 || age > 99) {
            throw new AgeInvalideError(`Age invalide : ${JSON.stringify(age)} (attendu : entier entre 15 et 99)`);
        }
    }

    #verifierMoyenne(moyenne) {
        if (typeof moyenne !== "number" || !Number.isFinite(moyenne) || moyenne < 0 || moyenne > 20) {
            throw new MoyenneInvalideError(`Moyenne invalide : ${JSON.stringify(moyenne)} (attendu : nombre entre 0 et 20)`);
        }
    }

    #verifierClasse(classe) {
        if (typeof classe !== "string" || classe.trim().length === 0) {
            throw new ErreurEtudiant(`Classe invalide : ${JSON.stringify(classe)}`);
        }
    }
}

// ============================================================
// DONNEES DE DEPART
// ============================================================

const etudiants = [
    new Etudiant(1, "Amina", 20, 15.5, { classe: "A" }),
    new Etudiant(2, "Youssef", 22, 13.8, { classe: "B" }),
    new Etudiant(3, "Sofia", 21, 16.2, { classe: "A" }),
    new Etudiant(4, "Amine", 23, 11.4, { classe: "B" }),
    new Etudiant(5, "Nadia", 19, 14.7, { classe: "A" })
];

const [amina, youssef, sofia, amine, nadia] = etudiants;

// ============================================================
// 1. CLASSES, CONSTRUCTEUR ET METHODES
// ============================================================

console.log("\n=== 1. CLASSES, CONSTRUCTEUR ET METHODES ===");

console.log(`Objets crees : ${etudiants.length}`);
etudiants.forEach(etudiant => console.log(`  ${etudiant.afficher()}`));

verifier(amina instanceof Etudiant, "Amina est une instance de Etudiant");
verifier(amina.constructor === Etudiant, "constructor pointe vers Etudiant");
verifier(amina.id === 1 && amina.nom === "Amina" && amina.age === 20 && amina.moyenne === 15.5 && amina.classe === "A",
    "getters : lecture des attributs d'Amina");
verifier(amina.afficher() === "Amina (20 ans, classe A) - moyenne : 15.50/20",
    "afficher() : texte formate");
verifier(amina.toString() === "Amina (15.5/20)" && String(amina) === "Amina (15.5/20)",
    "toString() et String() : representation lisible");
verifier(amina.admis() === true && youssef.admis() === true && nadia.admis() === true && amine.admis() === false,
    "admis() : seuil d'admission a 12");
verifier(amina.mention() === "Bien" && nadia.mention() === "Bien" && youssef.mention() === "Assez bien" && amine.mention() === "Insuffisant",
    "mention() : Bien, Assez bien, Insuffisant");
verifier(amina.statut() === "Admis" && amine.statut() === "Non admis",
    "statut() : Admis ou Non admis");
verifier(Etudiant.SEUIL_ADMISSION === 12.0, "champ statique SEUIL_ADMISSION = 12.0");
verifier(amina.resume() === "Amina - Aucun commentaire", "resume() : commentaire par defaut");

// ============================================================
// 2. GETTERS, SETTERS ET ENCAPSULATION PRIVEE
// ============================================================

console.log("\n=== 2. GETTERS, SETTERS ET ENCAPSULATION PRIVEE ===");

verifier(Object.keys(amina).length === 0 && Object.getOwnPropertyNames(amina).length === 0,
    "champs prives # : aucune propriete publique sur l'instance");
verifier(Object.getOwnPropertyDescriptor(Etudiant.prototype, "age").get instanceof Function,
    "getter age defini sur le prototype");
verifier(Object.getOwnPropertyDescriptor(Etudiant.prototype, "age").set instanceof Function,
    "setter age defini sur le prototype");
verifier(Object.getOwnPropertyDescriptor(Etudiant.prototype, "id").set === undefined,
    "id en lecture seule : pas de setter");
verifier(amina.verifierAge === undefined && amina.verifierDonnees === undefined,
    "methodes privees # : inaccessibles depuis l'exterieur");

const erreurId = capturer(() => { amina.id = 99; });
verifier(erreurId instanceof TypeError && amina.id === 1,
    "affecter id leve TypeError et ne modifie rien");

const erreurAge = capturer(() => { amina.age = 12; });
verifier(erreurAge instanceof AgeInvalideError && amina.age === 20,
    "setter age refuse 12 et preserve l'etat");
const erreurMoyenne = capturer(() => { amina.moyenne = 25; });
verifier(erreurMoyenne instanceof MoyenneInvalideError && amina.moyenne === 15.5,
    "setter moyenne refuse 25 et preserve l'etat");

amina.commentaire = "  Dossier complet  ";
verifier(amina.commentaire === "Dossier complet" && amina.resume() === "Amina - Dossier complet",
    "setter commentaire : trim et lecture via getter");
const erreurCommentaire = capturer(() => { amina.commentaire = "   "; });
verifier(erreurCommentaire instanceof ErreurEtudiant && amina.commentaire === "Dossier complet",
    "setter commentaire refuse un texte vide");

amina.age = 21;
amina.moyenne = 16.0;
verifier(amina.age === 21 && amina.moyenne === 16.0,
    "setters valides : age et moyenne mis a jour");
amina.age = 20;
amina.moyenne = 15.5;

amina.classe = "A+";
verifier(amina.classe === "A+", "setter classe : valeur valide acceptee");
const erreurClasse = capturer(() => { amina.classe = ""; });
verifier(erreurClasse instanceof ErreurEtudiant && amina.classe === "A+",
    "setter classe refuse une chaine vide et preserve l'etat");
amina.classe = "A";

// Validation dans le constructeur.
const erreurAgeCreation = capturer(() => new Etudiant(9, "Test", 14, 10.0, { classe: "A" }));
verifier(erreurAgeCreation instanceof AgeInvalideError, "constructeur : AgeInvalideError");
verifier(erreurAgeCreation instanceof ErreurEtudiant && erreurAgeCreation instanceof Error,
    "AgeInvalideError herite de ErreurEtudiant et Error");
verifier(erreurAgeCreation.name === "AgeInvalideError" && erreurAgeCreation.message.includes("Age invalide"),
    "exception personnalisee : name et message");
const erreurMoyenneCreation = capturer(() => new Etudiant(9, "Test", 20, 25.0));
verifier(erreurMoyenneCreation instanceof MoyenneInvalideError, "constructeur : MoyenneInvalideError");
const erreurNomCreation = capturer(() => new Etudiant(9, "   ", 20, 10.0));
verifier(erreurNomCreation instanceof ErreurEtudiant && !(erreurNomCreation instanceof AgeInvalideError),
    "constructeur : nom vide refuse");
const erreurClasseCreation = capturer(() => new Etudiant(9, "Test", 20, 10.0, { classe: "  " }));
verifier(erreurClasseCreation instanceof ErreurEtudiant, "constructeur : classe vide refusee");

// ============================================================
// 3. METHODES STATIQUES ET FABRIQUES
// ============================================================

console.log("\n=== 3. METHODES STATIQUES ET FABRIQUES ===");

const classement = Etudiant.trierParMoyenne(etudiants);
console.log(`Classement : ${classement.map(e => e.nom).join(" > ")}`);
verifier(classement.map(e => e.nom).join(" > ") === "Sofia > Amina > Nadia > Youssef > Amine",
    "trierParMoyenne : ordre decroissant");
verifier(etudiants.map(e => e.nom).join(",") === "Amina,Youssef,Sofia,Amine,Nadia",
    "trierParMoyenne : ne modifie pas le tableau d'origine");
verifier(Etudiant.meilleur(etudiants).nom === "Sofia", "meilleur : Sofia");
verifier(Etudiant.meilleur([]) === null, "meilleur : null sur liste vide");
verifier(proche(Etudiant.moyenneGenerale(etudiants), 14.32), "moyenneGenerale : 14.32");
verifier(Etudiant.moyenneGenerale([]) === 0, "moyenneGenerale : 0 sur liste vide");

const exAequo = [
    new Etudiant(2, "Beta", 20, 15.0, { classe: "A" }),
    new Etudiant(1, "Alpha", 20, 15.0, { classe: "A" })
];
verifier(Etudiant.trierParMoyenne(exAequo).map(e => e.id).join(",") === "1,2",
    "trierParMoyenne : egalite departagee par id croissant");

const karim = new Etudiant(10, "Karim", 18, 12.5);
verifier(karim.classe === "Non definie" && karim.commentaire === "Aucun commentaire",
    "constructeur : options par defaut");
verifier(karim.admis() && karim.mention() === "Assez bien" && karim.statut() === "Admis",
    "Karim : admis avec 12.5");

// ============================================================
// 4. HERITAGE, SUPER ET REDEFINITION
// ============================================================

console.log("\n=== 4. HERITAGE, SUPER ET REDEFINITION ===");

class EtudiantBoursier extends Etudiant {
    #montantBourse;

    constructor(id, nom, age, moyenne, montantBourse, { classe = "Non definie" } = {}) {
        // super(...) appelle le constructeur de Etudiant.
        super(id, nom, age, moyenne, { classe });
        this.#verifierBourse(montantBourse);
        this.#montantBourse = montantBourse;
    }

    get montantBourse() {
        return this.#montantBourse;
    }

    set montantBourse(montant) {
        this.#verifierBourse(montant);
        this.#montantBourse = montant;
    }

    // Redefinition : on reutilise le parent avec super, puis on complete.
    afficher() {
        return `${super.afficher()} | bourse : ${fmt(this.montantBourse)} EUR`;
    }

    statut() {
        return `${super.statut()} (boursier)`;
    }

    toJSON() {
        return {
            ...super.toJSON(),
            type: "EtudiantBoursier",
            montant_bourse: this.#montantBourse
        };
    }

    static depuisJSON(donnees) {
        const etudiant = new EtudiantBoursier(
            donnees.id,
            donnees.nom,
            donnees.age,
            donnees.moyenne,
            donnees.montant_bourse,
            { classe: donnees.classe ?? "Non definie" }
        );
        if (typeof donnees.commentaire === "string" && donnees.commentaire !== "Aucun commentaire") {
            etudiant.commentaire = donnees.commentaire;
        }
        return etudiant;
    }

    #verifierBourse(montant) {
        if (typeof montant !== "number" || !Number.isFinite(montant) || montant < 0) {
            throw new MontantBourseInvalideError(
                `Montant de bourse invalide : ${JSON.stringify(montant)} (attendu : nombre positif ou nul)`
            );
        }
    }
}

const youssefBoursier = new EtudiantBoursier(2, "Youssef", 22, 13.8, 1500.0, { classe: "B" });
const amineBoursier = new EtudiantBoursier(4, "Amine", 23, 11.4, 900.0, { classe: "B" });

verifier(Object.getPrototypeOf(EtudiantBoursier) === Etudiant,
    "EtudiantBoursier herite de Etudiant (classe)");
verifier(Object.getPrototypeOf(EtudiantBoursier.prototype) === Etudiant.prototype,
    "chaine de prototypes correcte");
verifier(youssefBoursier instanceof EtudiantBoursier && youssefBoursier instanceof Etudiant,
    "Youssef boursier est un EtudiantBoursier et un Etudiant");
verifier(youssefBoursier.constructor === EtudiantBoursier,
    "constructor de EtudiantBoursier");
verifier(EtudiantBoursier.SEUIL_ADMISSION === 12.0,
    "champ statique herite par EtudiantBoursier");
verifier(youssefBoursier.id === 2 && youssefBoursier.classe === "B" && youssefBoursier.montantBourse === 1500,
    "attributs herites et attribut specifique boursier");
verifier(!Object.hasOwn(youssefBoursier, "montantBourse") && "montantBourse" in youssefBoursier,
    "montantBourse : accesseur sur le prototype, pas de propriete propre");
verifier(youssefBoursier.afficher() === "Youssef (22 ans, classe B) - moyenne : 13.80/20 | bourse : 1500.00 EUR",
    "afficher() : super + specificite boursier");
verifier(youssefBoursier.statut() === "Admis (boursier)" && amineBoursier.statut() === "Non admis (boursier)",
    "statut() : super + suffixe boursier");
verifier(youssefBoursier.admis() === true && amineBoursier.admis() === false,
    "methodes heritees admis()");

const erreurBourse = capturer(() => new EtudiantBoursier(8, "Test", 20, 14.0, -50));
verifier(erreurBourse instanceof MontantBourseInvalideError && erreurBourse instanceof ErreurEtudiant,
    "bourse negative : MontantBourseInvalideError");
verifier(erreurBourse.name === "MontantBourseInvalideError",
    "name de MontantBourseInvalideError");
const erreurAgeBoursier = capturer(() => new EtudiantBoursier(8, "Test", 12, 14.0, 500));
verifier(erreurAgeBoursier instanceof AgeInvalideError,
    "validation du parent appliquee via super");
const erreurSetBourse = capturer(() => { youssefBoursier.montantBourse = -1; });
verifier(erreurSetBourse instanceof MontantBourseInvalideError && youssefBoursier.montantBourse === 1500,
    "setter montantBourse refuse une valeur negative et preserve l'etat");
youssefBoursier.montantBourse = 1600;
verifier(youssefBoursier.montantBourse === 1600, "setter montantBourse accepte une valeur valide");
youssefBoursier.montantBourse = 1500;

// ============================================================
// 5. POLYMORPHISME ET DUCK TYPING
// ============================================================

console.log("\n=== 5. POLYMORPHISME ET DUCK TYPING ===");

class Enseignant {
    #nom;
    #matiere;

    constructor(nom, matiere) {
        this.#nom = nom;
        this.#matiere = matiere;
    }

    get nom() {
        return this.#nom;
    }

    get matiere() {
        return this.#matiere;
    }

    afficher() {
        return `Professeur ${this.nom} - matiere : ${this.matiere}`;
    }
}

const prof = new Enseignant("M. Martin", "JavaScript");
const promotionInitiale = [amina, youssefBoursier, sofia, amineBoursier];

console.log("Polymorphisme d'heritage (meme appel, comportements differents) :");
promotionInitiale.forEach(etudiant => console.log(`  ${etudiant.afficher()}`));

function presenter(objets) {
    return objets.map(objet => objet.afficher());
}

const affichagesPromotion = presenter(promotionInitiale);
verifier(affichagesPromotion.length === 4 && affichagesPromotion[0] === amina.afficher(),
    "polymorphisme : meme appel afficher(), resultats differents");
verifier(affichagesPromotion[1] === "Youssef (22 ans, classe B) - moyenne : 13.80/20 | bourse : 1500.00 EUR",
    "polymorphisme : afficher() de EtudiantBoursier via super");
verifier(presenter([amina, prof, youssefBoursier])[1] === "Professeur M. Martin - matiere : JavaScript",
    "duck typing : presenter accepte Enseignant");
verifier(!(prof instanceof Etudiant), "M. Martin n'est pas un Etudiant");
verifier(typeof prof.afficher === "function" && typeof amina.afficher === "function",
    "duck typing : meme contrat afficher()");
verifier(presenter([]).length === 0, "presenter : liste vide geree");

// ============================================================
// 6. EXCEPTIONS PERSONNALISEES ET TRY/CATCH/FINALLY
// ============================================================

console.log("\n=== 6. EXCEPTIONS PERSONNALISEES ET TRY/CATCH/FINALLY ===");

function diviser(a, b) {
    const journal = [];
    try {
        if (b === 0) {
            throw new RangeError("Division par zero impossible");
        }
        const resultat = a / b;
        journal.push("[try] division effectuee");
        return { resultat, journal };
    } catch (erreur) {
        journal.push(`[catch] ${erreur.name} : ${erreur.message}`);
        return { resultat: null, journal };
    } finally {
        journal.push("[finally] fin de diviser");
    }
}

const divisionOk = diviser(10, 2);
console.log(`Division 10 / 2 : ${divisionOk.resultat} | journal : ${divisionOk.journal.join(" -> ")}`);
verifier(divisionOk.resultat === 5 && divisionOk.journal.length === 2 &&
    divisionOk.journal[0] === "[try] division effectuee" &&
    divisionOk.journal[1] === "[finally] fin de diviser",
    "try/finally : cas nominal, finally toujours execute");

const divisionKo = diviser(10, 0);
console.log(`Division 10 / 0 : ${divisionKo.resultat} | journal : ${divisionKo.journal.join(" -> ")}`);
verifier(divisionKo.resultat === null && divisionKo.journal.length === 2 &&
    divisionKo.journal[0].includes("RangeError") &&
    divisionKo.journal[1] === "[finally] fin de diviser",
    "try/catch/finally : division par zero");

function creerEtudiantValide(id, nom, age, moyenne) {
    const journal = [];
    try {
        const etudiant = new Etudiant(id, nom, age, moyenne);
        journal.push(`[try] creation reussie : ${etudiant.nom}`);
        return { etudiant, journal };
    } catch (erreur) {
        journal.push(`[catch] ${erreur.name} : ${erreur.message}`);
        return { etudiant: null, journal };
    } finally {
        journal.push("[finally] fin de la tentative");
    }
}

const creationOk = creerEtudiantValide(10, "Karim", 18, 12.5);
verifier(creationOk.etudiant instanceof Etudiant && creationOk.etudiant.nom === "Karim" &&
    creationOk.journal.length === 2 && creationOk.journal[0].startsWith("[try]") &&
    creationOk.journal[1] === "[finally] fin de la tentative",
    "fabrique protegee : creation valide et journal complet");

const creationKo = creerEtudiantValide(11, "Test", 14, 10.0);
verifier(creationKo.etudiant === null && creationKo.journal.length === 2 &&
    creationKo.journal[0].includes("AgeInvalideError") &&
    creationKo.journal[1] === "[finally] fin de la tentative",
    "fabrique protegee : AgeInvalideError capturee");

let captureParParent = false;
try {
    new Etudiant(12, "Test", 20, 25.0);
} catch (erreur) {
    if (erreur instanceof ErreurEtudiant) {
        captureParParent = true;
    }
}
verifier(captureParParent, "catch par la classe parente ErreurEtudiant");
verifier(new AgeInvalideError("x").name === "AgeInvalideError" &&
    new MoyenneInvalideError("x").name === "MoyenneInvalideError" &&
    new MontantBourseInvalideError("x").name === "MontantBourseInvalideError",
    "new.target.name : noms des exceptions personnalisees");

// ============================================================
// 7. SERIALISATION JSON : toJSON ET depuisJSON
// ============================================================

console.log("\n=== 7. SERIALISATION JSON : toJSON ET depuisJSON ===");

const jsonAmina = JSON.stringify(amina);
console.log(`JSON Amina : ${jsonAmina}`);
const donneesAmina = JSON.parse(jsonAmina);
verifier(donneesAmina.type === "Etudiant" && donneesAmina.id === 1 && donneesAmina.nom === "Amina",
    "toJSON : type et identite");
verifier(donneesAmina.age === 20 && donneesAmina.moyenne === 15.5 && donneesAmina.classe === "A" &&
    donneesAmina.commentaire === "Dossier complet",
    "toJSON : age, moyenne, classe et commentaire");

const aminaRelue = Etudiant.depuisJSON(donneesAmina);
verifier(aminaRelue instanceof Etudiant && aminaRelue !== amina,
    "depuisJSON : nouvelle instance Etudiant");
verifier(aminaRelue.id === amina.id && aminaRelue.nom === amina.nom &&
    aminaRelue.age === amina.age && aminaRelue.moyenne === amina.moyenne &&
    aminaRelue.classe === amina.classe && aminaRelue.commentaire === amina.commentaire,
    "depuisJSON : donnees restaurees a l'identique");
verifier(aminaRelue.resume() === "Amina - Dossier complet",
    "depuisJSON : commentaire restaure");

const jsonYoussef = JSON.stringify(youssefBoursier);
const donneesYoussef = JSON.parse(jsonYoussef);
verifier(donneesYoussef.type === "EtudiantBoursier" && donneesYoussef.montant_bourse === 1500,
    "toJSON : polymorphisme EtudiantBoursier");
verifier(donneesYoussef.id === 2 && donneesYoussef.classe === "B" &&
    donneesYoussef.commentaire === "Aucun commentaire",
    "toJSON : champs herites conserves");

const youssefRelu = Etudiant.depuisJSON(donneesYoussef);
verifier(youssefRelu instanceof EtudiantBoursier && youssefRelu instanceof Etudiant,
    "depuisJSON : fabrique polymorphique recree EtudiantBoursier");
verifier(youssefRelu.montantBourse === 1500 && youssefRelu.classe === "B",
    "depuisJSON : champs boursier restaures");
verifier(youssefRelu.afficher() === youssefBoursier.afficher(),
    "depuisJSON : afficher() identique apres relecture");

const tableauJson = JSON.stringify(etudiants);
const tableauRelu = JSON.parse(tableauJson).map(donnees => Etudiant.depuisJSON(donnees));
verifier(tableauRelu.length === etudiants.length &&
    tableauRelu.map(e => e.nom).join(",") === "Amina,Youssef,Sofia,Amine,Nadia",
    "JSON.stringify / parse : tableau d'etudiants");
verifier(tableauRelu.every(e => e instanceof Etudiant),
    "tableau relu : toutes les instances sont des Etudiants");

const erreurJson = capturer(() => Etudiant.depuisJSON(null));
verifier(erreurJson instanceof ErreurEtudiant, "depuisJSON : donnees invalides refusees");
const erreurJsonParse = capturer(() => JSON.parse("{invalide"));
verifier(erreurJsonParse instanceof SyntaxError, "JSON.parse : contenu invalide leve SyntaxError");

// ============================================================
// 8. MINI-PROJET : PROMOTION ITERABLE, CLASSEMENT ET STATISTIQUES
// ============================================================

console.log("\n=== 8. MINI-PROJET : PROMOTION ITERABLE, CLASSEMENT ET STATISTIQUES ===");

class Promotion {
    #etudiants;

    constructor(etudiants = []) {
        this.#etudiants = [];
        for (const etudiant of etudiants) {
            this.ajouter(etudiant);
        }
    }

    get effectif() {
        return this.#etudiants.length;
    }

    get etudiants() {
        return [...this.#etudiants];
    }

    ajouter(etudiant) {
        if (!(etudiant instanceof Etudiant)) {
            throw new AjoutEtudiantInvalideError("Seul un Etudiant peut etre ajoute a la promotion");
        }
        this.#etudiants.push(etudiant);
        return this;
    }

    [Symbol.iterator]() {
        return this.#etudiants[Symbol.iterator]();
    }

    moyenneGenerale() {
        return Etudiant.moyenneGenerale(this.#etudiants);
    }

    admis() {
        return this.#etudiants.filter(etudiant => etudiant.admis());
    }

    classement() {
        return Etudiant.trierParMoyenne(this.#etudiants);
    }

    classes() {
        return [...new Set(this.#etudiants.map(etudiant => etudiant.classe))].sort();
    }

    toJSON() {
        return {
            effectif: this.effectif,
            moyenne_generale: this.moyenneGenerale(),
            admis: this.admis().length,
            classes: this.classes(),
            etudiants: this.classement().map(etudiant => etudiant.toJSON())
        };
    }
}

const promotion = new Promotion([amina, youssefBoursier, sofia, amineBoursier, nadia]);

verifier(promotion instanceof Promotion, "promotion : instance de Promotion");
verifier(Promotion.prototype[Symbol.iterator] instanceof Function,
    "Promotion implemente Symbol.iterator");
verifier(promotion.effectif === 5 && promotion.etudiants.length === 5,
    "getters effectif et etudiants");
verifier([...promotion].length === 5, "spread [...] : Promotion est iterable");

const nomsBoucle = [];
for (const etudiant of promotion) {
    nomsBoucle.push(etudiant.nom);
}
verifier(nomsBoucle.join(", ") === "Amina, Youssef, Sofia, Amine, Nadia",
    "for...of : parcours de la promotion");

const copieEtudiants = promotion.etudiants;
copieEtudiants.push(prof);
verifier(promotion.effectif === 5,
    "getter etudiants : copie defensive");

verifier(proche(promotion.moyenneGenerale(), 14.32), "moyenneGenerale : 14.32");
verifier(promotion.admis().length === 4 && promotion.admis().map(e => e.nom).join(",") === "Amina,Youssef,Sofia,Nadia",
    "admis() : 4 etudiants");
verifier(promotion.classement().map(e => e.nom).join(" > ") === "Sofia > Amina > Nadia > Youssef > Amine",
    "classement() : moyenne decroissante puis id");
verifier(promotion.classes().join(",") === "A,B", "classes() : valeurs distinctes triees");

const nonAdmis = [...promotion].filter(etudiant => !etudiant.admis());
verifier(nonAdmis.length === 1 && nonAdmis[0].nom === "Amine",
    "spread + filter : un seul non admis");

const boursiers = [...promotion].filter(etudiant => etudiant instanceof EtudiantBoursier);
const totalBourses = boursiers.reduce((total, etudiant) => total + etudiant.montantBourse, 0);
verifier(boursiers.length === 2 && totalBourses === 2400,
    "filter + reduce : boursiers et total des bourses");

const erreurAjout = capturer(() => promotion.ajouter(prof));
verifier(erreurAjout instanceof AjoutEtudiantInvalideError && promotion.effectif === 5,
    "ajouter refuse un non-Etudiant et preserve l'effectif");
verifier(erreurAjout instanceof ErreurPromotion && erreurAjout.name === "AjoutEtudiantInvalideError",
    "AjoutEtudiantInvalideError herite de ErreurPromotion");
const erreurConstructionPromo = capturer(() => new Promotion([amina, prof]));
verifier(erreurConstructionPromo instanceof AjoutEtudiantInvalideError,
    "constructeur : refuse un element non-Etudiant");

const promotionCopie = new Promotion(promotion.etudiants.slice(0, 2));
const retourAjout = promotionCopie.ajouter(sofia);
verifier(retourAjout === promotionCopie && promotionCopie.effectif === 3,
    "ajouter : chainage et ajout effectif");
verifier(promotion.effectif === 5,
    "copie independante : la promotion d'origine reste intacte");

function afficherPromotion(titre, unePromotion) {
    console.log(titre);
    unePromotion.classement().forEach((etudiant, index) => {
        console.log(`  ${index + 1}. ${etudiant.afficher()}`);
        console.log(`     statut : ${etudiant.statut()} | mention : ${etudiant.mention()}`);
    });
}

afficherPromotion(`Promotion (${promotion.effectif} etudiants) :`, promotion);

const jsonPromotion = JSON.stringify(promotion, null, 2);
console.log("Rapport JSON de la promotion :");
console.log(jsonPromotion);
const donneesPromotion = JSON.parse(jsonPromotion);
verifier(donneesPromotion.effectif === 5 && proche(donneesPromotion.moyenne_generale, 14.32),
    "toJSON : effectif et moyenne de la promotion");
verifier(donneesPromotion.admis === 4 && donneesPromotion.classes.join(",") === "A,B",
    "toJSON : nombre d'admis et classes");
verifier(donneesPromotion.etudiants.length === 5 &&
    donneesPromotion.etudiants.map(e => e.nom).join(",") === "Sofia,Amina,Nadia,Youssef,Amine",
    "toJSON : etudiants tries par classement");
verifier(donneesPromotion.etudiants[0].type === "Etudiant" &&
    donneesPromotion.etudiants[3].type === "EtudiantBoursier" &&
    donneesPromotion.etudiants[4].type === "EtudiantBoursier",
    "toJSON : types conserves dans le JSON");

const promotionRelue = new Promotion(
    donneesPromotion.etudiants.map(donnees => Etudiant.depuisJSON(donnees))
);
verifier(promotionRelue.effectif === 5 && proche(promotionRelue.moyenneGenerale(), promotion.moyenneGenerale()),
    "promotion relue : effectif et moyenne identiques");
verifier(promotionRelue.classement().map(e => e.nom).join(",") === "Sofia,Amina,Nadia,Youssef,Amine",
    "promotion relue : classement identique");
verifier(promotionRelue.classement()[3] instanceof EtudiantBoursier &&
    promotionRelue.classement()[4] instanceof EtudiantBoursier,
    "promotion relue : polymorphisme preserve");
verifier(!(promotionRelue.classement()[0] instanceof EtudiantBoursier),
    "promotion relue : Sofia reste une Etudiante simple");
verifier(promotionRelue.classement()[3].montantBourse === 1500 &&
    promotionRelue.classement()[4].montantBourse === 900,
    "promotion relue : montants de bourse restaures");
verifier(promotionRelue.classement()[1].commentaire === "Dossier complet",
    "promotion relue : commentaire d'Amina restaure");

// ============================================================
// RESUME
// ============================================================

console.log("\n=== RESUME ===");
console.log(`Tests reussis : ${testsReussis} / ${testsTotal}`);
if (testsReussis !== testsTotal) {
    throw new Error("Tous les tests doivent reussir.");
}

console.log("\n============================================================");
console.log("EXERCICE DAY 6 TERMINE AVEC SUCCES !");
console.log("============================================================");
