// ============================================================
// DAY 7 - CLOSURES, GENERATEURS, ASYNCHRONE, REGEX ET E/S JSON/CSV
// ============================================================
// Au programme :
// 1. Closures et programmation fonctionnelle (currying, composition)
// 2. Iterateurs et generateurs (Symbol.iterator, function*, yield*)
// 3. Map, Set et WeakMap
// 4. Expressions regulieres (validation, groupes nommes, matchAll, replace)
// 5. Asynchrone deterministe (Promises, async/await, Promise.all/allSettled)
// 6. E/S JSON et CSV dans un dossier temporaire propre (node:fs/os/path)
// 7. Mini-projet : pipeline d'analyse de promotion, rapport JSON et CSV
//
// Fil rouge : les etudiants des days precedents (Amina, Youssef, Sofia, Amine, Nadia).
// Programme autonome ESM, deterministe, sans dependance externe ni fichier dans le depot.

import { existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join, resolve } from "node:path";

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

async function capturerAsync(action) {
    try {
        await action();
        return null;
    } catch (erreur) {
        return erreur;
    }
}

function avecDossierTemporaire(action) {
    const dossier = mkdtempSync(join(tmpdir(), "js50-day7-"));
    try {
        return action(dossier);
    } finally {
        rmSync(dossier, { recursive: true, force: true });
    }
}

console.log("============================================================");
console.log("DAY 7 - CLOSURES, GENERATEURS, ASYNCHRONE, REGEX ET E/S");
console.log("============================================================");

// ============================================================
// DONNEES DE DEPART
// ============================================================

const SEUIL_ADMISSION = 12.0;
const DOSSIER_DEPOT = resolve(import.meta.dirname);

const etudiants = [
    {
        id: 1,
        nom: "Amina",
        age: 20,
        moyenne: 15.5,
        filiere: "Informatique",
        competences: ["Python", "SQL", "Git"]
    },
    {
        id: 2,
        nom: "Youssef",
        age: 22,
        moyenne: 13.8,
        filiere: "Data",
        competences: ["Python", "Excel"]
    },
    {
        id: 3,
        nom: "Sofia",
        age: 21,
        moyenne: 16.2,
        filiere: "Informatique",
        competences: ["JavaScript", "Git", "SQL"]
    },
    {
        id: 4,
        nom: "Amine",
        age: 23,
        moyenne: 11.4,
        filiere: "Data",
        competences: ["Excel", "SQL"]
    },
    {
        id: 5,
        nom: "Nadia",
        age: 19,
        moyenne: 14.7,
        filiere: "Mathematiques",
        competences: ["Python", "R"]
    }
];

function mention(moyenne) {
    if (moyenne >= 14) {
        return "Bien";
    }
    if (moyenne >= 12) {
        return "Assez bien";
    }
    return "Insuffisant";
}

// ============================================================
// 1. CLOSURES ET PROGRAMMATION FONCTIONNELLE
// ============================================================

console.log("\n=== 1. CLOSURES ET PROGRAMMATION FONCTIONNELLE ===");

function creerCompteur(depart = 0) {
    let valeur = depart;
    return {
        incrementer() {
            valeur += 1;
            return valeur;
        },
        decrementer() {
            valeur -= 1;
            return valeur;
        },
        valeur() {
            return valeur;
        }
    };
}

const compteurA = creerCompteur();
const compteurB = creerCompteur(10);
compteurA.incrementer();
compteurA.incrementer();
compteurB.incrementer();
console.log(`Compteurs independants : A=${compteurA.valeur()}, B=${compteurB.valeur()}`);
verifier(compteurA.valeur() === 2 && compteurB.valeur() === 11,
    "closure : etats independants pour deux compteurs");
verifier(compteurA.decrementer() === 1 && compteurA.valeur() === 1,
    "closure : decrementer et relire la valeur");

function uneSeuleFois(fonction) {
    let dejaAppelee = false;
    let resultat;
    return (...parametres) => {
        if (!dejaAppelee) {
            dejaAppelee = true;
            resultat = fonction(...parametres);
        }
        return resultat;
    };
}

let executionsInitialisation = 0;
const initialiser = uneSeuleFois(() => {
    executionsInitialisation += 1;
    return "initialise";
});
verifier(initialiser() === "initialise" && initialiser() === "initialise" && executionsInitialisation === 1,
    "closure : fonction executable une seule fois");

function memoiser(fonction) {
    const cache = new Map();
    return (...parametres) => {
        const cle = JSON.stringify(parametres);
        if (cache.has(cle)) {
            return cache.get(cle);
        }
        const resultat = fonction(...parametres);
        cache.set(cle, resultat);
        return resultat;
    };
}

let appelsCarre = 0;
const carreMemoise = memoiser(nombre => {
    appelsCarre += 1;
    return nombre * nombre;
});
verifier(carreMemoise(4) === 16 && carreMemoise(4) === 16 && appelsCarre === 1,
    "memoisation : resultat servi par le cache");
verifier(carreMemoise(5) === 25 && appelsCarre === 2,
    "memoisation : nouvelle cle provoque un calcul");
verifier(carreMemoise(4) === 16 && appelsCarre === 2,
    "memoisation : ancienne cle toujours en cache");

function curry(fonction) {
    function accumuler(argumentsDejaLa) {
        return (...suivants) => {
            const tous = [...argumentsDejaLa, ...suivants];
            if (tous.length >= fonction.length) {
                return fonction(...tous);
            }
            return accumuler(tous);
        };
    }
    return accumuler([]);
}

const somme3 = curry((a, b, c) => a + b + c);
verifier(somme3(1)(2)(3) === 6 && somme3(1, 2)(3) === 6 &&
    somme3(1)(2, 3) === 6 && somme3(1, 2, 3) === 6,
    "curry : tous les groupements d'arguments");

const composer = (...fonctions) => valeur =>
    fonctions.reduceRight((accumulateur, fonction) => fonction(accumulateur), valeur);
const pipe = (...fonctions) => valeur =>
    fonctions.reduce((accumulateur, fonction) => fonction(accumulateur), valeur);

const transformation = composer(x => x + 1, x => x * 2);
verifier(transformation(5) === 11, "composer : application de droite a gauche");
const transformerTexte = pipe(
    texte => texte.trim(),
    texte => texte.toUpperCase(),
    texte => `${texte}!`
);
verifier(transformerTexte("  ruby  ") === "RUBY!",
    "pipe : application de gauche a droite");
verifier(composer()(42) === 42 && pipe()("ok") === "ok",
    "composer / pipe : identite sans fonction");

// ============================================================
// 2. ITERATEURS ET GENERATEURS
// ============================================================

console.log("\n=== 2. ITERATEURS ET GENERATEURS ===");

function* compterJusqua(nombre) {
    for (let i = 1; i <= nombre; i += 1) {
        yield i;
    }
}

verifier([...compterJusqua(5)].join(",") === "1,2,3,4,5",
    "generateur : yield dans une boucle");
verifier([...compterJusqua(0)].length === 0,
    "generateur : plage vide");
const [premier, deuxieme, ...reste] = compterJusqua(5);
verifier(premier === 1 && deuxieme === 2 && reste.join(",") === "3,4,5",
    "destructuring : recuperer les premiers elements d'un generateur");

const generateurTermine = compterJusqua(5);
verifier(generateurTermine.next().value === 1 &&
    generateurTermine.return("stop").value === "stop" &&
    generateurTermine.next().done === true,
    "generateur : return() termine l'iteration");

function* naturels() {
    let n = 0;
    while (true) {
        n += 1;
        yield n;
    }
}

function prendre(generateur, nombre) {
    const resultat = [];
    for (const valeur of generateur) {
        resultat.push(valeur);
        if (resultat.length >= nombre) {
            break;
        }
    }
    return resultat;
}

verifier(prendre(naturels(), 5).join(",") === "1,2,3,4,5",
    "generateur infini + break : 5 premiers naturels");

function* pairs(nombre) {
    for (let i = 2; i <= 2 * nombre; i += 2) {
        yield i;
    }
}

function* nombresEtPaires(nombre) {
    yield "debut";
    yield* pairs(nombre);
    yield "fin";
}

verifier([...nombresEtPaires(3)].join(",") === "debut,2,4,6,fin",
    "yield* : delegation a un autre generateur");

function* accumulateur() {
    let total = 0;
    while (true) {
        const valeur = yield total;
        if (valeur === undefined) {
            return total;
        }
        total += valeur;
    }
}

const accumulateurGen = accumulateur();
verifier(accumulateurGen.next().value === 0,
    "generateur : valeur initiale yield");
verifier(accumulateurGen.next(5).value === 5 && accumulateurGen.next(7).value === 12,
    "generateur : next(valeur) envoie une valeur dans le yield");
verifier(accumulateurGen.next().done === true && accumulateurGen.next().done === true,
    "generateur : iteration terminee");

class PromotionIterable {
    #etudiants;

    constructor(liste) {
        this.#etudiants = liste;
    }

    *[Symbol.iterator]() {
        for (const etudiant of this.#etudiants) {
            yield { ...etudiant, admis: etudiant.moyenne >= SEUIL_ADMISSION };
        }
    }
}

const promotionIterable = new PromotionIterable(etudiants);
verifier(PromotionIterable.prototype[Symbol.iterator] instanceof Function,
    "iterable personnalise : methode Symbol.iterator");
verifier([...promotionIterable].length === 5,
    "iterable personnalise : spread");
verifier([...promotionIterable].filter(e => e.admis).map(e => e.nom).join(",") === "Amina,Youssef,Sofia,Nadia",
    "iterable personnalise : yield enrichi avec admis");
const premierParcours = [...promotionIterable];
const secondParcours = [...promotionIterable];
verifier(premierParcours[0] !== secondParcours[0] && premierParcours[0].nom === "Amina",
    "iterable personnalise : nouveaux objets a chaque parcours");

// ============================================================
// 3. MAP, SET ET WEAKMAP
// ============================================================

console.log("\n=== 3. MAP, SET ET WEAKMAP ===");

const notesParNom = new Map(etudiants.map(etudiant => [etudiant.nom, etudiant.moyenne]));
verifier(notesParNom.size === 5 && notesParNom.get("Sofia") === 16.2,
    "Map : construction depuis un tableau de paires");
verifier([...notesParNom.keys()].join(",") === "Amina,Youssef,Sofia,Amine,Nadia",
    "Map : ordre d'insertion conserve");
notesParNom.set("Karim", 12.5);
notesParNom.delete("Amine");
verifier(notesParNom.size === 5 && notesParNom.has("Karim") && !notesParNom.has("Amine"),
    "Map : set / delete / has");

const cle1 = { id: 1 };
const cle2 = { id: 1 };
const mapObjets = new Map([[cle1, "Amina"], [cle2, "Youssef"]]);
verifier(mapObjets.size === 2 && mapObjets.get(cle1) === "Amina" && mapObjets.get(cle2) === "Youssef",
    "Map : cles objets comparees par reference");

const cumulsParFiliere = new Map();
for (const etudiant of etudiants) {
    cumulsParFiliere.set(
        etudiant.filiere,
        (cumulsParFiliere.get(etudiant.filiere) ?? 0) + etudiant.moyenne
    );
}
verifier([...cumulsParFiliere.keys()].join(",") === "Informatique,Data,Mathematiques" &&
    proche(cumulsParFiliere.get("Informatique"), 31.7) &&
    proche(cumulsParFiliere.get("Data"), 25.2) &&
    proche(cumulsParFiliere.get("Mathematiques"), 14.7),
    "Map : accumulation des moyennes par filiere");

const groupesParFiliere = etudiants.reduce((acc, etudiant) => {
    const groupe = acc.get(etudiant.filiere) ?? [];
    groupe.push(etudiant.nom);
    acc.set(etudiant.filiere, groupe);
    return acc;
}, new Map());
verifier(groupesParFiliere.size === 3 &&
    groupesParFiliere.get("Informatique").join(",") === "Amina,Sofia" &&
    groupesParFiliere.get("Data").join(",") === "Youssef,Amine",
    "Map : groupement par filiere avec reduce");

const competencesUniques = new Set(etudiants.flatMap(etudiant => etudiant.competences));
verifier(competencesUniques.size === 6 &&
    [...competencesUniques].join(",") === "Python,SQL,Git,Excel,JavaScript,R",
    "Set : competences uniques dans l'ordre d'apparition");

const setA = new Set(["Python", "SQL", "Git"]);
const setB = new Set(["JavaScript", "Git", "SQL"]);
const union = new Set([...setA, ...setB]);
const intersection = new Set([...setA].filter(x => setB.has(x)));
const difference = new Set([...setA].filter(x => !setB.has(x)));
verifier([...union].join(",") === "Python,SQL,Git,JavaScript" &&
    [...intersection].join(",") === "SQL,Git" &&
    [...difference].join(",") === "Python",
    "Set : union, intersection et difference");

const metadonnees = new WeakMap();
const etudiantReference = etudiants[0];
metadonnees.set(etudiantReference, { inscrit: true });
verifier(metadonnees.has(etudiantReference) && metadonnees.get(etudiantReference).inscrit === true,
    "WeakMap : metadonnees associees a un objet");
verifier(capturer(() => metadonnees.set("Amina", 1)) instanceof TypeError,
    "WeakMap : cles primitives refusees");
metadonnees.delete(etudiantReference);
verifier(!metadonnees.has(etudiantReference), "WeakMap : delete");

// ============================================================
// 4. EXPRESSIONS REGULIERES
// ============================================================

console.log("\n=== 4. EXPRESSIONS REGULIERES ===");

const EMAIL_REGEX = /^(?<utilisateur>[a-z0-9._%+-]+)@(?<domaine>[a-z0-9.-]+\.[a-z]{2,})$/i;
const EMAIL_TEXTE_REGEX = /(?<utilisateur>[a-z0-9._%+-]+)@(?<domaine>[a-z0-9.-]+\.[a-z]{2,})/gi;
const CODE_ETUDIANT_REGEX = /^ETUD-\d{3}$/;
const NOMBRE_DECIMAL_REGEX = /\d+\.\d+/g;
const MOT_DE_PASSE_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;

const emailsValides = ["amina@univ.ma", "youssef.bs@example.com", "sofia+ruby@ecole.org"];
const emailsInvalides = ["amina@", "amina.univ.ma", "a b@univ.ma", "@univ.ma", "sofia@ecole"];
console.log(`E-mails valides : ${emailsValides.join(", ")}`);
verifier(emailsValides.every(email => EMAIL_REGEX.test(email)),
    "regex : adresses e-mail valides acceptees");
verifier(emailsInvalides.every(email => !EMAIL_REGEX.test(email)),
    "regex : adresses e-mail invalides rejetees");

const correspondanceEmail = EMAIL_REGEX.exec("amina.benali@univ.ma");
console.log(`Email analyse : ${correspondanceEmail.groups.utilisateur} @ ${correspondanceEmail.groups.domaine}`);
verifier(correspondanceEmail.index === 0 &&
    correspondanceEmail.groups.utilisateur === "amina.benali" &&
    correspondanceEmail.groups.domaine === "univ.ma",
    "regex : groupes nommes utilisateur et domaine");
verifier(correspondanceEmail[1] === "amina.benali" && correspondanceEmail[2] === "univ.ma",
    "regex : groupes numerotes accessibles");

const codesValides = ["ETUD-001", "ETUD-042", "ETUD-999"];
const codesInvalides = ["ETUD-01", "ETUD-0001", "etud-001", "ETU-001"];
verifier(codesValides.every(code => CODE_ETUDIANT_REGEX.test(code)),
    "regex : codes etudiants valides");
verifier(codesInvalides.every(code => !CODE_ETUDIANT_REGEX.test(code)),
    "regex : codes etudiants invalides rejetes");

verifier(MOT_DE_PASSE_REGEX.test("Ruby2027") &&
    !MOT_DE_PASSE_REGEX.test("ruby2027") &&
    !MOT_DE_PASSE_REGEX.test("RUBY2027") &&
    !MOT_DE_PASSE_REGEX.test("Ruby27"),
    "regex : lookahead pour un mot de passe fort");

const texteNotes = "Notes : 15.5, 13.8 et 16.2 ; moyenne 15.17.";
const notesTexte = [...texteNotes.matchAll(NOMBRE_DECIMAL_REGEX)].map(m => Number(m[0]));
console.log(`Nombres extraits : ${notesTexte.join(", ")}`);
verifier(notesTexte.join(",") === "15.5,13.8,16.2,15.17",
    "matchAll : extraction des nombres decimaux");
verifier(proche(notesTexte.reduce((total, note) => total + note, 0), 60.67),
    "matchAll : somme des nombres extraits");

const texteDates = "2026-09-01, 2026-12-31 et 2027-01-01";
const dates = [...texteDates.matchAll(/(\d{4})-(\d{2})-(\d{2})/g)];
verifier(dates.length === 3 && dates[0][1] === "2026" && dates[2][0] === "2027-01-01",
    "matchAll : groupes captures pour des dates ISO");
verifier(dates.map(m => m.slice(1).join("/")).join(", ") === "2026/09/01, 2026/12/31, 2027/01/01",
    "matchAll : reconstruction des dates");

const annuaire = "Amina <amina@univ.ma>, Sofia <sofia@univ.ma>, Youssef <youssef@example.com>";
const correspondancesEmails = [...annuaire.matchAll(EMAIL_TEXTE_REGEX)];
const anonymise = annuaire.replace(EMAIL_TEXTE_REGEX, "[email]");
verifier(correspondancesEmails.length === 3 && anonymise === "Amina <[email]>, Sofia <[email]>, Youssef <[email]>",
    "replace avec regex globale : anonymisation des e-mails");
const domaines = [...new Set(correspondancesEmails.map(m => m.groups.domaine))].sort();
verifier(domaines.join(",") === "example.com,univ.ma",
    "matchAll : domaines distincts extraits");

const nomSale = "  Amina    Benali  ";
verifier(nomSale.replace(/\s+/g, " ").trim() === "Amina Benali",
    "replace global + trim : normalisation des espaces");
verifier("Python; SQL, Git ;Excel".split(/\s*[,;]\s*/).join(",") === "Python,SQL,Git,Excel",
    "split avec regex : separateurs virgule et point-virgule");
verifier("ruby ruby RUBY".replace(/ruby/i, "Ruby") === "Ruby ruby RUBY" &&
    "ruby ruby RUBY".replace(/ruby/gi, "Ruby") === "Ruby Ruby Ruby",
    "replace : premiere occurrence ou toutes les occurrences");
verifier(EMAIL_TEXTE_REGEX.flags.includes("g") && EMAIL_TEXTE_REGEX.flags.includes("i"),
    "regex : drapeaux globaux et insensibles a la casse");

// ============================================================
// 5. ASYNCHRONE DETERMINISTE
// ============================================================

async function testerAsynchrone() {
    console.log("\n=== 5. ASYNCHRONE DETERMINISTE ===");

    const promesse = new Promise(resoudre => resoudre(42));
    const valeurPromise = await promesse;
    verifier(valeurPromise === 42, "Promise : resolve et await");

    const rejet = await capturerAsync(() => Promise.reject(new Error("echec")));
    verifier(rejet instanceof Error && rejet.message === "echec",
        "Promise : rejet capture par await");

    const ordre = [];
    const promesseMicrotache = Promise.resolve("A").then(valeur => {
        ordre.push("microtache");
        return `${valeur}!`;
    });
    ordre.push("synchrone");
    const resultatMicrotache = await promesseMicrotache;
    verifier(ordre.join(",") === "synchrone,microtache" && resultatMicrotache === "A!",
        "microtaches : execution apres le code synchrone");

    const journal = [];
    const tache1 = Promise.resolve("un").then(valeur => {
        journal.push(valeur);
        return `${valeur}!`;
    });
    const tache2 = Promise.resolve("deux").then(valeur => {
        journal.push(valeur);
        return `${valeur}!`;
    });
    const resultatsAll = await Promise.all([tache1, tache2]);
    verifier(journal.join(",") === "un,deux" && resultatsAll.join(",") === "un!,deux!",
        "Promise.all : ordre des resultats conserve");

    const resultatsAllSettled = await Promise.allSettled([
        Promise.resolve(10),
        Promise.reject(new Error("note invalide")),
        Promise.resolve(20)
    ]);
    verifier(resultatsAllSettled.length === 3 &&
        resultatsAllSettled[0].status === "fulfilled" && resultatsAllSettled[0].value === 10 &&
        resultatsAllSettled[1].status === "rejected" && resultatsAllSettled[1].reason.message === "note invalide" &&
        resultatsAllSettled[2].status === "fulfilled" && resultatsAllSettled[2].value === 20,
        "Promise.allSettled : succes et echec conserves dans l'ordre");

    const erreurAll = await capturerAsync(() => Promise.all([
        Promise.resolve(1),
        Promise.reject(new Error("boom")),
        Promise.resolve(3)
    ]));
    verifier(erreurAll instanceof Error && erreurAll.message === "boom",
        "Promise.all : rejette des qu'une promesse echoue");

    const gagnant = await Promise.race([Promise.resolve("A"), Promise.resolve("B")]);
    verifier(gagnant === "A", "Promise.race : la premiere promesse resolue gagne");

    const premierSucces = await Promise.any([
        Promise.reject(new Error("echec 1")),
        Promise.resolve("ok"),
        Promise.resolve("plus tard")
    ]);
    verifier(premierSucces === "ok", "Promise.any : premier succes retenu");
    const erreurAny = await capturerAsync(() => Promise.any([
        Promise.reject(new Error("a")),
        Promise.reject(new Error("b"))
    ]));
    verifier(erreurAny instanceof AggregateError && erreurAny.errors.length === 2,
        "Promise.any : AggregateError si toutes echouent");

    async function diviserAsync(a, b) {
        const journalDivision = [];
        try {
            if (b === 0) {
                throw new RangeError("Division par zero impossible");
            }
            journalDivision.push("[try] division effectuee");
            return { resultat: a / b, journal: journalDivision };
        } catch (erreur) {
            journalDivision.push(`[catch] ${erreur.name} : ${erreur.message}`);
            return { resultat: null, journal: journalDivision };
        } finally {
            journalDivision.push("[finally] fin de diviser");
        }
    }

    const divisionOk = await diviserAsync(10, 2);
    verifier(divisionOk.resultat === 5 && divisionOk.journal.length === 2 &&
        divisionOk.journal[0] === "[try] division effectuee" &&
        divisionOk.journal[1] === "[finally] fin de diviser",
        "async/await : try et finally pour un cas nominal");
    const divisionKo = await diviserAsync(10, 0);
    verifier(divisionKo.resultat === null && divisionKo.journal.length === 2 &&
        divisionKo.journal[0].includes("RangeError") &&
        divisionKo.journal[1] === "[finally] fin de diviser",
        "async/await : catch et finally sur division par zero");

    let finallyExecute = false;
    async function avecFinally() {
        try {
            return "ok";
        } finally {
            finallyExecute = true;
        }
    }
    const valeurFinally = await avecFinally();
    verifier(valeurFinally === "ok" && finallyExecute,
        "async/await : finally execute avant la resolution");

    async function echouerAsync() {
        throw new RangeError("echec async");
    }
    const erreurAsync = await capturerAsync(() => echouerAsync());
    verifier(erreurAsync instanceof RangeError && erreurAsync.message === "echec async",
        "async/await : exception propagee dans la promesse");

    async function doublerAsync(valeur) {
        await Promise.resolve();
        return valeur * 2;
    }
    const valeursDoublees = await Promise.all([1, 2, 3].map(doublerAsync));
    verifier(valeursDoublees.join(",") === "2,4,6",
        "async/await + map + Promise.all : traitements paralleles");

    const etapes = [];
    for (const nombre of [1, 2, 3]) {
        etapes.push(await Promise.resolve(nombre * 10));
    }
    verifier(etapes.join(",") === "10,20,30",
        "await sequentiel : ordre conserve");

    async function* compterAsync(nombre) {
        for (let i = 1; i <= nombre; i += 1) {
            await Promise.resolve();
            yield i;
        }
    }
    const valeursAsync = [];
    for await (const valeur of compterAsync(4)) {
        valeursAsync.push(valeur);
    }
    verifier(valeursAsync.join(",") === "1,2,3,4",
        "for await...of : generateur asynchrone");
}

await testerAsynchrone();

// ============================================================
// 6. ENTREES/SORTIES JSON ET CSV DANS UN DOSSIER TEMPORAIRE
// ============================================================

console.log("\n=== 6. ENTREES/SORTIES JSON ET CSV DANS UN DOSSIER TEMPORAIRE ===");

function exporterCsv(liste, chemin) {
    const entetes = "id,nom,age,moyenne,filiere,competences";
    const lignes = liste.map(etudiant => [
        etudiant.id,
        etudiant.nom,
        etudiant.age,
        etudiant.moyenne,
        etudiant.filiere,
        etudiant.competences.join(";")
    ].join(","));
    writeFileSync(chemin, `${[entetes, ...lignes].join("\n")}\n`, "utf8");
}

function importerCsv(chemin) {
    const lignes = readFileSync(chemin, "utf8").trim().split(/\r?\n/);
    const entetes = lignes.shift().split(",");
    return lignes.map(ligne => {
        const valeurs = ligne.split(",");
        const champs = Object.fromEntries(
            entetes.map((entete, index) => [entete, valeurs[index]])
        );
        return {
            id: Number(champs.id),
            nom: champs.nom,
            age: Number(champs.age),
            moyenne: Number(champs.moyenne),
            filiere: champs.filiere,
            competences: champs.competences === "" ? [] : champs.competences.split(";")
        };
    });
}

function exporterJson(valeur, chemin) {
    writeFileSync(chemin, JSON.stringify(valeur, null, 2), "utf8");
}

function importerJson(chemin) {
    return JSON.parse(readFileSync(chemin, "utf8"));
}

let dossier6 = null;
const fichiers6 = [];

avecDossierTemporaire(dossier => {
    dossier6 = dossier;
    const cheminCsv = join(dossier, "etudiants.csv");
    const cheminJson = join(dossier, "etudiants.json");
    const cheminUnicode = join(dossier, "unicode.json");
    const cheminInvalide = join(dossier, "invalide.json");
    fichiers6.push(cheminCsv, cheminJson, cheminUnicode, cheminInvalide);

    exporterCsv(etudiants, cheminCsv);
    exporterJson(etudiants, cheminJson);
    writeFileSync(cheminUnicode, JSON.stringify({ message: "R\u00e9ussi" }), "utf8");
    writeFileSync(cheminInvalide, "{invalide", "utf8");

    verifier(existsSync(cheminCsv) && existsSync(cheminJson) && existsSync(cheminUnicode),
        "E/S : fichiers crees dans le dossier temporaire");
    const dossierHorsDepot = !resolve(dossier).toLowerCase().startsWith(DOSSIER_DEPOT.toLowerCase());
    verifier(dossierHorsDepot, "dossier temporaire situe hors du depot");

    const contenuCsv = readFileSync(cheminCsv, "utf8");
    const lignesCsv = contenuCsv.trim().split(/\r?\n/);
    verifier(lignesCsv.length === 6 && lignesCsv[0] === "id,nom,age,moyenne,filiere,competences",
        "CSV : en-tete et 5 lignes");
    verifier(lignesCsv[1] === "1,Amina,20,15.5,Informatique,Python;SQL;Git",
        "CSV : premiere ligne conforme");
    const etudiantsCsv = importerCsv(cheminCsv);
    verifier(etudiantsCsv.length === 5 &&
        JSON.stringify(etudiantsCsv) === JSON.stringify(etudiants),
        "CSV : reimport fidele des 5 etudiants");
    verifier(etudiantsCsv[3].nom === "Amine" && etudiantsCsv[3].competences.join("|") === "Excel|SQL",
        "CSV : types et competences restaures");

    const contenuJson = readFileSync(cheminJson, "utf8");
    const jsonRelu = importerJson(cheminJson);
    verifier(Array.isArray(jsonRelu) && jsonRelu.length === 5,
        "JSON : tableau de 5 etudiants");
    verifier(jsonRelu[0].nom === "Amina" && jsonRelu[0].moyenne === 15.5 &&
        Array.isArray(jsonRelu[0].competences),
        "JSON : types conserves");
    verifier(JSON.stringify(jsonRelu) === JSON.stringify(etudiants),
        "JSON : aller-retour fidele");
    verifier(contenuJson.startsWith("[") && contenuJson.includes('"nom": "Amina"') &&
        contenuJson.includes('"competences": ['),
        "JSON : format lisible et champs attendus");

    const unicodeRelu = importerJson(cheminUnicode);
    verifier(unicodeRelu.message === "R\u00e9ussi",
        "JSON : accents UTF-8 conserves");

    const erreurAbsent = capturer(() => readFileSync(join(dossier, "absent.txt"), "utf8"));
    verifier(erreurAbsent instanceof Error && erreurAbsent.code === "ENOENT",
        "E/S : fichier absent leve ENOENT");
    const erreurJson = capturer(() => importerJson(cheminInvalide));
    verifier(erreurJson instanceof SyntaxError,
        "JSON : fichier invalide leve SyntaxError");
});

verifier(dossier6 !== null && !existsSync(dossier6),
    "nettoyage : dossier temporaire supprime");
verifier(fichiers6.length === 4 && fichiers6.every(chemin => !existsSync(chemin)),
    "nettoyage : fichiers CSV et JSON supprimes");

// ============================================================
// 7. MINI-PROJET : PIPELINE FONCTIONNEL, RAPPORT JSON ET CSV
// ============================================================

console.log("\n=== 7. MINI-PROJET : PIPELINE FONCTIONNEL, RAPPORT JSON ET CSV ===");

const emailsPromotion = new Map([
    ["Amina", "amina.benali@univ.ma"],
    ["Youssef", "youssef.bs@example.com"],
    ["Sofia", "sofia@ecole.org"],
    ["Amine", "amine@univ.ma"],
    ["Nadia", "nadia@univ.ma"]
]);

function normaliserEmail(email) {
    return email.trim().toLowerCase();
}

const etudiantsAvecEmail = etudiants.map(etudiant => ({
    ...etudiant,
    email: emailsPromotion.get(etudiant.nom)
}));

const filtrePar = curry((predicat, liste) => liste.filter(predicat));
const transformerPar = curry((transformation, liste) => liste.map(transformation));
const garderAdmis = filtrePar(etudiant => etudiant.moyenne >= SEUIL_ADMISSION);

function classerEtudiants(liste) {
    return [...liste].sort((a, b) => b.moyenne - a.moyenne || a.id - b.id);
}

const preparerClassement = pipe(
    classerEtudiants,
    transformerPar(etudiant => ({
        ...etudiant,
        mention: mention(etudiant.moyenne)
    }))
);

function* classementAvecRangs(liste) {
    let rang = 0;
    let moyennePrecedente = null;
    for (let index = 0; index < liste.length; index += 1) {
        const etudiant = liste[index];
        if (index === 0 || etudiant.moyenne !== moyennePrecedente) {
            rang = index + 1;
            moyennePrecedente = etudiant.moyenne;
        }
        yield { ...etudiant, rang };
    }
}

async function preparerBulletin(etudiant) {
    await Promise.resolve();
    return {
        rang: etudiant.rang,
        id: etudiant.id,
        nom: etudiant.nom,
        moyenne: etudiant.moyenne,
        mention: etudiant.mention,
        email: etudiant.email,
        filiere: etudiant.filiere
    };
}

async function preparerBulletins(liste) {
    return Promise.all(liste.map(etudiant => preparerBulletin(etudiant)));
}

function moyenneArrondie(liste) {
    if (liste.length === 0) {
        return 0;
    }
    const total = liste.reduce((accumulateur, etudiant) => accumulateur + etudiant.moyenne, 0);
    return Number((total / liste.length).toFixed(2));
}

function statistiquesPromotion(liste) {
    const admis = liste.filter(etudiant => etudiant.moyenne >= SEUIL_ADMISSION);
    const parFiliere = new Map();
    const mentions = new Map([
        ["Bien", 0],
        ["Assez bien", 0],
        ["Insuffisant", 0]
    ]);
    const competences = new Map();

    for (const etudiant of liste) {
        const cumul = parFiliere.get(etudiant.filiere) ?? { effectif: 0, total: 0 };
        cumul.effectif += 1;
        cumul.total += etudiant.moyenne;
        parFiliere.set(etudiant.filiere, cumul);

        const cleMention = mention(etudiant.moyenne);
        mentions.set(cleMention, mentions.get(cleMention) + 1);

        for (const competence of etudiant.competences) {
            competences.set(competence, (competences.get(competence) ?? 0) + 1);
        }
    }

    const parFiliereTriee = [...parFiliere.entries()]
        .sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0))
        .map(([filiere, cumul]) => ({
            filiere,
            effectif: cumul.effectif,
            moyenne: Number((cumul.total / cumul.effectif).toFixed(2))
        }));

    const competencesTriees = [...competences.entries()]
        .sort(([nomA, nombreA], [nomB, nombreB]) =>
            nombreB - nombreA || (nomA < nomB ? -1 : nomA > nomB ? 1 : 0))
        .map(([competence, occurrences]) => ({ competence, occurrences }));

    return {
        effectif: liste.length,
        admis: admis.length,
        non_admis: liste.length - admis.length,
        taux_reussite: liste.length === 0
            ? 0
            : Number(((admis.length / liste.length) * 100).toFixed(2)),
        moyenne_generale: moyenneArrondie(liste),
        moyenne_admis: moyenneArrondie(admis),
        mentions: Object.fromEntries(mentions),
        par_filiere: parFiliereTriee,
        competences: competencesTriees
    };
}

function construireRapport(liste, classement) {
    return {
        promotion: "Promotion 2027",
        ...statistiquesPromotion(liste),
        classement
    };
}

const ENTETES_CLASSEMENT = ["rang", "id", "nom", "moyenne", "mention", "email", "filiere"];

function exporterClassementCsv(liste, chemin) {
    const lignes = liste.map(etudiant =>
        ENTETES_CLASSEMENT.map(champ => etudiant[champ]).join(",")
    );
    writeFileSync(chemin, `${[ENTETES_CLASSEMENT.join(","), ...lignes].join("\n")}\n`, "utf8");
}

function importerClassementCsv(chemin) {
    const lignes = readFileSync(chemin, "utf8").trim().split(/\r?\n/);
    const entetes = lignes.shift().split(",");
    return lignes.map(ligne => {
        const valeurs = ligne.split(",");
        const champs = Object.fromEntries(
            entetes.map((entete, index) => [entete, valeurs[index]])
        );
        return {
            rang: Number(champs.rang),
            id: Number(champs.id),
            nom: champs.nom,
            moyenne: Number(champs.moyenne),
            mention: champs.mention,
            email: champs.email,
            filiere: champs.filiere
        };
    });
}

async function avecDossierTemporaireAsync(action) {
    const dossier = mkdtempSync(join(tmpdir(), "js50-day7-projet-"));
    try {
        return await action(dossier);
    } finally {
        rmSync(dossier, { recursive: true, force: true });
    }
}

// Verification des contacts avec les expressions regulieres du module.
verifier(etudiantsAvecEmail.length === 5 &&
    etudiantsAvecEmail.every(etudiant => EMAIL_REGEX.test(normaliserEmail(etudiant.email))),
    "mini-projet : les 5 adresses e-mail sont valides");
verifier(normaliserEmail("  Amina.Benali@UNIV.MA ") === "amina.benali@univ.ma",
    "mini-projet : normalisation d'une adresse e-mail");
verifier(!Object.hasOwn(etudiants[0], "email") && Object.hasOwn(etudiantsAvecEmail[0], "email"),
    "mini-projet : les donnees d'origine ne sont pas modifiees");

// Pipeline fonctionnel : tri, transformation ; filtre curry utilise a part.
const classementPipeline = preparerClassement(etudiantsAvecEmail);
console.log("Etudiants tries par le pipeline :");
classementPipeline.forEach(etudiant =>
    console.log(`  ${etudiant.nom} - ${fmt(etudiant.moyenne)}/20 (${etudiant.mention})`)
);

verifier(garderAdmis(etudiantsAvecEmail).map(e => e.nom).join(",") === "Amina,Youssef,Sofia,Nadia",
    "pipeline : filtre curry garderAdmis");
verifier(classerEtudiants(garderAdmis(etudiantsAvecEmail)).map(e => e.nom).join(" > ") ===
    "Sofia > Amina > Nadia > Youssef",
    "pipeline : admis tries par moyenne decroissante");
verifier(classementPipeline.map(e => e.nom).join(" > ") === "Sofia > Amina > Nadia > Youssef > Amine",
    "pipeline : classement complet par moyenne decroissante");
verifier(classementPipeline[0].mention === "Bien" &&
    classementPipeline[3].mention === "Assez bien" &&
    classementPipeline[4].mention === "Insuffisant",
    "pipeline : mention calculee pour chaque etudiant");
verifier(!Object.hasOwn(etudiantsAvecEmail[0], "mention") &&
    Object.hasOwn(etudiantsAvecEmail[0], "email"),
    "pipeline : transformation sans mutation de la source");

// Generateur de rangs (classement sportif : 1, 1, 3 en cas d'egalite).
const classementRangs = [...classementAvecRangs(classementPipeline)];
verifier(classementRangs.map(e => e.rang).join(",") === "1,2,3,4,5",
    "generateur de rangs : rangs 1 a 5");
verifier(classementRangs[0].nom === "Sofia" && classementRangs[0].rang === 1 &&
    classementRangs[4].nom === "Amine" && classementRangs[4].rang === 5,
    "generateur de rangs : premier et dernier");
const exAequoRangs = [...classementAvecRangs([
    { nom: "Alpha", moyenne: 15.0 },
    { nom: "Beta", moyenne: 15.0 },
    { nom: "Gamma", moyenne: 14.0 }
])];
verifier(exAequoRangs.map(e => e.rang).join(",") === "1,1,3",
    "generateur de rangs : ex aequo puis saut de rang");
verifier([...classementAvecRangs([])].length === 0,
    "generateur de rangs : liste vide");

// Preparation asynchrone et deterministe des bulletins.
const bulletins = await preparerBulletins(classementRangs);
verifier(Array.isArray(bulletins) && bulletins.length === 5,
    "bulletins async : 5 bulletins produits avec Promise.all");
verifier(bulletins.map(b => b.nom).join(",") === "Sofia,Amina,Nadia,Youssef,Amine",
    "bulletins async : ordre du classement conserve");
verifier(bulletins[0].rang === 1 && bulletins[0].mention === "Bien" &&
    bulletins[0].email === "sofia@ecole.org",
    "bulletins async : rang, mention et e-mail de Sofia");
verifier(bulletins.every(b => Object.keys(b).join(",") === "rang,id,nom,moyenne,mention,email,filiere"),
    "bulletins async : champs dans un ordre deterministe");

// Statistiques calculees avec Map, Set et reduce.
const statistiques = statistiquesPromotion(etudiants);
verifier(statistiques.effectif === 5 && statistiques.admis === 4 && statistiques.non_admis === 1,
    "statistiques : effectif, admis et non admis");
verifier(statistiques.taux_reussite === 80 &&
    proche(statistiques.moyenne_generale, 14.32) &&
    proche(statistiques.moyenne_admis, 15.05),
    "statistiques : taux de reussite et moyennes");
verifier(statistiques.mentions.Bien === 3 && statistiques.mentions["Assez bien"] === 1 &&
    statistiques.mentions.Insuffisant === 1,
    "statistiques : repartition des mentions");
verifier(statistiques.par_filiere.map(f => f.filiere).join(",") === "Data,Informatique,Mathematiques",
    "statistiques : filieres triees");
verifier(statistiques.par_filiere[0].effectif === 2 && proche(statistiques.par_filiere[0].moyenne, 12.6) &&
    statistiques.par_filiere[1].effectif === 2 && proche(statistiques.par_filiere[1].moyenne, 15.85) &&
    statistiques.par_filiere[2].effectif === 1 && proche(statistiques.par_filiere[2].moyenne, 14.7),
    "statistiques : effectifs et moyennes par filiere");
verifier(statistiques.competences.map(c => c.competence).join(",") === "Python,SQL,Excel,Git,JavaScript,R",
    "statistiques : competences triees par occurrences puis nom");
verifier(statistiques.competences[0].occurrences === 3 && statistiques.competences[1].occurrences === 3 &&
    statistiques.competences[2].occurrences === 2 && statistiques.competences[3].occurrences === 2 &&
    statistiques.competences[4].occurrences === 1 && statistiques.competences[5].occurrences === 1,
    "statistiques : nombre d'occurrences des competences");

const statistiquesVides = statistiquesPromotion([]);
verifier(statistiquesVides.effectif === 0 && statistiquesVides.admis === 0 &&
    statistiquesVides.non_admis === 0 && statistiquesVides.taux_reussite === 0 &&
    statistiquesVides.moyenne_generale === 0 && statistiquesVides.moyenne_admis === 0,
    "statistiques : indicateurs a zero sur liste vide");
verifier(statistiquesVides.mentions.Bien === 0 && statistiquesVides.mentions["Assez bien"] === 0 &&
    statistiquesVides.mentions.Insuffisant === 0 &&
    statistiquesVides.par_filiere.length === 0 && statistiquesVides.competences.length === 0,
    "statistiques : mentions, filieres et competences vides");

// Rapport final et export JSON/CSV dans un dossier temporaire nettoye.
const rapport = construireRapport(etudiants, bulletins);
verifier(rapport.promotion === "Promotion 2027" && rapport.classement === bulletins,
    "rapport : intitule et classement rattache");
verifier(JSON.stringify(Object.keys(rapport)) ===
    JSON.stringify(["promotion", "effectif", "admis", "non_admis", "taux_reussite",
        "moyenne_generale", "moyenne_admis", "mentions", "par_filiere", "competences", "classement"]),
    "rapport : ordre des cles stable");
verifier(rapport.classement[0].nom === "Sofia" && rapport.classement[0].mention === "Bien" &&
    rapport.classement[4].nom === "Amine" && rapport.classement[4].mention === "Insuffisant",
    "rapport : classement complet avec mentions");

let dossierProjet = null;
let cheminsProjet = [];
let contenuCsvProjet = "";

await avecDossierTemporaireAsync(async dossier => {
    dossierProjet = dossier;
    const cheminJson = join(dossier, "rapport.json");
    const cheminCsv = join(dossier, "classement.csv");
    cheminsProjet = [cheminJson, cheminCsv];

    writeFileSync(cheminJson, `${JSON.stringify(rapport, null, 2)}\n`, "utf8");
    exporterClassementCsv(bulletins, cheminCsv);

    verifier(existsSync(cheminJson) && existsSync(cheminCsv),
        "export : rapport JSON et classement CSV crees");
    verifier(!resolve(dossier).toLowerCase().startsWith(DOSSIER_DEPOT.toLowerCase()),
        "export : dossier temporaire situe hors du depot");

    const contenuJson = readFileSync(cheminJson, "utf8");
    const rapportRelu = importerJson(cheminJson);
    verifier(contenuJson.startsWith("{\n  \"promotion\": \"Promotion 2027\"") &&
        contenuJson.includes("\"classement\": ["),
        "export JSON : contenu indent et lisible");
    verifier(JSON.stringify(rapportRelu) === JSON.stringify(rapport),
        "export JSON : aller-retour fidele du rapport");
    verifier(rapportRelu.taux_reussite === 80 && proche(rapportRelu.moyenne_generale, 14.32) &&
        rapportRelu.classement[0].email === "sofia@ecole.org" &&
        rapportRelu.classement[4].filiere === "Data",
        "export JSON : valeurs et classement restaures");

    contenuCsvProjet = readFileSync(cheminCsv, "utf8");
    const lignesCsv = contenuCsvProjet.trim().split(/\r?\n/);
    verifier(lignesCsv.length === 6 &&
        lignesCsv[0] === "rang,id,nom,moyenne,mention,email,filiere",
        "export CSV : en-tete et 5 lignes de classement");
    verifier(lignesCsv[1] === "1,3,Sofia,16.2,Bien,sofia@ecole.org,Informatique",
        "export CSV : premiere ligne conforme");
    verifier(lignesCsv[5] === "5,4,Amine,11.4,Insuffisant,amine@univ.ma,Data",
        "export CSV : derniere ligne conforme");

    const classementCsv = importerClassementCsv(cheminCsv);
    verifier(classementCsv.length === 5 &&
        JSON.stringify(classementCsv) === JSON.stringify(bulletins),
        "import CSV : classement identique aux bulletins");
    verifier(classementCsv[0].rang === 1 && classementCsv[0].moyenne === 16.2 &&
        typeof classementCsv[0].rang === "number" && typeof classementCsv[0].moyenne === "number",
        "import CSV : types numeriques restaures");
});

verifier(dossierProjet !== null && !existsSync(dossierProjet),
    "nettoyage mini-projet : dossier temporaire supprime");
verifier(cheminsProjet.length === 2 && cheminsProjet.every(chemin => !existsSync(chemin)),
    "nettoyage mini-projet : rapport JSON et CSV supprimes");

console.log("\nRapport JSON de la promotion :");
console.log(JSON.stringify(rapport, null, 2));
console.log("\nClassement au format CSV :");
console.log(contenuCsvProjet.trimEnd());

// ============================================================
// RESUME
// ============================================================

console.log("\n=== RESUME ===");
console.log(`Tests reussis : ${testsReussis} / ${testsTotal}`);
if (testsReussis !== testsTotal) {
    throw new Error("Tous les tests doivent reussir.");
}

console.log("\n============================================================");
console.log("EXERCICE DAY 7 TERMINE AVEC SUCCES !");
console.log("============================================================");
