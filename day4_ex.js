// ============================================================
// DAY 4 - SAUVEGARDE CSV / JSON DES DONNEES DU DAY 3
// ============================================================
// Mise en pratique de l'utilitaire sauvegarde.js :
//  - etudiants_dict      : liste d'objets
//  - etudiants_listes    : liste de listes
//  - etudiants_tuple     : liste gelee (simulation de tuple)
//  - competences         : ensemble (Set)
//  - registre_etudiants  : objet imbrique
//  - etudiants_namedtuple: instances de classe (simulation namedtuple)

import Sauvegarde from "./sauvegarde.js";

// ==================================================
// DONNEES (reprises du day3_ex.js)
// ==================================================

const etudiants_dict = [
    { id: 1, nom: "Amina", age: 20, moyenne_generale: 15.5 },
    { id: 2, nom: "Youssef", age: 22, moyenne_generale: 13.8 },
    { id: 3, nom: "Sofia", age: 21, moyenne_generale: 16.2 },
    { id: 4, nom: "Amine", age: 23, moyenne_generale: 11.4 }
];

const etudiants_listes = [
    [1, "Amina", 20, 15.5],
    [2, "Youssef", 22, 13.8],
    [3, "Sofia", 21, 16.2],
    [4, "Amine", 23, 11.4]
];

// JavaScript n'a pas de tuple natif : on utilise des tableaux geles
const etudiants_tuple = Object.freeze(
    etudiants_listes.map(ligne => Object.freeze([...ligne]))
);

const competences = new Set([
    "Python", "SQL", "Git", "Python", "Excel"
]);

const registre_etudiants = {
    "ETUD-001": { nom: "Amina", classe: "A" },
    "ETUD-002": { nom: "Youssef", classe: "B" },
    "ETUD-003": { nom: "Sofia", classe: "A" }
};

// Equivalente au namedtuple Python : classe avec proprietes gelees
class Etudiant {
    constructor(id, nom, moyenne) {
        this.id = id;
        this.nom = nom;
        this.moyenne = moyenne;

        Object.freeze(this);
    }
}

const etudiants_namedtuple = [
    new Etudiant(1, "Amina", 15.5),
    new Etudiant(2, "Youssef", 13.8),
    new Etudiant(3, "Sofia", 16.2)
];

// ==================================================
// OUTIL COMMUN : SAUVEGARDE CSV + JSON
// ==================================================

function sauvegarder(nomFichier, entetes, lignes, donneesJSON) {
    // CSV : premiere ligne = entetes, puis une ligne par enregistrement
    Sauvegarde.sauvegarderCSV(nomFichier, [entetes, ...lignes]);

    // JSON : donnees serialisees avec une indentation de 4 espaces
    Sauvegarde.sauvegarderJSON(nomFichier, donneesJSON);
}

// ==================================================
// 1. LISTE DE DICTIONNAIRES
// ==================================================

console.log("\n=== 1. ETUDIANTS_DICT (liste d'objets) ===");
console.log(etudiants_dict);

sauvegarder(
    "etudiants_dict",
    ["id", "nom", "age", "moyenne_generale"],
    etudiants_dict.map(e => [e.id, e.nom, e.age, e.moyenne_generale]),
    etudiants_dict
);

// ==================================================
// 2. LISTE DE LISTES
// ==================================================

console.log("\n=== 2. ETUDIANTS_LISTES (liste de listes) ===");
console.log(etudiants_listes);

sauvegarder(
    "etudiants_listes",
    ["id", "nom", "age", "moyenne"],
    etudiants_listes,
    etudiants_listes
);

// ==================================================
// 3. TUPLE (tableaux geles)
// ==================================================

console.log("\n=== 3. ETUDIANTS_TUPLE (tableaux geles) ===");
console.log(etudiants_tuple);
console.log("Tuple gele ?", Object.isFrozen(etudiants_tuple));

sauvegarder(
    "etudiants_tuple",
    ["id", "nom", "age", "moyenne"],
    etudiants_tuple,
    etudiants_tuple
);

// ==================================================
// 4. ENSEMBLE DE COMPETENCES
// ==================================================

const competencesTriees = [...competences].sort();

console.log("\n=== 4. COMPETENCES (Set trie) ===");
console.log(competencesTriees);

sauvegarder(
    "competences",
    ["competence"],
    competencesTriees.map(competence => [competence]),
    competencesTriees
);

// ==================================================
// 5. OBJET IMBRIQUE (REGISTRE)
// ==================================================

console.log("\n=== 5. REGISTRE_ETUDIANTS (objet imbrique) ===");
console.log(registre_etudiants);

const lignesRegistre = Object.entries(registre_etudiants).map(
    ([id, info]) => [id, info.nom, info.classe]
);

sauvegarder(
    "registre_etudiants",
    ["id", "nom", "classe"],
    lignesRegistre,
    registre_etudiants
);

// ==================================================
// 6. NAMEDTUPLE (instances de classe)
// ==================================================

console.log("\n=== 6. ETUDIANTS_NAMEDTUPLE (classe Etudiant) ===");
console.log(etudiants_namedtuple);

sauvegarder(
    "etudiants_namedtuple",
    ["id", "nom", "moyenne"],
    etudiants_namedtuple.map(e => [e.id, e.nom, e.moyenne]),
    etudiants_namedtuple
);

// ==================================================
// RESUME
// ==================================================

console.log("\n===================================");
console.log("SAUVEGARDE TERMINEE AVEC SUCCES !");
console.log("===================================");
console.log("Fichiers CSV  : sauvegarde/csv/ (6 fichiers)");
console.log("Fichiers JSON : sauvegarde/json/ (6 fichiers)");
