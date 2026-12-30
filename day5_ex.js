// ============================================================
// DAY 5 - METHODES DE TABLEAUX EN PROFONDEUR
// ============================================================
// Au programme :
// 1. map
// 2. filter
// 3. reduce
// 4. find / findIndex / at
// 5. some / every / includes
// 6. sort avec comparateur
// 7. slice / splice / concat / join
// 8. spread / rest / destructuring
// 9. flat / flatMap
// 10. Set : deduplication et operations
// 11. reduce avance : groupement et statistiques
// 12. Synthese : classement et bulletin

// ============================================================
// DONNEES DE BASE (reprises des day3_ex.js et day4_ex.js)
// ============================================================

const etudiants = [
    {
        id: 1,
        nom: "Amina",
        age: 20,
        moyenne_generale: 15.5,
        filiere: "Informatique",
        competences: ["Python", "SQL", "Git"]
    },
    {
        id: 2,
        nom: "Youssef",
        age: 22,
        moyenne_generale: 13.8,
        filiere: "Data",
        competences: ["Python", "Excel"]
    },
    {
        id: 3,
        nom: "Sofia",
        age: 21,
        moyenne_generale: 16.2,
        filiere: "Informatique",
        competences: ["JavaScript", "Git", "SQL"]
    },
    {
        id: 4,
        nom: "Amine",
        age: 23,
        moyenne_generale: 11.4,
        filiere: "Data",
        competences: ["Excel", "SQL"]
    }
];

const notes = [12, 15.5, 9, 18, 12, 14, 8, 16];

// Petits utilitaires pour des affichages lisibles et deterministes
function fmt(valeur) {
    return Number(valeur).toFixed(2);
}

function mention(moyenne) {
    if (moyenne >= 16) return "Tres bien";
    if (moyenne >= 14) return "Bien";
    if (moyenne >= 12) return "Assez bien";
    if (moyenne >= 10) return "Passable";
    return "Insuffisant";
}

// ============================================================
// 1. MAP : TRANSFORMER CHAQUE ELEMENT
// ============================================================

console.log("=== 1. MAP ===");

const noms = etudiants.map(e => e.nom);
console.log("Noms :", noms);

const nomsAvecIndex = etudiants.map((e, index) => `${index + 1}. ${e.nom}`);
console.log("Avec index :", nomsAvecIndex);

const bulletins = etudiants.map(e => ({
    nom: e.nom,
    moyenne: e.moyenne_generale,
    mention: mention(e.moyenne_generale)
}));
console.log("Bulletins :", bulletins);

// map retourne un nouveau tableau : l'original n'est pas modifie
const ages = etudiants.map(e => e.age);
console.log("Ages :", ages);
console.log("Tableau original intact :", etudiants.map(e => e.nom));

// ============================================================
// 2. FILTER : GARDER LES ELEMENTS QUI RESPECTENT UNE CONDITION
// ============================================================

console.log("\n=== 2. FILTER ===");

const majors = etudiants.filter(e => e.moyenne_generale >= 15);
console.log("Moyenne >= 15 :", majors.map(e => e.nom));

const plusDe21 = etudiants.filter(e => e.age > 21);
console.log("Age > 21 :", plusDe21.map(e => `${e.nom} (${e.age} ans)`));

const infoMajors = etudiants
    .filter(e => e.filiere === "Informatique" && e.moyenne_generale >= 15)
    .map(e => e.nom);
console.log("Informatique et moyenne >= 15 :", infoMajors);

const sansExcel = etudiants.filter(e => !e.competences.includes("Excel"));
console.log("Sans la competence Excel :", sansExcel.map(e => e.nom));

console.log("Nombre d'etudiants filtres :", majors.length,
    "| effectif total inchange :", etudiants.length);

// ============================================================
// 3. REDUCE : REDUIRE UN TABLEAU A UNE SEULE VALEUR
// ============================================================

console.log("\n=== 3. REDUCE ===");

const sommeNotes = notes.reduce((acc, note) => acc + note, 0);
console.log("Notes :", notes);
console.log("Somme :", sommeNotes, "| Moyenne :", fmt(sommeNotes / notes.length));

const totalMoyennes = etudiants.reduce(
    (acc, e) => acc + e.moyenne_generale,
    0
);
console.log("Moyenne de la promotion :", fmt(totalMoyennes / etudiants.length));

const meilleur = etudiants.reduce(
    (best, e) => e.moyenne_generale > best.moyenne_generale ? e : best
);
console.log("Meilleur (reduce) :", meilleur.nom, "-", meilleur.moyenne_generale);

const compteurMentions = etudiants.reduce((acc, e) => {
    const m = mention(e.moyenne_generale);
    acc[m] = (acc[m] ?? 0) + 1;
    return acc;
}, {});
console.log("Compteur de mentions :", compteurMentions);

const nombreValides = etudiants.reduce(
    (acc, e) => acc + (e.moyenne_generale >= 10 ? 1 : 0),
    0
);
console.log("Etudiants valides :", nombreValides, "/", etudiants.length);

// ============================================================
// 4. FIND / FINDINDEX / AT
// ============================================================

console.log("\n=== 4. FIND / FINDINDEX / AT ===");

const sofia = etudiants.find(e => e.nom === "Sofia");
console.log("find Sofia :", sofia);

const positionSofia = etudiants.findIndex(e => e.nom === "Sofia");
console.log("findIndex Sofia :", positionSofia);

const inconnu = etudiants.find(e => e.id === 99);
console.log("find id 99 :", inconnu);

const positionInconnue = etudiants.findIndex(e => e.id === 99);
console.log("findIndex id 99 :", positionInconnue);

console.log("Premier element :", etudiants.at(0).nom);
console.log("Dernier element (at(-1)) :", etudiants.at(-1).nom);
console.log("Index -2 :", etudiants.at(-2).nom);

// ============================================================
// 5. SOME / EVERY / INCLUDES
// ============================================================

console.log("\n=== 5. SOME / EVERY / INCLUDES ===");

console.log("some moyenne >= 16 :", etudiants.some(e => e.moyenne_generale >= 16));
console.log("some moyenne >= 20 :", etudiants.some(e => e.moyenne_generale >= 20));
console.log("every moyenne >= 10 :", etudiants.every(e => e.moyenne_generale >= 10));
console.log("every moyenne >= 12 :", etudiants.every(e => e.moyenne_generale >= 12));
console.log("every age >= 18 :", etudiants.every(e => e.age >= 18));

console.log("includes Sofia :", noms.includes("Sofia"));
console.log("includes Karim :", noms.includes("Karim"));
console.log("Competence Python presente ?",
    etudiants.flatMap(e => e.competences).includes("Python"));
console.log("Tableau ?", Array.isArray(etudiants));

// ============================================================
// 6. SORT AVEC COMPARATEUR
// ============================================================

console.log("\n=== 6. SORT ===");

// Piege : sans comparateur, sort compare les elements comme du texte
console.log("Tri par defaut :", [10, 9, 1, 100].sort());
console.log("Tri numerique :", [10, 9, 1, 100].sort((a, b) => a - b));
console.log("Tri decroissant :", [10, 9, 1, 100].sort((a, b) => b - a));

// On trie une copie pour ne pas modifier le tableau original
const parMoyenne = [...etudiants].sort(
    (a, b) => b.moyenne_generale - a.moyenne_generale || a.nom.localeCompare(b.nom)
);
console.log("Par moyenne decroissante :",
    parMoyenne.map(e => `${e.nom} (${e.moyenne_generale})`));

const parAge = [...etudiants].sort(
    (a, b) => a.age - b.age || a.nom.localeCompare(b.nom)
);
console.log("Par age croissant :",
    parAge.map(e => `${e.nom} (${e.age})`));

const nomsTries = [...noms].sort((a, b) => a.localeCompare(b));
console.log("Noms tries :", nomsTries);
console.log("Ordre original preserve :", etudiants.map(e => e.nom));

// ============================================================
// 7. SLICE / SPLICE / CONCAT / JOIN
// ============================================================

console.log("\n=== 7. SLICE / SPLICE / CONCAT / JOIN ===");

// slice : extrait une portion sans modifier le tableau
console.log("slice(0, 2) :", noms.slice(0, 2));
console.log("slice(1, 3) :", noms.slice(1, 3));
console.log("slice(-2) :", noms.slice(-2));

// splice : modifie le tableau sur lequel il est appele
const copieNoms = [...noms];
const supprimes = copieNoms.splice(1, 1);
console.log("splice(1, 1) supprime :", supprimes, "| reste :", copieNoms);

const copieInsertion = [...noms];
copieInsertion.splice(2, 0, "Claire");
console.log("splice(2, 0, 'Claire') :", copieInsertion);

const copieRemplacement = [...noms];
copieRemplacement.splice(1, 1, "Youssef B.", "Karim");
console.log("splice remplacement :", copieRemplacement);

console.log("noms original intact :", noms);

const fusion = noms.slice(0, 2).concat(["Claire", "Karim"]);
console.log("concat :", fusion);
console.log("join :", fusion.join(" | "));

// ============================================================
// 8. SPREAD / REST / DESTRUCTURING
// ============================================================

console.log("\n=== 8. SPREAD / REST / DESTRUCTURING ===");

const copieEtudiants = [...etudiants];
console.log("Copie independante ?", copieEtudiants !== etudiants,
    "| longueur :", copieEtudiants.length);

// Destructuring de tableau
const [premier, deuxieme, ...reste] = etudiants;
console.log("Premier :", premier.nom,
    "| Deuxieme :", deuxieme.nom,
    "| Reste :", reste.map(e => e.nom));

// Destructuring d'objet avec valeur par defaut
const { nom, moyenne_generale, filiere = "Non definie" } = etudiants[0];
console.log("Objet :", nom, moyenne_generale, filiere);

// Renommage de proprietes
const { id: idSofia, nom: nomSofia } = etudiants[2];
console.log("Renommage :", idSofia, nomSofia);

// Rest parameters dans une fonction
function moyenneNotes(...valeurs) {
    return valeurs.reduce((acc, v) => acc + v, 0) / valeurs.length;
}
console.log("moyenneNotes(12, 15.5, 9, 18) :", fmt(moyenneNotes(12, 15.5, 9, 18)));

// Spread dans un tableau et dans un objet
const notesEtendues = [...notes, 20, ...notes.slice(0, 2)];
console.log("Notes etendues :", notesEtendues);

const aminaModifiee = { ...etudiants[0], moyenne_generale: 17 };
console.log("Copie modifiee :", aminaModifiee.nom, aminaModifiee.moyenne_generale,
    "| original :", etudiants[0].moyenne_generale);

// Echange de variables
let a = 1;
let b = 2;
[a, b] = [b, a];
console.log("Swap :", a, b);

function afficherGroupe(titre, ...nomsGroupe) {
    console.log(titre + " : " + nomsGroupe.join(", "));
}
afficherGroupe("Groupe", "Amina", "Sofia", "Claire");

// ============================================================
// 9. FLAT / FLATMAP
// ============================================================

console.log("\n=== 9. FLAT / FLATMAP ===");

const notesParEtudiant = [
    [15.5, 12],
    [13.8, 11, 14],
    [16.2, 15],
    [11.4]
];
console.log("Tableau imbrique :", notesParEtudiant);
console.log("flat() :", notesParEtudiant.flat());
console.log("flat(2) :", [[1, [2]], [3, [4]]].flat(2));

console.log("Toutes les competences (flatMap) :",
    etudiants.flatMap(e => e.competences));

console.log("Noms + competences (flatMap) :",
    etudiants.flatMap(e => e.competences.map(c => `${e.nom} : ${c}`)));

// ============================================================
// 10. SET : DEDUPLICATION ET OPERATIONS
// ============================================================

console.log("\n=== 10. SET ===");

const valeurs = [1, 2, 2, 3, 3, 3, 4];
const uniques = new Set(valeurs);
console.log("Valeurs :", valeurs);
console.log("Set :", uniques, "| taille :", uniques.size);
console.log("Set -> tableau :", [...uniques]);
console.log("has(3) :", uniques.has(3), "| has(9) :", uniques.has(9));

const toutesCompetences = etudiants.flatMap(e => e.competences);
const competencesUniques = [...new Set(toutesCompetences)].sort();
console.log("Competences uniques triees :", competencesUniques);

const setA = new Set([1, 2, 3, 4]);
const setB = new Set([3, 4, 5]);

const union = new Set([...setA, ...setB]);
const intersection = new Set([...setA].filter(x => setB.has(x)));
const difference = new Set([...setA].filter(x => !setB.has(x)));

console.log("Union :", [...union]);
console.log("Intersection :", [...intersection]);
console.log("Difference A - B :", [...difference]);

uniques.add(5);
uniques.delete(1);
console.log("Apres add(5) et delete(1) :", [...uniques]);

// ============================================================
// 11. REDUCE AVANCE : GROUPEMENT ET STATISTIQUES
// ============================================================

console.log("\n=== 11. REDUCE AVANCE ===");

const parFiliere = etudiants.reduce((acc, e) => {
    (acc[e.filiere] ??= []).push(e.nom);
    return acc;
}, {});
console.log("Groupement par filiere :", parFiliere);

const sommeParFiliere = etudiants.reduce((acc, e) => {
    acc[e.filiere] = (acc[e.filiere] ?? 0) + e.moyenne_generale;
    return acc;
}, {});
const sommesArrondies = Object.fromEntries(
    Object.entries(sommeParFiliere).map(([filiere, somme]) => [
        filiere,
        Number(somme.toFixed(2))
    ])
);
console.log("Somme des moyennes par filiere :", sommesArrondies);

const validesParFiliere = etudiants
    .filter(e => e.moyenne_generale >= 10)
    .reduce((acc, e) => {
        acc[e.filiere] = (acc[e.filiere] ?? 0) + 1;
        return acc;
    }, {});
console.log("Valides par filiere :", validesParFiliere);

const effectifParMention = etudiants.reduce((acc, e) => {
    const m = mention(e.moyenne_generale);
    if (!acc[m]) {
        acc[m] = [];
    }
    acc[m].push(e.nom);
    return acc;
}, {});
console.log("Noms par mention :", effectifParMention);

// ============================================================
// 12. SYNTHESE : CLASSEMENT ET BULLETIN
// ============================================================

console.log("\n=== 12. SYNTHESE : CLASSEMENT ET BULLETIN ===");

const classement = etudiants
    .filter(e => e.moyenne_generale >= 10)
    .sort((a, b) => b.moyenne_generale - a.moyenne_generale || a.nom.localeCompare(b.nom))
    .map((e, index) => ({
        rang: index + 1,
        nom: e.nom,
        moyenne: e.moyenne_generale,
        mention: mention(e.moyenne_generale)
    }));

console.log("Classement des etudiants valides :");
classement.forEach(e => {
    console.log(`  ${e.rang}. ${e.nom} - ${fmt(e.moyenne)} - ${e.mention}`);
});

const totalNotes = notes.reduce((acc, note) => acc + note, 0);

const bulletin = {
    effectif: etudiants.length,
    moyennePromo: Number((totalMoyennes / etudiants.length).toFixed(2)),
    meilleureMoyenne: Math.max(...etudiants.map(e => e.moyenne_generale)),
    moyenneDesNotes: Number((totalNotes / notes.length).toFixed(2)),
    competencesUniques: competencesUniques.length,
    filieres: Object.keys(parFiliere)
};

console.log("Resume :", bulletin);
console.log("\n=== FIN DU DAY 5 ===");
