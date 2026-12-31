# ============================================================
# DAY 5 - BLOCS, ENUMERABLE, PROCS ET LAMBDAS
# ============================================================
# Objectifs :
#  - parcourir et transformer des collections avec des blocs
#  - utiliser each, map, select, reject, reduce, yield...
#  - comprendre les Procs, les Lambdas et leurs differences
#  - manipuler les methodes Enumerable sur les donnees du day3/day4

require 'set'

# ==================================================
# DONNEES DE DEPART (reprises du day3_ex.rb / day4_ex.rb)
# ==================================================

etudiants = [
  { id: 1, nom: "Amina",   age: 20, moyenne_generale: 15.5 },
  { id: 2, nom: "Youssef", age: 22, moyenne_generale: 13.8 },
  { id: 3, nom: "Sofia",   age: 21, moyenne_generale: 16.2 },
  { id: 4, nom: "Amine",   age: 23, moyenne_generale: 11.4 }
]

# Set : ensemble sans doublons (l'ordre d'insertion est conserve)
competences = Set.new(["Python", "SQL", "Git", "Python", "Excel"])

nombres = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
mots = ["ruby", "bloc", "enumerable", "lambda", "proc"]

SEUIL_ADMISSION = 12.0

# Associe une moyenne a une mention (utilisee dans plusieurs sections)
def mention(moyenne)
  return "Bien" if moyenne >= 14
  return "Assez bien" if moyenne >= 12

  "Insuffisant"
end

puts "============================================================"
puts "DAY 5 - BLOCS, ENUMERABLE, PROCS ET LAMBDAS"
puts "============================================================"

# ==================================================
# 1. PARCOURIR AVEC each ET each_with_index
# ==================================================

puts "\n=== 1. PARCOURIR AVEC each ET each_with_index ==="

# each execute le bloc pour chaque element, sans retourner de nouveau tableau
etudiants.each do |etudiant|
  puts "#{etudiant[:nom]} a #{etudiant[:age]} ans - moyenne : #{etudiant[:moyenne_generale]}/20"
end

# each_with_index ajoute l'index (commencant a 0) comme second argument du bloc
etudiants.each_with_index do |etudiant, index|
  puts "  Etudiant n°#{index + 1} : #{etudiant[:nom]}"
end

# each fonctionne aussi sur un Set (qui est enumerable)
puts "Competences maitrisees :"
competences.each_with_index do |competence, index|
  puts "  #{index + 1}. #{competence}"
end

# ==================================================
# 2. TRANSFORMER AVEC map ET collect
# ==================================================

puts "\n=== 2. TRANSFORMER AVEC map ET collect ==="

# map retourne un NOUVEAU tableau contenant les resultats du bloc
moyennes = etudiants.map { |etudiant| etudiant[:moyenne_generale] }
p moyennes # [15.5, 13.8, 16.2, 11.4]

# collect est un alias exact de map
noms = etudiants.collect { |etudiant| etudiant[:nom] }
p noms # ["Amina", "Youssef", "Sofia", "Amine"]

# Construire des libelles a partir des donnees
bulletin = etudiants.map do |etudiant|
  "#{etudiant[:nom]} : #{format('%.2f', etudiant[:moyenne_generale])}/20 (#{mention(etudiant[:moyenne_generale])})"
end
bulletin.each { |ligne| puts "  #{ligne}" }

# map sur une plage (Range) : carres des nombres de 1 a 5
p (1..5).map { |n| n * n } # [1, 4, 9, 16, 25]

# ==================================================
# 3. FILTRER AVEC select, filter ET reject
# ==================================================

puts "\n=== 3. FILTRER AVEC select, filter ET reject ==="

# select garde les elements pour lesquels le bloc renvoie true
admis = etudiants.select { |etudiant| etudiant[:moyenne_generale] >= SEUIL_ADMISSION }
puts "Admis : #{admis.map { |e| e[:nom] }.join(', ')}"

# filter est un alias de select (Ruby 2.6+)
majeurs = etudiants.filter { |etudiant| etudiant[:age] >= 21 }
puts "Etudiants de 21 ans ou plus : #{majeurs.map { |e| e[:nom] }.join(', ')}"

# reject fait l'inverse de select : il rejette les elements qui verifient la condition
non_admis = etudiants.reject { |etudiant| etudiant[:moyenne_generale] >= SEUIL_ADMISSION }
puts "Non admis : #{non_admis.map { |e| e[:nom] }.join(', ')}"

# Filtrer des nombres
p nombres.select(&:even?) # [2, 4, 6, 8, 10]
p nombres.reject(&:odd?)  # [2, 4, 6, 8, 10]

# ==================================================
# 4. REDUIRE AVEC reduce ET inject
# ==================================================

puts "\n=== 4. REDUIRE AVEC reduce ET inject ==="

# reduce combine tous les elements en une seule valeur grace a un accumulateur
somme = nombres.reduce(0) { |accumulateur, n| accumulateur + n }
p somme # 55

# Forme abregee avec un symbole : inject(:+) est equivalent a reduce(0) { |a, n| a + n }
p nombres.inject(:+) # 55

# Factorielle de 10 avec une valeur initiale a 1
factorielle = nombres.reduce(1) { |accumulateur, n| accumulateur * n }
p factorielle # 3628800
p nombres.reduce(1, :*) # 3628800 (meme resultat, forme abregee)

# Appliquer reduce sur les donnees etudiantes
total_moyennes = etudiants.reduce(0.0) { |accumulateur, e| accumulateur + e[:moyenne_generale] }
moyenne_classe = total_moyennes / etudiants.size
puts format("Total des moyennes : %.1f/80 - moyenne de la classe : %.3f/20", total_moyennes, moyenne_classe)

# Construire une phrase au fil de l'eau
phrase = etudiants.reduce("") do |accumulateur, e|
  element = "#{e[:nom]} (#{e[:moyenne_generale]})"
  accumulateur.empty? ? element : "#{accumulateur}, #{element}"
end
puts "Etudiants : #{phrase}"

# Trouver le meilleur element avec reduce (sans valeur initiale)
meilleur = etudiants.reduce do |meilleur_courant, e|
  e[:moyenne_generale] > meilleur_courant[:moyenne_generale] ? e : meilleur_courant
end
puts "Meilleure moyenne (via reduce) : #{meilleur[:nom]} (#{meilleur[:moyenne_generale]})"

# Construire un hash de repartition avec reduce : ne pas oublier de retourner l'accumulateur
repartition_reduce = etudiants.reduce(Hash.new(0)) do |accumulateur, e|
  accumulateur[mention(e[:moyenne_generale])] += 1
  accumulateur
end
p repartition_reduce # {"Bien"=>2, "Assez bien"=>1, "Insuffisant"=>1}

# ==================================================
# 5. yield ET METHODES RECEVANT UN BLOC
# ==================================================

puts "\n=== 5. yield ET METHODES RECEVANT UN BLOC ==="

# yield appelle le bloc fourni a la methode, avec les valeurs qu'elle choisit
def repeter(times)
  return [] unless block_given? # block_given? indique si un bloc a ete passe

  resultat = []
  times.times do |i|
    resultat << yield(i) # transmet i au bloc et recupere sa valeur de retour
  end
  resultat
end

p repeter(4) { |i| i * 10 }             # [0, 10, 20, 30]
p repeter(3) { |i| "Bloc n°#{i + 1}" }   # ["Bloc n°1", "Bloc n°2", "Bloc n°3"]
p repeter(2)                             # [] (aucun bloc fourni)

# Une methode peut yield plusieurs valeurs a la fois
def afficher_mentions(etudiants)
  return unless block_given?

  etudiants.each do |etudiant|
    yield(etudiant[:nom], mention(etudiant[:moyenne_generale]))
  end
end

afficher_mentions(etudiants) do |nom, mention_etudiant|
  puts "  #{nom} => #{mention_etudiant}"
end

# Une methode peut utiliser le resultat du bloc pour construire une collection
def transformer(liste)
  return liste unless block_given?

  liste.map { |element| yield(element) }
end

p transformer([1, 2, 3]) { |n| n * n } # [1, 4, 9]

# Capturer explicitement le bloc dans un objet Proc avec &bloc
def appliquer(valeur, &bloc)
  return valeur if bloc.nil?

  bloc.call(valeur)
end

p appliquer(5) { |n| n + 1 }                 # 6
p appliquer(5, &->(n) { n * 3 })             # 15

# ==================================================
# 6. PROCS
# ==================================================

puts "\n=== 6. PROCS ==="

# Un Proc est un bloc transforme en objet : on peut le stocker et le rappeler plus tard
carre = proc { |x| x * x }
p carre.class    # Proc
p carre.call(6)  # 36
p carre[7]       # 49 (autre syntaxe pour appeler un Proc)
p carre.lambda?  # false
p carre.arity    # 1 (nombre d'arguments attendus)

# Un Proc est permissif sur le nombre d'arguments :
# - les arguments manquants valent nil
# - les arguments en trop sont ignores
saluer = proc { |prenom, formule = "Bonjour"| "#{formule}, #{prenom} !" }
p saluer.call("Amina")                                # "Bonjour, Amina !"
p saluer.call("Sofia", "Bonsoir")                     # "Bonsoir, Sofia !"
p saluer.call("Amine", "Salut", "argument en trop")   # "Salut, Amine !" (le 3e argument est ignore)
p saluer.arity                                        # 1 (pour un proc, seuls les arguments obligatoires sont comptes)

afficher_args = proc { |a, b| "a=#{a.inspect}, b=#{b.inspect}" }
p afficher_args.call(1)          # "a=1, b=nil" (argument manquant)
p afficher_args.call(1, 2, 3)    # "a=1, b=2" (argument en trop ignore)

# Un Proc capture les variables locales de son contexte de creation (fermeture / closure)
def creer_compteur(depart)
  valeur = depart
  proc { valeur += 1 } # valeur reste accessible et modifiable apres le retour de la methode
end

compteur = creer_compteur(10)
p compteur.call # 11
p compteur.call # 12
p compteur.call # 13

# Un Proc peut etre converti en bloc avec & et passe a une methode comme map
p [1, 2, 3, 4].map(&carre) # [1, 4, 9, 16]

# ==================================================
# 7. LAMBDAS ET DIFFERENCES AVEC LES PROCS
# ==================================================

puts "\n=== 7. LAMBDAS ET DIFFERENCES AVEC LES PROCS ==="

# Un lambda est un Proc special cree avec lambda { ... } ou ->(args) { ... }
double = lambda { |x| x * 2 }
p double.call(5) # 10
p double.lambda? # true
p double.arity   # 1

triple = ->(x) { x * 3 }
p triple.call(4) # 12
p triple[5]      # 15

# Difference n°1 : le lambda verifie strictement le nombre d'arguments
strict = ->(a, b) { a + b }
p strict.call(1, 2) # 3
begin
  strict.call(1) # un seul argument au lieu de deux
rescue ArgumentError => e
  puts "ArgumentError avec le lambda : #{e.message}"
end

# Un lambda peut aussi avoir des arguments optionnels
avec_defaut = ->(prenom, formule = "Bonjour") { "#{formule}, #{prenom} !" }
p avec_defaut.call("Amina") # "Bonjour, Amina !"
p avec_defaut.arity         # -2 (1 argument obligatoire + 1 optionnel)

# Difference n°2 : return dans un Proc sort de la methode englobante,
# alors que return dans un lambda ne sort que du lambda lui-meme
def retour_avec_proc
  action = proc { return :retour_du_proc }
  action.call
  :fin_normale_de_la_methode
end

def retour_avec_lambda
  action = -> { return :retour_du_lambda }
  action.call
  :fin_normale_de_la_methode
end

p retour_avec_proc   # :retour_du_proc (la methode est quittee immediatement)
p retour_avec_lambda # :fin_normale_de_la_methode (seul le lambda est quittee)

# Un lambda capture aussi son contexte : fabrique de multiplicateurs
def creer_multiplicateur(facteur)
  ->(x) { x * facteur }
end

fois_cinq = creer_multiplicateur(5)
p fois_cinq.call(3)           # 15
p [1, 2, 3].map(&fois_cinq)   # [5, 10, 15]

# ==================================================
# 8. SYMBOLES ET &:METHODE
# ==================================================

puts "\n=== 8. SYMBOLES ET &:METHODE ==="

# &:methode transforme un symbole en bloc qui appelle cette methode sur chaque element
# nombres.select(&:even?) est equivalent a nombres.select { |n| n.even? }
p nombres.select(&:even?)    # [2, 4, 6, 8, 10]
p nombres.reject(&:odd?)     # [2, 4, 6, 8, 10]
p nombres.map(&:to_s)        # ["1", "2", ..., "10"]
p mots.map(&:upcase)         # ["RUBY", "BLOC", "ENUMERABLE", "LAMBDA", "PROC"]
p mots.map(&:length)         # [4, 4, 10, 6, 4]
p mots.max_by(&:length)      # "enumerable"

# Avec un Set, on convertit d'abord en tableau pour utiliser les methodes de tableau
p competences.to_a.map(&:downcase) # ["python", "sql", "git", "excel"]

# Reutiliser une Struct (equivalent du namedtuple du day3) pour illustrer &:methode
FicheEtudiant = Struct.new(:id, :nom, :moyenne)
fiches = etudiants.map { |e| FicheEtudiant.new(e[:id], e[:nom], e[:moyenne_generale]) }

p fiches.map(&:nom)                  # ["Amina", "Youssef", "Sofia", "Amine"]
p fiches.sort_by(&:moyenne).map(&:nom) # ["Amine", "Youssef", "Amina", "Sofia"]
p fiches.max_by(&:moyenne).nom       # "Sofia"
p fiches.sum(&:moyenne).round(2)     # 56.9

# ==================================================
# 9. ENUMERABLE EN ACTION
# ==================================================

puts "\n=== 9. ENUMERABLE EN ACTION ==="

# --- 9.1 each_with_object -------------------------------------------------
puts "\n--- 9.1 each_with_object ---"

# chaque_with_object passe un accumulateur mutable en second argument du bloc
# et retourne cet accumulateur a la fin
noms_par_moyenne = etudiants.each_with_object({}) do |e, accumulateur|
  accumulateur[e[:nom]] = e[:moyenne_generale]
end
p noms_par_moyenne # {"Amina"=>15.5, "Youssef"=>13.8, "Sofia"=>16.2, "Amine"=>11.4}

carres = (1..5).each_with_object([]) { |n, accumulateur| accumulateur << n * n }
p carres # [1, 4, 9, 16, 25]

totaux_par_mention = etudiants.each_with_object(Hash.new(0.0)) do |e, accumulateur|
  accumulateur[mention(e[:moyenne_generale])] += e[:moyenne_generale]
end
p totaux_par_mention.transform_values { |total| total.round(1) } # {"Bien"=>31.7, "Assez bien"=>13.8, "Insuffisant"=>11.4}

# --- 9.2 group_by ---------------------------------------------------------
puts "\n--- 9.2 group_by ---"

# group_by regroupe les elements dans un hash selon la valeur retournee par le bloc
groupes = etudiants.group_by { |e| mention(e[:moyenne_generale]) }
groupes.each do |groupe, membres|
  puts "  #{groupe} : #{membres.map { |e| e[:nom] }.join(', ')}"
end

p nombres.group_by { |n| n.even? ? "pair" : "impair" }.transform_values(&:count) # {"impair"=>5, "pair"=>5}

# --- 9.3 partition --------------------------------------------------------
puts "\n--- 9.3 partition ---"

# partition separe les elements en deux tableaux : ceux qui verifient la condition, puis les autres
admis, non_admis = etudiants.partition { |e| e[:moyenne_generale] >= SEUIL_ADMISSION }
puts "  Admis     : #{admis.map { |e| e[:nom] }.join(', ')}"
puts "  Non admis : #{non_admis.map { |e| e[:nom] }.join(', ')}"

p nombres.partition(&:even?) # [[2, 4, 6, 8, 10], [1, 3, 5, 7, 9]]

# --- 9.4 sort_by, min_by ET max_by ----------------------------------------
puts "\n--- 9.4 sort_by, min_by et max_by ---"

# sort_by trie selon la cle retournee par le bloc (ici moyenne decroissante, puis id croissant pour departager les ex aequo)
classement = etudiants.sort_by { |e| [-e[:moyenne_generale], e[:id]] }
puts "  Classement : #{classement.map { |e| "#{e[:nom]} (#{e[:moyenne_generale]})" }.join(' > ')}"

plus_jeune = etudiants.min_by { |e| e[:age] }
plus_age = etudiants.max_by { |e| e[:age] }
meilleure_moyenne = etudiants.max_by { |e| e[:moyenne_generale] }
plus_faible_moyenne = etudiants.min_by { |e| e[:moyenne_generale] }

puts "  Plus jeune          : #{plus_jeune[:nom]} (#{plus_jeune[:age]} ans)"
puts "  Plus age            : #{plus_age[:nom]} (#{plus_age[:age]} ans)"
puts "  Meilleure moyenne   : #{meilleure_moyenne[:nom]} (#{meilleure_moyenne[:moyenne_generale]})"
puts "  Plus faible moyenne : #{plus_faible_moyenne[:nom]} (#{plus_faible_moyenne[:moyenne_generale]})"

# minmax_by retourne les deux extremes en un seul passage
jeune, age = etudiants.minmax_by { |e| e[:age] }
puts "  Extremes d'age      : #{jeune[:nom]} (#{jeune[:age]} ans) et #{age[:nom]} (#{age[:age]} ans)"

# --- 9.5 sum ET count -----------------------------------------------------
puts "\n--- 9.5 sum et count ---"

total = etudiants.sum { |e| e[:moyenne_generale] }
puts format("  Total des moyennes : %.1f", total)
puts format("  Moyenne de la classe : %.3f/20", total / etudiants.size)

# count sans argument compte les elements, avec un bloc il compte ceux qui verifient la condition
p nombres.count                   # 10
p nombres.count(&:even?)          # 5
p etudiants.count { |e| e[:moyenne_generale] >= 14 } # 2 (Amina et Sofia)
p etudiants.count { |e| e[:age] >= 21 }              # 3 (Youssef, Sofia, Amine)

# sum peut aussi prendre un bloc et directement additionner une expression
p nombres.sum { |n| n * n } # 385

# --- 9.6 any?, all?, none? ET one? ----------------------------------------
puts "\n--- 9.6 any?, all?, none? et one? ---"

p etudiants.any? { |e| e[:moyenne_generale] >= 16 }  # true  (Sofia a 16.2)
p etudiants.all? { |e| e[:moyenne_generale] >= 10 }  # true  (tous ont au moins 10)
p etudiants.none? { |e| e[:moyenne_generale] < 10 }  # true  (aucun n'est sous 10)
p etudiants.all? { |e| e[:age] >= 21 }               # false (Amina a 20 ans)
p etudiants.one? { |e| e[:nom] == "Sofia" }          # true  (un seul Sofia)
p nombres.any?(&:negative?)                          # false
p nombres.all?(&:positive?)                          # true

# --- 9.7 zip --------------------------------------------------------------
puts "\n--- 9.7 zip ---"

# zip associe les elements de plusieurs collections position par position
noms = etudiants.map { |e| e[:nom] }
moyennes = etudiants.map { |e| e[:moyenne_generale] }

p noms.zip(moyennes) # [["Amina", 15.5], ["Youssef", 13.8], ["Sofia", 16.2], ["Amine", 11.4]]

# Pratique pour construire un hash a partir de deux tableaux
p noms.zip(moyennes).to_h # {"Amina"=>15.5, "Youssef"=>13.8, "Sofia"=>16.2, "Amine"=>11.4}

# zip accepte plusieurs collections ; les collections plus courtes sont completees par nil
p [1, 2, 3].zip(["a", "b"], [:x, :y, :z]) # [[1, "a", :x], [2, "b", :y], [3, nil, :z]]

# --- 9.8 each_slice ET each_cons ------------------------------------------
puts "\n--- 9.8 each_slice et each_cons ---"

competences_triees = competences.to_a.sort # ["Excel", "Git", "Python", "SQL"]

# each_slice decoupe en tranches de n elements (sans chevauchement)
p competences_triees.each_slice(2).to_a # [["Excel", "Git"], ["Python", "SQL"]]
p (1..5).each_slice(2).to_a             # [[1, 2], [3, 4], [5]]

competences_triees.each_slice(2) do |tranche|
  puts "  Tranche : #{tranche.join(' / ')}"
end

# each_cons fait glisser une fenetre de n elements (avec chevauchement)
p (1..5).each_cons(2).to_a # [[1, 2], [2, 3], [3, 4], [4, 5]]
p competences_triees.each_cons(2).to_a # [["Excel", "Git"], ["Git", "Python"], ["Python", "SQL"]]

# --- 9.9 flat_map, filter_map, tally ET find -----------------------------
puts "\n--- 9.9 flat_map, filter_map, tally et find ---"

# flat_map applique le bloc puis aplatit le resultat d'un niveau
p [[1, 2], [3, 4], [5]].flat_map { |paire| paire } # [1, 2, 3, 4, 5]
p etudiants.flat_map { |e| [e[:nom], e[:moyenne_generale]] } # ["Amina", 15.5, "Youssef", 13.8, "Sofia", 16.2, "Amine", 11.4]

# filter_map garde uniquement les valeurs non nil retournees par le bloc
p etudiants.filter_map { |e| e[:nom] if e[:moyenne_generale] >= 15 } # ["Amina", "Sofia"]

# tally compte les occurrences de chaque valeur
p etudiants.map { |e| mention(e[:moyenne_generale]) }.tally # {"Bien"=>2, "Assez bien"=>1, "Insuffisant"=>1}

# find retourne le premier element qui verifie la condition (ou nil)
premier_bon = etudiants.find { |e| e[:moyenne_generale] >= 16 }
puts "  Premier etudiant avec 16 ou plus : #{premier_bon[:nom]}"
p etudiants.find_index { |e| e[:nom] == "Sofia" } # 2

# ==================================================
# 10. MINI-PROJET : BULLETIN ET STATISTIQUES DE LA CLASSE
# ==================================================

puts "\n=== 10. MINI-PROJET : BULLETIN ET STATISTIQUES DE LA CLASSE ==="

# Enchainement de methodes Enumerable sur les donnees du day3/day4 :
# tri -> indexation -> formatage
classement_final = etudiants.sort_by { |e| [-e[:moyenne_generale], e[:id]] }

lignes_bulletin = classement_final.each_with_index.map do |etudiant, index|
  rang = index + 1
  statut = etudiant[:moyenne_generale] >= SEUIL_ADMISSION ? "Admis" : "Non admis"
  format("%d. %-8s %5.2f/20  %-12s (%s)", rang, etudiant[:nom], etudiant[:moyenne_generale], mention(etudiant[:moyenne_generale]), statut)
end

puts "Bulletin de la classe :"
lignes_bulletin.each { |ligne| puts "  #{ligne}" }

total_general = etudiants.sum { |e| e[:moyenne_generale] }
moyenne_generale_classe = total_general / etudiants.size
admis_final, non_admis_final = etudiants.partition { |e| e[:moyenne_generale] >= SEUIL_ADMISSION }
repartition_finale = etudiants.map { |e| mention(e[:moyenne_generale]) }.tally
meilleur_final = etudiants.max_by { |e| e[:moyenne_generale] }
plus_jeune_final = etudiants.min_by { |e| e[:age] }

puts format("  Moyenne de la classe : %.3f/20", moyenne_generale_classe)
puts "  Meilleure moyenne    : #{meilleur_final[:nom]} (#{meilleur_final[:moyenne_generale]})"
puts "  Plus jeune           : #{plus_jeune_final[:nom]} (#{plus_jeune_final[:age]} ans)"
puts "  Admis / Non admis    : #{admis_final.size} / #{non_admis_final.size}"
puts "  Repartition          : #{repartition_finale.map { |m, n| "#{m} = #{n}" }.join(', ')}"

# ==================================================
# RESUME
# ==================================================

puts "\n============================================================"
puts "EXERCICE DAY 5 TERMINE AVEC SUCCES !"
puts "============================================================"
