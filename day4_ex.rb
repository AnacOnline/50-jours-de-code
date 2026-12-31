# ============================================================
# DAY 4 - SAUVEGARDE CSV / JSON DES DONNEES DU DAY 3
# ============================================================
# Mise en pratique de l'utilitaire sauvegarde.rb :
#  - etudiants_dict       : tableau de hashes
#  - etudiants_listes     : tableau de tableaux
#  - etudiants_tuple      : tableaux congeles (simulation de tuple)
#  - competences          : Set (ensemble sans doublons)
#  - registre_etudiants   : hash imbrique
#  - etudiants_namedtuple : instances de Struct

require 'set'
require_relative 'sauvegarde'

# ==================================================
# DONNEES (reprises du day3_ex.rb)
# ==================================================

etudiants_dict = [
  { id: 1, nom: "Amina", age: 20, moyenne_generale: 15.5 },
  { id: 2, nom: "Youssef", age: 22, moyenne_generale: 13.8 },
  { id: 3, nom: "Sofia", age: 21, moyenne_generale: 16.2 },
  { id: 4, nom: "Amine", age: 23, moyenne_generale: 11.4 }
]

etudiants_listes = [
  [1, "Amina", 20, 15.5],
  [2, "Youssef", 22, 13.8],
  [3, "Sofia", 21, 16.2],
  [4, "Amine", 23, 11.4]
]

# Ruby n'a pas de tuple natif : on utilise des tableaux congeles
etudiants_tuple = [
  [1, "Amina", 20, 15.5],
  [2, "Youssef", 22, 13.8],
  [3, "Sofia", 21, 16.2],
  [4, "Amine", 23, 11.4]
].map(&:freeze).freeze

competences = Set.new(["Python", "SQL", "Git", "Python", "Excel"])

registre_etudiants = {
  "ETUD-001" => { nom: "Amina", classe: "A" },
  "ETUD-002" => { nom: "Youssef", classe: "B" },
  "ETUD-003" => { nom: "Sofia", classe: "A" }
}

# Equivalente au namedtuple Python : Struct
Etudiant = Struct.new(:id, :nom, :moyenne)

etudiants_namedtuple = [
  Etudiant.new(1, "Amina", 15.5),
  Etudiant.new(2, "Youssef", 13.8),
  Etudiant.new(3, "Sofia", 16.2)
]

# ==================================================
# OUTIL COMMUN : SAUVEGARDE CSV + JSON
# ==================================================

def sauvegarder(nom_fichier, entetes, lignes, donnees_json)
  # CSV : premiere ligne = entetes, puis une ligne par enregistrement
  Sauvegarde.sauvegarder_csv(nom_fichier, [entetes] + lignes)

  # JSON : donnees serialisees avec une indentation de 2 espaces
  Sauvegarde.sauvegarder_json(nom_fichier, donnees_json)
end

# ==================================================
# 1. TABLEAU DE HASHES
# ==================================================

puts "\n=== 1. ETUDIANTS_DICT (tableau de hashes) ==="
p etudiants_dict

sauvegarder(
  "etudiants_dict",
  ["id", "nom", "age", "moyenne_generale"],
  etudiants_dict.map { |e| [e[:id], e[:nom], e[:age], e[:moyenne_generale]] },
  etudiants_dict
)

# ==================================================
# 2. TABLEAU DE TABLEAUX
# ==================================================

puts "\n=== 2. ETUDIANTS_LISTES (tableau de tableaux) ==="
p etudiants_listes

sauvegarder(
  "etudiants_listes",
  ["id", "nom", "age", "moyenne"],
  etudiants_listes,
  etudiants_listes
)

# ==================================================
# 3. TUPLE (TABLEAUX CONGELES)
# ==================================================

puts "\n=== 3. ETUDIANTS_TUPLE (tableaux congeles) ==="
p etudiants_tuple
puts "Tuple gele ? #{etudiants_tuple.frozen?}"

sauvegarder(
  "etudiants_tuple",
  ["id", "nom", "age", "moyenne"],
  etudiants_tuple,
  etudiants_tuple
)

# ==================================================
# 4. ENSEMBLE DE COMPETENCES
# ==================================================

competences_triees = competences.to_a.sort

puts "\n=== 4. COMPETENCES (Set trie) ==="
p competences_triees

sauvegarder(
  "competences",
  ["competence"],
  competences_triees.map { |competence| [competence] },
  competences_triees
)

# ==================================================
# 5. HASH IMBRIQUE (REGISTRE)
# ==================================================

puts "\n=== 5. REGISTRE_ETUDIANTS (hash imbrique) ==="
p registre_etudiants

lignes_registre = registre_etudiants.map do |id, info|
  [id, info[:nom], info[:classe]]
end

sauvegarder(
  "registre_etudiants",
  ["id", "nom", "classe"],
  lignes_registre,
  registre_etudiants
)

# ==================================================
# 6. NAMEDTUPLE (INSTANCES DE STRUCT)
# ==================================================

puts "\n=== 6. ETUDIANTS_NAMEDTUPLE (Struct Etudiant) ==="
p etudiants_namedtuple

# Struct n'est pas serialise directement en objet JSON : on convertit en hashes
etudiants_namedtuple_json = etudiants_namedtuple.map do |e|
  { id: e.id, nom: e.nom, moyenne: e.moyenne }
end

sauvegarder(
  "etudiants_namedtuple",
  ["id", "nom", "moyenne"],
  etudiants_namedtuple.map { |e| [e.id, e.nom, e.moyenne] },
  etudiants_namedtuple_json
)

# ==================================================
# RESUME
# ==================================================

puts "\n==================================="
puts "SAUVEGARDE TERMINEE AVEC SUCCES !"
puts "==================================="
puts "Fichiers CSV  : sauvegarde/csv/ (6 fichiers)"
puts "Fichiers JSON : sauvegarde/json/ (6 fichiers)"
