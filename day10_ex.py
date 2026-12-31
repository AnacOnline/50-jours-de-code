# ============================================================
# DAY 10 - EXAMEN FINAL PYTHON
# ============================================================
# Examen complet du parcours (jours 1 à 9), avec son corrigé exécutable.
#
# Structure :
#   PARTIE 1 : QCM de 10 questions (corrigé et score automatique)
#   PARTIE 2 : Prédire la sortie de 5 extraits de code (vérifiée par assertions)
#   PARTIE 3 : 4 exercices de programmation avec solutions et auto-tests
#   BILAN    : récapitulatif du score et des tests réussis
#
# Le script n'écrit aucun fichier et n'utilise que la bibliothèque standard.

import io
import json
from contextlib import redirect_stdout
from functools import wraps
from textwrap import dedent


# ============================================================
# OUTILS D'AUTO-EVALUATION
# ============================================================

BILAN = {
    "prediction": {"reussis": 0, "total": 0},
    "exercices": {"reussis": 0, "total": 0},
}


def verifier(condition, description, categorie="exercices"):
    """Auto-test : vérifie une condition avec assert puis affiche OK."""
    BILAN[categorie]["total"] += 1
    assert condition, f"Échec du test ({categorie}) : {description}"
    BILAN[categorie]["reussis"] += 1
    print(f"  [OK] {description}")


def capturer_erreur(fonction, *args, **kwargs):
    """Appelle fonction et renvoie l'exception levée, ou None s'il n'y en a pas."""
    try:
        fonction(*args, **kwargs)
    except Exception as erreur:
        return erreur
    return None


print("============================================================")
print("EXAMEN FINAL - PYTHON (JOUR 10)")
print("QCM, prédiction de sortie et exercices avec corrigé exécutable")
print("============================================================")


# ============================================================
# PARTIE 1 : QCM (10 QUESTIONS)
# ============================================================

QCM = [
    {
        "question": "En Python 3, que vaut l'expression 7 / 2 ?",
        "choix": {
            "A": "3 (int)",
            "B": "3.5 (float)",
            "C": "4 (int)",
            "D": '"3.5" (str)',
        },
        "reponse": "B",
        "explication": "En Python 3, l'opérateur / effectue toujours une division réelle et renvoie un float ; // donnerait 3.",
    },
    {
        "question": "Quelle structure de données associe des clés à des valeurs en conservant l'ordre d'insertion ?",
        "choix": {
            "A": "list",
            "B": "tuple",
            "C": "dict",
            "D": "set",
        },
        "reponse": "C",
        "explication": "Un dict associe une clé unique à une valeur et conserve l'ordre d'insertion depuis Python 3.7.",
    },
    {
        "question": "Que produit l'expression (x * x for x in range(3)) ?",
        "choix": {
            "A": "une liste",
            "B": "un tuple",
            "C": "un générateur paresseux",
            "D": "un ensemble",
        },
        "reponse": "C",
        "explication": "Avec des parenthèses, il s'agit d'une expression génératrice : les valeurs sont calculées à la demande et ne peuvent être parcourues qu'une seule fois.",
    },
    {
        "question": "Quelle méthode est appelée automatiquement lors de la création d'un objet ?",
        "choix": {
            "A": "__str__",
            "B": "__init__",
            "C": "__repr__",
            "D": "__del__",
        },
        "reponse": "B",
        "explication": "__new__ crée l'instance puis __init__ l'initialise ; __str__ et __repr__ servent à l'affichage.",
    },
    {
        "question": "À propos du bloc finally dans try / except / else / finally, quelle affirmation est vraie ?",
        "choix": {
            "A": "Il s'exécute uniquement si aucune exception n'est levée.",
            "B": "Il s'exécute uniquement si une exception est levée.",
            "C": "Il s'exécute toujours, qu'une exception soit levée ou non.",
            "D": "Il ne s'exécute jamais si l'exception n'est pas rattrapée.",
        },
        "reponse": "C",
        "explication": "Le bloc finally sert au nettoyage : il s'exécute dans tous les cas, même après un return ou une exception non rattrapée.",
    },
    {
        "question": "Dans une classe fille, à quoi sert super().__init__() ?",
        "choix": {
            "A": "À créer une nouvelle classe fille.",
            "B": "À appeler l'initialiseur de la classe parente pour réutiliser son initialisation.",
            "C": "À supprimer les attributs hérités.",
            "D": "À transformer la méthode en méthode statique.",
        },
        "reponse": "B",
        "explication": "super() donne accès à l'implémentation de la classe parente : super().__init__() exécute son initialiseur avant d'ajouter les attributs propres à la fille.",
    },
    {
        "question": "Que fait la fonction json.loads(texte) ?",
        "choix": {
            "A": "Elle sérialise un objet Python en chaîne JSON.",
            "B": "Elle lit et désérialise un fichier JSON.",
            "C": "Elle désérialise une chaîne JSON et renvoie l'objet Python correspondant.",
            "D": "Elle vérifie un schéma JSON.",
        },
        "reponse": "C",
        "explication": "json.loads travaille sur une chaîne (loads = load string), tandis que json.load lit un fichier et json.dumps sérialise vers une chaîne.",
    },
    {
        "question": "Quelle structure pandas représente un tableau 2D étiqueté (lignes et colonnes) ?",
        "choix": {
            "A": "Series",
            "B": "numpy.ndarray",
            "C": "DataFrame",
            "D": "Index",
        },
        "reponse": "C",
        "explication": "Un DataFrame est un tableau 2D étiqueté ; une Series est un tableau 1D étiqueté et un ndarray NumPy n'a pas d'étiquettes de lignes/colonnes.",
    },
    {
        "question": "Que fait itertools.groupby sur une séquence ?",
        "choix": {
            "A": "Il trie automatiquement les éléments avant de les regrouper.",
            "B": "Il regroupe les éléments consécutifs qui partagent la même clé.",
            "C": "Il supprime les doublons de la séquence.",
            "D": "Il renvoie directement un dictionnaire de listes.",
        },
        "reponse": "B",
        "explication": "groupby regroupe des éléments consécutifs ayant la même clé ; il faut donc trier la séquence au préalable si les éléments d'un même groupe ne sont pas adjacents.",
    },
    {
        "question": "Quel est le rôle de @functools.wraps(fonction) dans un décorateur ?",
        "choix": {
            "A": "Il met en cache les résultats de la fonction.",
            "B": "Il préserve les métadonnées de la fonction d'origine (__name__, __doc__, etc.).",
            "C": "Il empêche la fonction de lever des exceptions.",
            "D": "Il transforme la fonction en classe.",
        },
        "reponse": "B",
        "explication": "wraps copie __name__, __doc__, __module__ et __wrapped__ sur la fonction enveloppe, ce qui facilite le débogage et l'introspection.",
    },
]

# Copie simulée d'un candidat : 8 bonnes réponses et 2 erreurs (Q3 et Q10)
COPIE_CANDIDAT = ["B", "C", "A", "B", "C", "B", "C", "C", "B", "A"]

print("\n=== PARTIE 1 : QCM (10 QUESTIONS) ===")
for numero, question in enumerate(QCM, start=1):
    print(f"\nQ{numero}. {question['question']}")
    for lettre, texte in question["choix"].items():
        print(f"   {lettre}. {texte}")

print("\n--- CORRIGÉ DU QCM ---")
assert len(QCM) == 10
assert len(COPIE_CANDIDAT) == len(QCM)
assert all(q["reponse"] in q["choix"] for q in QCM)

score_qcm = 0
for numero, (question, reponse_candidat) in enumerate(
    zip(QCM, COPIE_CANDIDAT), start=1
):
    bonne_reponse = question["reponse"]
    est_correcte = reponse_candidat == bonne_reponse
    score_qcm += int(est_correcte)
    statut = "OK" if est_correcte else "ERREUR"
    print(
        f"Q{numero:02d} [{statut}] bonne réponse : {bonne_reponse} "
        f"| copie : {reponse_candidat}"
    )
    print(f"     {question['explication']}")

assert score_qcm == 8, "La copie simulée doit obtenir 8/10"
print(f"\nScore QCM : {score_qcm}/{len(QCM)} ({score_qcm / len(QCM):.0%})")


# ============================================================
# PARTIE 2 : PREDIRE LA SORTIE (5 EXTRAITS)
# ============================================================

EXTRAITS = [
    {
        "code": """
            a = [1, 2, 3]
            b = a
            b.append(4)
            print(len(a), a[-1])
        """,
        "attendu": "4 4",
        "explication": "b = a ne copie pas la liste : a et b référencent le même objet. La modification faite via b est donc visible via a.",
    },
    {
        "code": """
            x, *reste = [10, 20, 30, 40]
            print(x, reste)
        """,
        "attendu": "10 [20, 30, 40]",
        "explication": "L'affectation par déballage place le premier élément dans x et regroupe les suivants dans une liste reste.",
    },
    {
        "code": """
            def ajouter(element, liste=[]):
                liste.append(element)
                return liste

            print(ajouter(1), ajouter(2))
        """,
        "attendu": "[1, 2] [1, 2]",
        "explication": "La valeur par défaut liste=[] est évaluée une seule fois, à la définition de la fonction : elle est partagée entre les appels. Les deux arguments de print référencent la même liste, qui contient déjà [1, 2] au moment de l'affichage.",
    },
    {
        "code": """
            try:
                resultat = 10 // 0
            except ZeroDivisionError:
                resultat = -1
            else:
                resultat = 0
            finally:
                print("fin")
            print(resultat)
        """,
        "attendu": "fin\n-1",
        "explication": "La division par zéro lève ZeroDivisionError : le bloc except affecte -1, le bloc else est ignoré et finally s'exécute toujours.",
    },
    {
        "code": """
            generateur = (n * 2 for n in range(3))
            print(list(generateur), list(generateur))
        """,
        "attendu": "[0, 2, 4] []",
        "explication": "Un générateur s'épuise après son premier parcours : le deuxième list(generateur) renvoie une liste vide.",
    },
]


def executer_extrait(code):
    """Exécute un extrait de code et renvoie sa sortie standard."""
    tampon = io.StringIO()
    with redirect_stdout(tampon):
        exec(dedent(code).strip(), {})
    return tampon.getvalue().strip()


print("\n=== PARTIE 2 : PRÉDIRE LA SORTIE (5 EXTRAITS) ===")
for numero, extrait in enumerate(EXTRAITS, start=1):
    code_propre = dedent(extrait["code"]).strip()
    print(f"\n--- Extrait {numero} ---")
    print(code_propre)
    print("Sortie attendue :")
    for ligne in extrait["attendu"].splitlines():
        print(f"  {ligne}")
    sortie_obtenue = executer_extrait(code_propre)
    verifier(
        sortie_obtenue == extrait["attendu"],
        f"Extrait {numero} : sortie conforme",
        "prediction",
    )
    print(f"Explication : {extrait['explication']}")


# ============================================================
# PARTIE 3 : EXERCICES DE PROGRAMMATION
# ============================================================

print("\n=== PARTIE 3 : EXERCICES DE PROGRAMMATION ===")


# ------------------------------------------------------------
# EXERCICE 1 : ANALYSE DE TEXTE (COLLECTIONS ET ALGORITHMIQUE)
# ------------------------------------------------------------

print("\n--- Exercice 1 : analyse de texte (collections et algorithmique) ---")
print("Énoncé : écrire analyser_texte(texte) qui renvoie un dictionnaire contenant :")
print("  - 'mots' : le nombre de mots séparés par des espaces ;")
print("  - 'uniques' : la liste triée des mots uniques en minuscules ;")
print("  - 'frequences' : le dictionnaire mot -> nombre d'occurrences ;")
print("  - 'plus_frequent' : le mot le plus fréquent (égalité : ordre alphabétique) ;")
print("  - 'longueur_moyenne' : la longueur moyenne des mots, arrondie à 2 décimales.")
print("La ponctuation .,;:!? est retirée aux extrémités des mots ; un texte vide renvoie des valeurs neutres.")


def analyser_texte(texte):
    """Analyse un texte et renvoie ses statistiques de mots."""
    mots = []
    for brut in texte.lower().split():
        mot = brut.strip(".,;:!?")
        if mot:
            mots.append(mot)

    if not mots:
        return {
            "mots": 0,
            "uniques": [],
            "frequences": {},
            "plus_frequent": None,
            "longueur_moyenne": 0.0,
        }

    frequences = {}
    for mot in mots:
        frequences[mot] = frequences.get(mot, 0) + 1

    plus_frequent = min(frequences, key=lambda mot: (-frequences[mot], mot))
    longueur_moyenne = round(sum(len(mot) for mot in mots) / len(mots), 2)

    return {
        "mots": len(mots),
        "uniques": sorted(frequences),
        "frequences": frequences,
        "plus_frequent": plus_frequent,
        "longueur_moyenne": longueur_moyenne,
    }


print("Solution et tests :")
texte_exemple = "Python est génial. Python est clair, et Python est puissant !"
resultat_texte = analyser_texte(texte_exemple)

verifier(resultat_texte["mots"] == 10, "Ex1 : nombre de mots = 10")
verifier(
    resultat_texte["uniques"]
    == ["clair", "est", "et", "génial", "puissant", "python"],
    "Ex1 : mots uniques triés",
)
verifier(
    resultat_texte["frequences"]
    == {"python": 3, "est": 3, "génial": 1, "clair": 1, "et": 1, "puissant": 1},
    "Ex1 : fréquences correctes",
)
verifier(
    resultat_texte["plus_frequent"] == "est",
    "Ex1 : égalité départagée par ordre alphabétique (est)",
)
verifier(
    resultat_texte["longueur_moyenne"] == 4.8,
    "Ex1 : longueur moyenne = 4.8",
)
verifier(
    analyser_texte("   ")
    == {
        "mots": 0,
        "uniques": [],
        "frequences": {},
        "plus_frequent": None,
        "longueur_moyenne": 0.0,
    },
    "Ex1 : texte vide géré",
)


# ------------------------------------------------------------
# EXERCICE 2 : POO, HERITAGE ET EXCEPTIONS PERSONNALISEES
# ------------------------------------------------------------

print("\n--- Exercice 2 : POO, héritage et exceptions personnalisées (bibliothèque) ---")
print("Énoncé :")
print("  - Définir LivreInvalideError(ValueError), EmpruntImpossibleError(Exception) et LivreIntrouvableError(Exception).")
print("  - class Livre(isbn, titre, auteur) : isbn, titre et auteur non vides ; propriété disponible en lecture seule ;")
print("    méthodes emprunter() et retourner() qui mettent à jour la disponibilité ou lèvent EmpruntImpossibleError ; __str__.")
print("  - class LivreNumerique(Livre) ajoute taille_mo (> 0) et redéfinit __str__ en réutilisant super().__str__().")
print("  - class Bibliotheque : ajouter(), emprunter(isbn), retourner(isbn), disponibles() et __len__().")
print("    Un doublon d'ISBN ou un livre invalide lève LivreInvalideError ; un ISBN inconnu lève LivreIntrouvableError.")


class LivreInvalideError(ValueError):
    """Levée lorsqu'un livre ou une bibliothèque reçoit une donnée invalide."""


class EmpruntImpossibleError(Exception):
    """Levée lorsqu'un emprunt ou un retour n'est pas possible."""


class LivreIntrouvableError(Exception):
    """Levée lorsqu'un ISBN est absent de la bibliothèque."""


class Livre:
    """Un livre de la bibliothèque, disponible ou emprunté."""

    def __init__(self, isbn, titre, auteur):
        if not isinstance(isbn, str) or not isbn.strip():
            raise LivreInvalideError("L'ISBN doit être une chaîne non vide.")
        if not isinstance(titre, str) or not titre.strip():
            raise LivreInvalideError("Le titre doit être une chaîne non vide.")
        if not isinstance(auteur, str) or not auteur.strip():
            raise LivreInvalideError("L'auteur doit être une chaîne non vide.")
        self.isbn = isbn.strip()
        self.titre = titre.strip()
        self.auteur = auteur.strip()
        self._disponible = True

    @property
    def disponible(self):
        return self._disponible

    def emprunter(self):
        if not self._disponible:
            raise EmpruntImpossibleError(f"Le livre '{self.titre}' est déjà emprunté.")
        self._disponible = False
        return self

    def retourner(self):
        if self._disponible:
            raise EmpruntImpossibleError(f"Le livre '{self.titre}' est déjà disponible.")
        self._disponible = True
        return self

    def __str__(self):
        return f"{self.titre} ({self.auteur})"


class LivreNumerique(Livre):
    """Livre numérique : hérite de Livre et ajoute une taille en méga-octets."""

    def __init__(self, isbn, titre, auteur, taille_mo):
        super().__init__(isbn, titre, auteur)
        if (
            isinstance(taille_mo, bool)
            or not isinstance(taille_mo, (int, float))
            or taille_mo <= 0
        ):
            raise LivreInvalideError(
                "La taille d'un livre numérique doit être un nombre strictement positif."
            )
        self.taille_mo = float(taille_mo)

    def __str__(self):
        return f"{super().__str__()} [numérique, {self.taille_mo:g} Mo]"


class Bibliotheque:
    """Gère un catalogue de livres indexé par ISBN."""

    def __init__(self, nom="Bibliothèque"):
        self.nom = nom
        self._livres = {}

    def ajouter(self, livre):
        if not isinstance(livre, Livre):
            raise LivreInvalideError("On ne peut ajouter qu'un objet Livre.")
        if livre.isbn in self._livres:
            raise LivreInvalideError(
                f"Un livre avec l'ISBN {livre.isbn} existe déjà."
            )
        self._livres[livre.isbn] = livre
        return self

    def _trouver(self, isbn):
        if isbn not in self._livres:
            raise LivreIntrouvableError(f"Aucun livre avec l'ISBN {isbn}.")
        return self._livres[isbn]

    def emprunter(self, isbn):
        return self._trouver(isbn).emprunter()

    def retourner(self, isbn):
        return self._trouver(isbn).retourner()

    def disponibles(self):
        return sorted(
            livre.titre for livre in self._livres.values() if livre.disponible
        )

    def __len__(self):
        return len(self._livres)


print("Solution et tests :")
biblio = Bibliotheque("Médiathèque")
python_tous = Livre("978-1", "Python pour tous", "A. Martin")
algorithmique = Livre("978-2", "Algorithmique", "B. Diallo")
data_science = LivreNumerique("978-3", "Data Science", "C. Petit", 12.5)
biblio.ajouter(python_tous).ajouter(algorithmique).ajouter(data_science)

verifier(len(biblio) == 3, "Ex2 : la bibliothèque contient 3 livres")
verifier(isinstance(data_science, Livre), "Ex2 : LivreNumerique hérite de Livre")
verifier(
    str(data_science) == "Data Science (C. Petit) [numérique, 12.5 Mo]",
    "Ex2 : __str__ de LivreNumerique réutilise super().__str__()",
)
verifier(
    biblio.disponibles() == ["Algorithmique", "Data Science", "Python pour tous"],
    "Ex2 : liste triée des livres disponibles",
)

livre_emprunte = biblio.emprunter("978-1")
verifier(
    livre_emprunte is python_tous and not python_tous.disponible,
    "Ex2 : emprunt réussi, disponible passe à False",
)
verifier(
    biblio.disponibles() == ["Algorithmique", "Data Science"],
    "Ex2 : le livre emprunté n'est plus dans les disponibles",
)

erreur = capturer_erreur(biblio.emprunter, "978-1")
verifier(
    isinstance(erreur, EmpruntImpossibleError),
    "Ex2 : emprunter un livre déjà emprunté lève EmpruntImpossibleError",
)

biblio.retourner("978-1")
verifier(python_tous.disponible, "Ex2 : retour réussi, disponible repasse à True")

erreur = capturer_erreur(biblio.retourner, "978-1")
verifier(
    isinstance(erreur, EmpruntImpossibleError),
    "Ex2 : retourner un livre déjà disponible lève EmpruntImpossibleError",
)

erreur = capturer_erreur(biblio.emprunter, "978-999")
verifier(
    isinstance(erreur, LivreIntrouvableError),
    "Ex2 : ISBN inconnu lève LivreIntrouvableError",
)

erreur = capturer_erreur(Livre, "", "Titre", "Auteur")
verifier(
    isinstance(erreur, LivreInvalideError),
    "Ex2 : ISBN vide lève LivreInvalideError",
)

erreur = capturer_erreur(LivreNumerique, "978-4", "Test", "Auteur", -5)
verifier(
    isinstance(erreur, LivreInvalideError),
    "Ex2 : taille numérique négative lève LivreInvalideError",
)

erreur = capturer_erreur(biblio.ajouter, Livre("978-1", "Doublon", "Auteur"))
verifier(
    isinstance(erreur, LivreInvalideError),
    "Ex2 : doublon d'ISBN lève LivreInvalideError",
)

erreur = capturer_erreur(setattr, python_tous, "disponible", False)
verifier(
    isinstance(erreur, AttributeError),
    "Ex2 : la propriété disponible est en lecture seule",
)


# ------------------------------------------------------------
# EXERCICE 3 : GENERATEURS, DECORATEUR ET STATISTIQUES DE NOTES
# ------------------------------------------------------------

print("\n--- Exercice 3 : générateurs, décorateur et statistiques de notes ---")
print("Énoncé :")
print("  - notes_valides(notes) est un générateur qui produit une à une les notes numériques (int ou float, bool exclu)")
print("    comprises entre 0 et 20 et ignore les autres valeurs.")
print("  - compter_appels(fonction) est un décorateur qui compte les appels dans fonction.nb_appels et utilise functools.wraps.")
print("  - statistiques_notes(notes), décorée par @compter_appels, renvoie un dictionnaire :")
print("    nombre, moyenne (arrondie à 2 décimales), minimum, maximum, reussies (nombre de notes >= 10).")
print("    Sans note valide : nombre=0, moyenne=0.0, minimum=None, maximum=None, reussies=0.")


def notes_valides(notes):
    """Générateur : produit les notes numériques valides comprises entre 0 et 20."""
    for note in notes:
        if isinstance(note, bool) or not isinstance(note, (int, float)):
            continue
        if 0 <= note <= 20:
            yield note


def compter_appels(fonction):
    """Décorateur : compte le nombre d'appels dans fonction.nb_appels."""

    @wraps(fonction)
    def enveloppe(*args, **kwargs):
        enveloppe.nb_appels += 1
        return fonction(*args, **kwargs)

    enveloppe.nb_appels = 0
    return enveloppe


@compter_appels
def statistiques_notes(notes):
    """Calcule les statistiques des notes valides."""
    valides = list(notes_valides(notes))
    if not valides:
        return {
            "nombre": 0,
            "moyenne": 0.0,
            "minimum": None,
            "maximum": None,
            "reussies": 0,
        }
    return {
        "nombre": len(valides),
        "moyenne": round(sum(valides) / len(valides), 2),
        "minimum": min(valides),
        "maximum": max(valides),
        "reussies": sum(1 for note in valides if note >= 10),
    }


print("Solution et tests :")
flux = notes_valides([12, 25, "15", -2, 8.5, None, 20, True])
verifier(
    next(flux) == 12 and next(flux) == 8.5 and next(flux) == 20,
    "Ex3 : notes_valides filtre et produit les notes une à une",
)
verifier(
    list(notes_valides([12, 25, "15", -2, 8.5, None, 20, True])) == [12, 8.5, 20],
    "Ex3 : booléens, chaînes et notes hors bornes ignorés",
)

stats = statistiques_notes([12, 25, "15", -2, 8.5, None, 20, True])
verifier(
    stats
    == {
        "nombre": 3,
        "moyenne": 13.5,
        "minimum": 8.5,
        "maximum": 20,
        "reussies": 2,
    },
    "Ex3 : statistiques correctes sur les notes valides",
)
verifier(
    statistiques_notes([])
    == {
        "nombre": 0,
        "moyenne": 0.0,
        "minimum": None,
        "maximum": None,
        "reussies": 0,
    },
    "Ex3 : cas sans note valide",
)
verifier(
    statistiques_notes.nb_appels == 2,
    "Ex3 : le décorateur a compté 2 appels",
)
verifier(
    statistiques_notes.__name__ == "statistiques_notes",
    "Ex3 : functools.wraps conserve __name__",
)
verifier(
    statistiques_notes.__doc__ == "Calcule les statistiques des notes valides.",
    "Ex3 : functools.wraps conserve la docstring",
)


# ------------------------------------------------------------
# EXERCICE 4 : MINI-ANALYSE DE DONNEES JSON EN MEMOIRE
# ------------------------------------------------------------

print("\n--- Exercice 4 : analyse de données JSON en mémoire ---")
print("Énoncé : écrire analyser_etudiants_json(chaine_json, seuil=12) qui :")
print("  - lit une liste JSON d'objets {nom, moyenne, classe} sans écrire de fichier ;")
print("  - lève DonneesInvalidesError(ValueError) si la racine n'est pas une liste ou si un élément est invalide ;")
print("  - renvoie une chaîne JSON (indentée, triée par clés, accents conservés) contenant :")
print("    nombre_etudiants, moyenne_classe (2 décimales), admis (noms triés >= seuil),")
print("    non_admis (noms triés < seuil), par_classe (moyenne par classe), meilleur (nom).")
print("  Une liste vide renvoie moyenne_classe=0.0, admis=[], non_admis=[], par_classe={}, meilleur=None.")


class DonneesInvalidesError(ValueError):
    """Levée lorsque les données JSON ne respectent pas le format attendu."""


def analyser_etudiants_json(chaine_json, seuil=12):
    """Analyse une liste d'étudiants au format JSON et renvoie un rapport JSON."""
    donnees = json.loads(chaine_json)

    if not isinstance(donnees, list):
        raise DonneesInvalidesError(
            "La racine du JSON doit être une liste d'étudiants."
        )

    for element in donnees:
        if not isinstance(element, dict) or "nom" not in element or "moyenne" not in element:
            raise DonneesInvalidesError(
                "Chaque étudiant doit être un objet avec 'nom' et 'moyenne'."
            )
        nom = element["nom"]
        moyenne = element["moyenne"]
        if not isinstance(nom, str) or not nom.strip():
            raise DonneesInvalidesError(
                "Le nom de chaque étudiant doit être une chaîne non vide."
            )
        if (
            isinstance(moyenne, bool)
            or not isinstance(moyenne, (int, float))
            or not 0 <= moyenne <= 20
        ):
            raise DonneesInvalidesError(
                "La moyenne doit être un nombre entre 0 et 20."
            )
        if "classe" in element and (
            not isinstance(element["classe"], str) or not element["classe"].strip()
        ):
            raise DonneesInvalidesError(
                "La classe doit être une chaîne non vide lorsqu'elle est fournie."
            )

    nombre = len(donnees)
    if nombre == 0:
        rapport_vide = {
            "nombre_etudiants": 0,
            "moyenne_classe": 0.0,
            "admis": [],
            "non_admis": [],
            "par_classe": {},
            "meilleur": None,
        }
        return json.dumps(rapport_vide, ensure_ascii=False, indent=2, sort_keys=True)

    moyenne_classe = round(sum(e["moyenne"] for e in donnees) / nombre, 2)
    admis = sorted(e["nom"] for e in donnees if e["moyenne"] >= seuil)
    non_admis = sorted(e["nom"] for e in donnees if e["moyenne"] < seuil)

    classes = sorted({e.get("classe", "Inconnue") for e in donnees})
    par_classe = {}
    for classe in classes:
        notes = [
            e["moyenne"]
            for e in donnees
            if e.get("classe", "Inconnue") == classe
        ]
        par_classe[classe] = round(sum(notes) / len(notes), 2)

    meilleur = min(
        donnees, key=lambda e: (-e["moyenne"], e["nom"])
    )["nom"]

    rapport = {
        "nombre_etudiants": nombre,
        "moyenne_classe": moyenne_classe,
        "admis": admis,
        "non_admis": non_admis,
        "par_classe": par_classe,
        "meilleur": meilleur,
    }
    return json.dumps(rapport, ensure_ascii=False, indent=2, sort_keys=True)


print("Solution et tests :")
donnees_exemple = [
    {"id": 1, "nom": "Amina", "moyenne": 15.5, "classe": "A"},
    {"id": 2, "nom": "Youssef", "moyenne": 13.8, "classe": "B"},
    {"id": 3, "nom": "Sofia", "moyenne": 16.2, "classe": "A"},
    {"id": 4, "nom": "Amine", "moyenne": 11.4, "classe": "B"},
    {"id": 5, "nom": "Nadia", "moyenne": 14.7, "classe": "A"},
]
chaine_json = json.dumps(donnees_exemple, ensure_ascii=False)
rapport_json = analyser_etudiants_json(chaine_json)
rapport = json.loads(rapport_json)

verifier(rapport["nombre_etudiants"] == 5, "Ex4 : nombre d'étudiants = 5")
verifier(rapport["moyenne_classe"] == 14.32, "Ex4 : moyenne de la classe = 14.32")
verifier(
    rapport["admis"] == ["Amina", "Nadia", "Sofia", "Youssef"],
    "Ex4 : admis triés par ordre alphabétique",
)
verifier(rapport["non_admis"] == ["Amine"], "Ex4 : non admis corrects")
verifier(
    rapport["par_classe"] == {"A": 15.47, "B": 12.6},
    "Ex4 : moyennes par classe correctes",
)
verifier(rapport["meilleur"] == "Sofia", "Ex4 : meilleur étudiant = Sofia")
verifier(
    rapport_json
    == json.dumps(rapport, ensure_ascii=False, indent=2, sort_keys=True),
    "Ex4 : JSON indenté, trié et déterministe",
)

rapport_vide = json.loads(analyser_etudiants_json("[]"))
verifier(
    rapport_vide
    == {
        "nombre_etudiants": 0,
        "moyenne_classe": 0.0,
        "admis": [],
        "non_admis": [],
        "par_classe": {},
        "meilleur": None,
    },
    "Ex4 : liste vide gérée",
)

rapport_seuil = json.loads(analyser_etudiants_json(chaine_json, seuil=14.0))
verifier(
    rapport_seuil["admis"] == ["Amina", "Nadia", "Sofia"]
    and rapport_seuil["non_admis"] == ["Amine", "Youssef"],
    "Ex4 : seuil personnalisé (14) respecté",
)

chaine_accent = json.dumps(
    [{"nom": "Élodie", "moyenne": 15.0, "classe": "A"}], ensure_ascii=False
)
sortie_accent = analyser_etudiants_json(chaine_accent)
verifier(
    "Élodie" in sortie_accent and json.loads(sortie_accent)["admis"] == ["Élodie"],
    "Ex4 : accents conservés dans le JSON (ensure_ascii=False)",
)

erreur = capturer_erreur(analyser_etudiants_json, '{"nom": "Test"}')
verifier(
    isinstance(erreur, DonneesInvalidesError),
    "Ex4 : racine non-liste lève DonneesInvalidesError",
)
erreur = capturer_erreur(
    analyser_etudiants_json, '[{"nom": "Test", "moyenne": 25}]'
)
verifier(
    isinstance(erreur, DonneesInvalidesError),
    "Ex4 : moyenne hors bornes lève DonneesInvalidesError",
)
erreur = capturer_erreur(analyser_etudiants_json, '[{"nom": "Test", "moyenne": 12')
verifier(
    isinstance(erreur, json.JSONDecodeError),
    "Ex4 : JSON mal formé lève JSONDecodeError",
)

print("\nExemple de rapport JSON produit :")
print(rapport_json)


# ============================================================
# BILAN FINAL DE L'EXAMEN
# ============================================================

print("\n=== BILAN FINAL DE L'EXAMEN ===")

prediction = BILAN["prediction"]
exercices = BILAN["exercices"]
total_reussis = prediction["reussis"] + exercices["reussis"]
total_tests = prediction["total"] + exercices["total"]

assert prediction["reussis"] == prediction["total"]
assert exercices["reussis"] == exercices["total"]
assert total_reussis == total_tests

print(f"QCM (copie corrigée)   : {score_qcm}/{len(QCM)} ({score_qcm / len(QCM):.0%})")
print(f"Prédiction de sortie   : {prediction['reussis']}/{prediction['total']}")
print(f"Exercices (assertions) : {exercices['reussis']}/{exercices['total']}")
print(f"Total auto-tests       : {total_reussis}/{total_tests} réussis")
print("Tous les auto-tests sont validés : le corrigé de l'examen est complet.")

print("\n============================================================")
print("EXAMEN FINAL DAY 10 TERMINE AVEC SUCCES !")
print("============================================================")
