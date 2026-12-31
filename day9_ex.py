# ============================================================
# DAY 9 - ITERATEURS, GENERATEURS, DECORATEURS ET CONTEXT MANAGERS
# ============================================================
# Au programme :
# 1. Compréhensions et expressions génératrices
# 2. Itérateurs personnalisés (iter / next / StopIteration)
# 3. Générateurs (yield, yield from, send)
# 4. itertools : islice, chain, groupby, product, accumulate, pairwise, batched...
# 5. Programmation fonctionnelle : map, filter, reduce, partial, lru_cache
# 6. Décorateurs : journalisation, compteur d'appels, décorateur paramétré, wraps
# 7. Context managers : with, __enter__ / __exit__, @contextmanager
# 8. collections : Counter, defaultdict, deque
# 9. Mini-projet : pipeline paresseux d'analyse des étudiants du day3/day4

from collections import Counter, defaultdict, deque
from contextlib import contextmanager
from functools import lru_cache, partial, reduce, wraps
from itertools import (
    accumulate,
    batched,
    chain,
    combinations,
    compress,
    count,
    cycle,
    dropwhile,
    groupby,
    islice,
    pairwise,
    permutations,
    product,
    takewhile,
    zip_longest,
)


# ============================================================
# DONNEES DE DEPART (fil rouge des jours précédents)
# ============================================================

etudiants = [
    {"id": 1, "nom": "Amina", "age": 20, "moyenne": 15.5},
    {"id": 2, "nom": "Youssef", "age": 22, "moyenne": 13.8},
    {"id": 3, "nom": "Sofia", "age": 21, "moyenne": 16.2},
    {"id": 4, "nom": "Amine", "age": 23, "moyenne": 11.4},
]

competences = ["Python", "SQL", "Git", "Python", "Excel", "SQL"]


def mention(moyenne):
    """Retourne la mention correspondant à une moyenne sur 20."""
    if moyenne >= 14:
        return "Bien"
    if moyenne >= 12:
        return "Assez bien"
    return "Insuffisant"


print("============================================================")
print("DAY 9 - ITERATEURS, GENERATEURS, DECORATEURS ET CONTEXT MANAGERS")
print("============================================================")


# ============================================================
# 1. COMPREHENSIONS ET EXPRESSIONS GENERATRICES
# ============================================================

print("\n=== 1. COMPREHENSIONS ET EXPRESSIONS GÉNÉRATRICES ===")

# Compréhension de liste
noms = [e["nom"] for e in etudiants]
print("Noms :", noms)

# Compréhension avec condition
admis = [e["nom"] for e in etudiants if e["moyenne"] >= 12]
print("Admis :", admis)

# Compréhension de dictionnaire : {clé: valeur for ...}
moyennes_par_nom = {e["nom"]: e["moyenne"] for e in etudiants}
print("Moyennes par nom :", moyennes_par_nom)

fiches = {
    e["nom"]: f"{e['moyenne']}/20 ({mention(e['moyenne'])})"
    for e in etudiants
}
for nom, fiche in fiches.items():
    print(f"  {nom} : {fiche}")

# Compréhension d'ensemble : les doublons disparaissent.
# On trie à l'affichage : l'ordre d'un set n'est pas garanti.
mentions = {mention(e["moyenne"]) for e in etudiants}
print("Mentions distinctes :", sorted(mentions))

# Expression génératrice : les parenthèses remplacent les crochets.
# Elle est paresseuse et ne peut être parcourue qu'une seule fois.
carres = (n * n for n in range(1, 6))
print("Type de l'expression génératrice :", type(carres).__name__)
print("Carrés :", list(carres))
print("Après épuisement :", list(carres))

# Une expression génératrice se passe souvent directement à sum / any / all
total_carres = sum(n * n for n in range(1, 101))
print("Somme des carrés de 1 à 100 :", total_carres)
print("Tous les étudiants ont au moins 10 ?", all(e["moyenne"] >= 10 for e in etudiants))
print("Au moins un étudiant a 16 ou plus ?", any(e["moyenne"] >= 16 for e in etudiants))


# ============================================================
# 2. ITERATEURS PERSONNALISES : iter, next ET StopIteration
# ============================================================

print("\n=== 2. ITÉRATEURS PERSONNALISÉS : iter, next ET StopIteration ===")

# Un itérable fournit un itérateur via __iter__.
# Un itérateur fournit les éléments un par un via __next__ et lève StopIteration à la fin.
class Compteur:
    """Itérateur qui compte de debut à fin inclus."""

    def __init__(self, debut, fin):
        self.courant = debut
        self.fin = fin

    def __iter__(self):
        return self  # un itérateur est son propre itérable

    def __next__(self):
        if self.courant > self.fin:
            raise StopIteration
        valeur = self.courant
        self.courant += 1
        return valeur


compteur = Compteur(1, 4)
print("next(compteur) :", next(compteur))
print("next(compteur) :", next(compteur))
print("Reste de l'itérateur :", list(compteur))
try:
    next(compteur)
except StopIteration:
    print("StopIteration : l'itérateur est épuisé")

# Les itérateurs intégrés fonctionnent de la même manière
it = iter([10, 20, 30])
print("Itérateur de liste :", next(it), next(it), next(it))
try:
    next(it)
except StopIteration:
    print("L'itérateur de liste est épuisé")


# ============================================================
# 3. GENERATEURS : yield, yield from ET send
# ============================================================

print("\n=== 3. GÉNÉRATEURS : yield, yield from ET send ===")


def compter_jusqua(n):
    """Générateur simple : produit les entiers de 1 à n."""
    for i in range(1, n + 1):
        yield i


print("compter_jusqua(5) :", list(compter_jusqua(5)))


def fibonacci(n):
    """Produit les n premiers nombres de Fibonacci, de façon paresseuse."""
    a, b = 0, 1
    for _ in range(n):
        yield a
        a, b = b, a + b


print("Fibonacci (10 premiers) :", list(fibonacci(10)))


def entiers(n):
    yield from range(1, n + 1)


def doubles_et_carres(n):
    # yield from délègue à un autre itérable / générateur
    yield from (x * 2 for x in entiers(n))
    yield from (x * x for x in entiers(n))


print("yield from :", list(doubles_et_carres(4)))


# send permet d'envoyer une valeur dans le générateur : elle devient
# le résultat de l'expression yield en cours.
def accumulateur():
    total = 0
    while True:
        valeur = yield total
        if valeur is None:
            break
        total += valeur


acc = accumulateur()
print("Valeur initiale :", next(acc))  # démarre le générateur jusqu'au premier yield
print("send(5) :", acc.send(5))
print("send(3) :", acc.send(3))
try:
    acc.send(None)  # demande l'arrêt propre du générateur
except StopIteration:
    print("Générateur arrêté proprement")


# ============================================================
# 4. ITERTOOLS : DES ITERATEURS PRETS A L'EMPLOI
# ============================================================

print("\n=== 4. ITERTOOLS ===")

# count : compteur infini, limité ici avec islice
print("count + islice :", list(islice(count(10, 2), 5)))

# cycle : répète une séquence à l'infini, limité avec islice
print("cycle + islice :", list(islice(cycle(["A", "B", "C"]), 7)))

# chain : enchaîne plusieurs itérables
print("chain :", list(chain([1, 2], ["a", "b"], (True, False))))

# compress : garde les éléments dont le sélecteur vaut vrai
print("compress :", list(compress("ABCDEF", [1, 0, 1, 0, 1, 1])))

# takewhile / dropwhile : s'arrêtent ou sautent tant que la condition est vraie
valeurs = [1, 2, 3, 10, 4, 5]
print("takewhile (< 5) :", list(takewhile(lambda n: n < 5, valeurs)))
print("dropwhile (< 5) :", list(dropwhile(lambda n: n < 5, valeurs)))

# groupby : regroupe les éléments CONSÉCUTIFS ayant la même clé.
# Il faut donc trier les données par la clé avant d'appeler groupby.
etudiants_tries = sorted(etudiants, key=lambda e: mention(e["moyenne"]))
for groupe, membres in groupby(etudiants_tries, key=lambda e: mention(e["moyenne"])):
    noms_groupe = ", ".join(e["nom"] for e in membres)
    print(f"  {groupe} : {noms_groupe}")

# product : produit cartésien
print("product :", list(product(["A", "B"], [1, 2])))

# permutations et combinations
print("permutations :", list(permutations([1, 2, 3], 2)))
print("combinations :", list(combinations([1, 2, 3], 2)))

# accumulate : sommes (ou autre opération) cumulées
print("accumulate :", list(accumulate([1, 2, 3, 4])))
print("accumulate (produit) :", list(accumulate([1, 2, 3, 4], lambda a, b: a * b)))

# pairwise : paires d'éléments consécutifs
print("pairwise :", list(pairwise([1, 2, 3, 4])))
print("pairwise (texte) :", list(pairwise("ABCD")))

# batched : découpe en lots de taille fixe (Python 3.12+)
print("batched :", list(batched("ABCDEFG", 3)))

# zip_longest : zip qui complète le plus court avec fillvalue
print("zip_longest :", list(zip_longest([1, 2, 3], ["a", "b"], fillvalue="?")))


# ============================================================
# 5. PROGRAMMATION FONCTIONNELLE : map, filter, reduce, partial, lru_cache
# ============================================================

print("\n=== 5. PROGRAMMATION FONCTIONNELLE ===")

moyennes = list(map(lambda e: e["moyenne"], etudiants))
print("map :", moyennes)

noms_admis = list(
    map(lambda e: e["nom"], filter(lambda e: e["moyenne"] >= 12, etudiants))
)
print("filter + map :", noms_admis)

total = reduce(lambda acc, e: acc + e["moyenne"], etudiants, 0.0)
print("reduce (total des moyennes) :", round(total, 2))

meilleur = reduce(
    lambda a, b: a if a["moyenne"] >= b["moyenne"] else b, etudiants
)
print("reduce (meilleur étudiant) :", meilleur["nom"], meilleur["moyenne"])


def puissance(base, exposant):
    return base ** exposant


carre = partial(puissance, exposant=2)
cube = partial(puissance, exposant=3)
print("partial (carré et cube) :", carre(5), cube(3))


@lru_cache(maxsize=None)
def fibonacci_recursif(n):
    """Fibonacci récursif mémoïsé : chaque valeur n'est calculée qu'une fois."""
    if n < 2:
        return n
    return fibonacci_recursif(n - 1) + fibonacci_recursif(n - 2)


print("fibonacci_recursif(30) :", fibonacci_recursif(30))
infos_cache = fibonacci_recursif.cache_info()
print(
    "cache_info :",
    f"hits={infos_cache.hits}, misses={infos_cache.misses}, "
    f"currsize={infos_cache.currsize}",
)


# ============================================================
# 6. DECORATEURS
# ============================================================

print("\n=== 6. DÉCORATEURS ===")


def journaliser(fonction):
    """Décorateur : affiche les arguments et le résultat d'une fonction."""

    @wraps(fonction)  # conserve __name__, __doc__, etc.
    def enveloppe(*args, **kwargs):
        print(f"  -> Appel de {fonction.__name__}{args}")
        resultat = fonction(*args, **kwargs)
        print(f"  <- Retour de {fonction.__name__} : {resultat}")
        return resultat

    return enveloppe


@journaliser
def additionner(a, b):
    """Additionne deux nombres."""
    return a + b


print(additionner(3, 4))
print("Nom conservé :", additionner.__name__)
print("Docstring conservée :", additionner.__doc__)


def compte_appels(fonction):
    """Décorateur avec état : compte le nombre d'appels à la fonction."""

    @wraps(fonction)
    def enveloppe(*args, **kwargs):
        enveloppe.nb_appels += 1
        return fonction(*args, **kwargs)

    enveloppe.nb_appels = 0
    return enveloppe


@compte_appels
def saluer(nom):
    return f"Bonjour {nom} !"


print(saluer("Amina"), saluer("Sofia"), saluer("Amine"))
print("Nombre d'appels à saluer :", saluer.nb_appels)


def repeter(nombre):
    """Fabrique de décorateur : répète nombre fois l'appel à la fonction."""

    def decorateur(fonction):
        @wraps(fonction)
        def enveloppe(*args, **kwargs):
            resultats = []
            for _ in range(nombre):
                resultats.append(fonction(*args, **kwargs))
            return resultats

        return enveloppe

    return decorateur


@repeter(3)
def crier(message):
    return message.upper() + " !"


print("Décorateur paramétré :", crier("bravo"))


# ============================================================
# 7. CONTEXT MANAGERS : with, __enter__ / __exit__, @contextmanager
# ============================================================

print("\n=== 7. CONTEXT MANAGERS ===")


class Section:
    """Context manager qui affiche le début et la fin d'une section."""

    def __init__(self, titre):
        self.titre = titre

    def __enter__(self):
        print(f"--- Début : {self.titre} ---")
        return self

    def __exit__(self, exc_type, exc_value, traceback):
        if exc_type is None:
            print(f"--- Fin : {self.titre} (aucune erreur) ---")
        else:
            print(f"--- Fin : {self.titre} (erreur : {exc_type.__name__}) ---")
        return False  # False : une éventuelle exception n'est pas supprimée


with Section("Analyse des notes") as section:
    print("Traitement en cours dans :", section.titre)


class SuppresseurErreur:
    """Context manager qui intercepte les ValueError et empêche leur propagation."""

    def __enter__(self):
        return self

    def __exit__(self, exc_type, exc_value, traceback):
        if exc_type is None:
            return False
        print(f"Erreur interceptée : {exc_type.__name__} - {exc_value}")
        return True  # True : l'exception est étouffée


with SuppresseurErreur():
    print("Avant l'erreur")
    raise ValueError("valeur invalide")
print("Après le bloc : le programme continue")


@contextmanager
def tracer(nom):
    """Context manager créé à partir d'un générateur."""
    print(f"  [start] {nom}")
    try:
        yield nom.upper()
    except ValueError as erreur:
        print(f"  [erreur] {erreur}")
        raise  # on propage l'exception après l'avoir journalisée
    finally:
        print(f"  [stop] {nom}")


with tracer("traitement") as nom:
    print("  Dans le bloc :", nom)

try:
    with tracer("traitement"):
        raise ValueError("échec simulé")
except ValueError:
    print("  Exception propagée puis rattrapée à l'extérieur")


# ============================================================
# 8. COLLECTIONS : Counter, defaultdict, deque
# ============================================================

print("\n=== 8. COLLECTIONS : Counter, defaultdict, deque ===")

# Counter : compte les occurrences
compteur_competences = Counter(competences)
print("Counter des compétences :", dict(compteur_competences))
print("Les 2 plus fréquentes :", compteur_competences.most_common(2))
compteur_competences["Java"] += 1  # une clé absente vaut 0 au départ
print("Total des compétences :", sum(compteur_competences.values()))

# defaultdict : fournit une valeur par défaut pour les clés absentes
par_mention = defaultdict(list)
for etudiant in etudiants:
    par_mention[mention(etudiant["moyenne"])].append(etudiant["nom"])

for groupe, membres in par_mention.items():
    print(f"  {groupe} : {', '.join(membres)}")

# deque : file d'attente doublement terminée, avec une taille maximale facultative
file_attente = deque(["Amina", "Youssef"], maxlen=3)
file_attente.append("Sofia")    # [Amina, Youssef, Sofia]
file_attente.append("Amine")    # maxlen=3 : Amina sort automatiquement
print("File (maxlen=3) :", list(file_attente))
print("Prochain servi (popleft) :", file_attente.popleft())
print("File restante :", list(file_attente))
file_attente.appendleft("Nadia")
print("Après appendleft :", list(file_attente))


# ============================================================
# 9. MINI-PROJET : PIPELINE PAREESSEUX D'ANALYSE
# ============================================================

print("\n=== 9. MINI-PROJET : PIPELINE PARESSEUX D'ANALYSE ===")


def etudiants_admis(source):
    """Générateur : ne produit que les étudiants admis (moyenne >= 12)."""
    for etudiant in source:
        if etudiant["moyenne"] >= 12:
            yield etudiant


def enrichir_avec_mention(source):
    """Générateur : enrichit chaque étudiant d'une clé mention sans modifier l'original."""
    for etudiant in source:
        yield {**etudiant, "mention": mention(etudiant["moyenne"])}


@compte_appels
def moyenne_promotion(liste):
    return round(sum(e["moyenne"] for e in liste) / len(liste), 3)


with tracer("Pipeline d'analyse"):
    # Les générateurs sont paresseux : chaque étape ne produit un élément qu'à la demande.
    pipeline = enrichir_avec_mention(etudiants_admis(etudiants))
    for etudiant in pipeline:
        print(f"  Admis : {etudiant['nom']} ({etudiant['moyenne']}) -> {etudiant['mention']}")

    # Un générateur s'épuise : on recrée un pipeline pour le comptage.
    repartition = Counter(
        e["mention"] for e in enrichir_avec_mention(etudiants)
    )
    print("  Répartition des mentions :", dict(repartition))

print("Moyenne de la promotion :", moyenne_promotion(etudiants))
print("Nombre d'appels à moyenne_promotion :", moyenne_promotion.nb_appels)

# Top 2 des étudiants par moyenne grâce à islice (on ne consomme que le nécessaire)
top2 = list(islice(sorted(etudiants, key=lambda e: (-e["moyenne"], e["id"])), 2))
print("Top 2 :", [(e["nom"], e["moyenne"]) for e in top2])


# ============================================================
# RESUME
# ============================================================

print("\n============================================================")
print("EXERCICE DAY 9 TERMINE AVEC SUCCES !")
print("============================================================")
