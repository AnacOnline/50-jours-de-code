# ============================================================
# DAY 8 - POO AVANCEE ET GESTION DES ERREURS
# ============================================================
# Au programme :
# 1. Encapsulation et proprietes (@property / @setter)
# 2. Methodes speciales (__str__, __repr__, __eq__, __lt__, __len__, __hash__)
# 3. Heritage et super()
# 4. @staticmethod et @classmethod
# 5. dataclass (dont dataclass gelee)
# 6. try / except / else / finally
# 7. Exceptions personnalisees
# 8. Mini-projet : gestion d'une promotion d'etudiants

from dataclasses import dataclass, asdict


# ============================================================
# 1. EXCEPTIONS PERSONNALISEES
# ============================================================

class NoteInvalideError(ValueError):
    """Levee lorsqu'une note n'est pas un nombre compris entre 0 et 20."""


class DoublonEtudiantError(ValueError):
    """Levee lorsqu'on ajoute un etudiant dont l'id existe deja."""


class EtudiantIntrouvableError(Exception):
    """Levee lorsqu'un etudiant recherche est absent de la promotion."""


# ============================================================
# 2. CLASSE ETUDIANT : ENCAPSULATION ET METHODES SPECIALES
# ============================================================

class Etudiant:
    """Un etudiant identifie par son id, son nom et ses notes."""

    @staticmethod
    def valider_note(note):
        """Verifie qu'une note est valide puis la retourne en float."""
        if not isinstance(note, (int, float)) or isinstance(note, bool):
            raise NoteInvalideError(f"La note {note!r} doit etre un nombre.")
        if not 0 <= note <= 20:
            raise NoteInvalideError(
                f"La note {note} doit etre comprise entre 0 et 20."
            )
        return float(note)

    @classmethod
    def depuis_dict(cls, donnees):
        """Constructeur alternatif : cree un etudiant depuis un dictionnaire."""
        etudiant = cls(donnees["id"], donnees["nom"])
        if "notes" in donnees:
            for note in donnees["notes"]:
                etudiant.ajouter_note(note)
        elif "moyenne_generale" in donnees:
            etudiant.ajouter_note(donnees["moyenne_generale"])
        return etudiant

    def __init__(self, identifiant, nom, notes=None):
        self.id = identifiant
        self.nom = nom
        self._notes = []
        if notes:
            for note in notes:
                self.ajouter_note(note)

    # --- Encapsulation : le nom passe par un setter qui valide ---

    @property
    def nom(self):
        return self._nom

    @nom.setter
    def nom(self, valeur):
        valeur = str(valeur).strip()
        if not valeur:
            raise ValueError("Le nom ne peut pas etre vide.")
        self._nom = valeur.capitalize()

    # --- La liste interne est exposee en lecture seule (copie) ---

    @property
    def notes(self):
        return list(self._notes)

    @property
    def moyenne(self):
        if not self._notes:
            return 0.0
        return round(sum(self._notes) / len(self._notes), 2)

    def ajouter_note(self, note):
        note = self.valider_note(note)
        self._notes.append(note)
        return self

    # --- Methodes speciales (dunder methods) ---

    def __str__(self):
        return f"{self.nom} (id={self.id}) - moyenne {self.moyenne}/20"

    def __repr__(self):
        return f"Etudiant(id={self.id}, nom={self.nom!r}, notes={self._notes})"

    def __len__(self):
        return len(self._notes)

    def __eq__(self, autre):
        if not isinstance(autre, Etudiant):
            return NotImplemented
        return self.id == autre.id

    def __lt__(self, autre):
        if not isinstance(autre, Etudiant):
            return NotImplemented
        # Tri par moyenne decroissante, puis par nom croissant
        return (-self.moyenne, self.nom) < (-autre.moyenne, autre.nom)

    def __hash__(self):
        # Coherent avec __eq__ : deux etudiants egaux ont le meme hash
        return hash(self.id)


# ============================================================
# 3. HERITAGE : ETUDIANT BOURSIER
# ============================================================

class EtudiantBoursier(Etudiant):
    """Etudiant qui beneficie d'une bourse ; herite de Etudiant."""

    def __init__(self, identifiant, nom, montant_bourse, notes=None):
        super().__init__(identifiant, nom, notes)
        self.montant_bourse = montant_bourse

    @property
    def montant_bourse(self):
        return self._montant_bourse

    @montant_bourse.setter
    def montant_bourse(self, montant):
        if (not isinstance(montant, (int, float))
                or isinstance(montant, bool) or montant < 0):
            raise ValueError(
                "Le montant de la bourse doit etre un nombre positif ou nul."
            )
        self._montant_bourse = float(montant)

    def __str__(self):
        return f"{super().__str__()} - bourse {self.montant_bourse} EUR"


# ============================================================
# 4. DATACLASS : UN COURS ET SA NOTE
# ============================================================

@dataclass(frozen=True)
class Cours:
    code: str
    intitule: str
    credits: int
    note: float = 0.0

    def __post_init__(self):
        if self.credits <= 0:
            raise ValueError("Le nombre de credits doit etre strictement positif.")
        Etudiant.valider_note(self.note)

    @property
    def valide(self):
        return self.note >= 10


# ============================================================
# 5. CLASSE PROMOTION : COLLECTION D'ETUDIANTS
# ============================================================

class Promotion:
    """Gere les etudiants d'une promotion dans un dictionnaire id -> Etudiant."""

    def __init__(self, nom):
        self.nom = nom
        self._etudiants = {}

    def ajouter(self, etudiant):
        if etudiant.id in self._etudiants:
            raise DoublonEtudiantError(
                f"L'etudiant d'id {etudiant.id} existe deja dans la promotion."
            )
        self._etudiants[etudiant.id] = etudiant
        return self

    def rechercher(self, identifiant):
        if identifiant not in self._etudiants:
            raise EtudiantIntrouvableError(
                f"Aucun etudiant avec l'id {identifiant}."
            )
        return self._etudiants[identifiant]

    def supprimer(self, identifiant):
        etudiant = self.rechercher(identifiant)
        del self._etudiants[identifiant]
        return etudiant

    @property
    def etudiants(self):
        return list(self._etudiants.values())

    @property
    def taille(self):
        return len(self._etudiants)

    def classement(self):
        # Utilise l'operateur < defini dans Etudiant.__lt__
        return sorted(self._etudiants.values())

    def moyenne_promotion(self):
        if not self._etudiants:
            return 0.0
        total = sum(etudiant.moyenne for etudiant in self._etudiants.values())
        return round(total / len(self._etudiants), 2)

    def etudiants_valides(self, seuil=10):
        return [
            etudiant for etudiant in self._etudiants.values()
            if etudiant.moyenne >= seuil
        ]

    def __len__(self):
        return len(self._etudiants)

    def __str__(self):
        return f"Promotion {self.nom} : {self.taille} etudiant(s)"


# ============================================================
# 6. DEMONSTRATIONS
# ============================================================

print("=== 1. ENCAPSULATION ET PROPRIETES ===")
amina = Etudiant(1, "  amina ", [15.5, 12])
amina.ajouter_note(18)
print("str   :", amina)
print("repr  :", repr(amina))
print("Nombre de notes :", len(amina))
print("Moyenne :", amina.moyenne)

# La propriete notes renvoie une copie : la liste interne reste protegee
copie_notes = amina.notes
copie_notes.append(0)
print("Notes protegees :", amina.notes)

# Le setter du nom refuse un nom vide
try:
    amina.nom = "   "
except ValueError as erreur:
    print("Nom refuse :", erreur)

# La validation de note leve une exception personnalisee
try:
    amina.ajouter_note(25)
except NoteInvalideError as erreur:
    print("Note refusee :", erreur)

try:
    amina.ajouter_note("quinze")
except NoteInvalideError as erreur:
    print("Note refusee :", erreur)


print("\n=== 2. METHODES SPECIALES ===")
e1 = Etudiant(1, "Amina", [15.5, 12])
e2 = Etudiant(1, "amina", [8])
e3 = Etudiant(2, "Youssef", [13.8, 16])

print("e1 == e2 (meme id) :", e1 == e2)
print("e1 == e3           :", e1 == e3)
print("e1 < e3 (moyenne)  :", e1 < e3)
print("Tri (meilleure moyenne d'abord) :", sorted([e1, e3]))
print("Set avec doublon   :", len({e1, e2, e3}), "element(s) unique(s)")


print("\n=== 3. HERITAGE, STATICMETHOD ET CLASSMETHOD ===")
sofia = EtudiantBoursier(3, "sofia", 450, [16.2, 14])
print("Boursier        :", sofia)
print("Est un Etudiant :", isinstance(sofia, Etudiant))
print("Note validee    :", Etudiant.valider_note(14.5))

amine = Etudiant.depuis_dict(
    {"id": 4, "nom": "Amine", "notes": [11.4, 15]}
)
youssef = Etudiant.depuis_dict(
    {"id": 2, "nom": "Youssef", "moyenne_generale": 13.8}
)
print("Depuis dict     :", amine)
print("Depuis dict     :", youssef)


print("\n=== 4. DATACLASS ===")
cours = Cours("PY101", "Python avance", 6, 15.5)
print("Cours        :", cours)
print("Valide (>=10):", cours.valide)
print("En dict      :", asdict(cours))

# Dataclass gelee : toute modification leve une exception
try:
    cours.note = 10
except Exception as erreur:
    print("Modification refusee :", type(erreur).__name__)

# Validation dans __post_init__
try:
    Cours("PY102", "Cours invalide", 0, 12)
except ValueError as erreur:
    print("Cours refuse :", erreur)


print("\n=== 5. TRY / EXCEPT / ELSE / FINALLY ===")


def diviser(a, b):
    try:
        resultat = a / b
    except ZeroDivisionError:
        print("Erreur : division par zero impossible.")
        return None
    except TypeError:
        print("Erreur : les deux valeurs doivent etre des nombres.")
        return None
    else:
        print(f"Resultat : {a} / {b} = {resultat}")
        return resultat
    finally:
        print("Bloc finally execute (nettoyage).")


diviser(10, 2)
diviser(10, 0)
diviser("10", 2)


print("\n=== 6. MINI-PROJET : GESTION D'UNE PROMOTION ===")
promotion = Promotion("Licence 2 - Python")
promotion.ajouter(amina)
promotion.ajouter(youssef)
promotion.ajouter(sofia)
promotion.ajouter(amine)
promotion.ajouter(Etudiant.depuis_dict(
    {"id": 5, "nom": "Claire", "notes": [13, 16]}
))

print(promotion)
print("Taille (len) :", len(promotion))
print("Moyenne de la promotion :", promotion.moyenne_promotion())

print("Classement (via __lt__) :")
for rang, etudiant in enumerate(promotion.classement(), start=1):
    print(f"  {rang}. {etudiant}")

print("Etudiants valides :", [e.nom for e in promotion.etudiants_valides()])
print("Recherche id 2    :", promotion.rechercher(2))

# Ajout en double : exception personnalisee
try:
    promotion.ajouter(Etudiant(1, "Doublon"))
except DoublonEtudiantError as erreur:
    print("Doublon refuse :", erreur)

# Recherche d'un id absent : try / except / else / finally
try:
    promotion.rechercher(99)
except EtudiantIntrouvableError as erreur:
    print("Recherche echouee :", erreur)
else:
    print("Recherche reussie")
finally:
    print("Fin de la recherche (finally).")

# Suppression d'un etudiant existant
retire = promotion.supprimer(4)
print("Etudiant supprime :", retire.nom)
print("Nouvelle taille   :", promotion.taille)
print(promotion)
