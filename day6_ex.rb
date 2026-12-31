# ============================================================
# DAY 6 - PROGRAMMATION ORIENTEE OBJET, MODULES ET EXCEPTIONS
# ============================================================
# Objectifs :
#  - definir des classes, des objets et des attributs
#  - comprendre attr_reader, attr_writer et attr_accessor
#  - utiliser initialize, les methodes d'instance et de classe (self.)
#  - mettre en place l'heritage et l'appel a super
#  - organiser le code avec des modules (mixins) et comprendre le polymorphisme
#  - gerer les erreurs avec begin/rescue/else/ensure et des exceptions personnalisees
#
# Fil rouge : les etudiants du day3/day4/day5 (Amina, Youssef, Sofia, Amine).

# ==================================================
# DEFINITIONS DE BASE : MODULES ET EXCEPTIONS
# ==================================================

# Module mixin : fournit la methode d'affichage aux classes qui l'incluent.
# Il utilise les methodes nom, age, classe et moyenne de la classe hote.
module Affichable
  def afficher
    "#{nom} (#{age} ans, classe #{classe}) - moyenne : #{format('%.2f', moyenne)}/20"
  end
end

# Module mixin : regroupe la logique devaluation (admission et mention).
# La encore, le module s'appuie sur la methode moyenne de la classe hote.
module Evaluable
  SEUIL_ADMISSION = 12.0

  def admis?
    moyenne >= SEUIL_ADMISSION
  end

  def mention
    return "Bien" if moyenne >= 14
    return "Assez bien" if moyenne >= 12

    "Insuffisant"
  end

  def statut
    admis? ? "Admis" : "Non admis"
  end
end

# Module utilise avec extend : ses methodes deviennent des methodes de classe.
module OutilsPromotion
  def moyenne_generale(etudiants)
    return 0.0 if etudiants.empty?

    (etudiants.sum(&:moyenne) / etudiants.size).round(3)
  end

  def repartition_admis(etudiants)
    etudiants.partition(&:admis?)
  end
end

# Exceptions personnalisees : elles heritent de StandardError via ErreurEtudiant.
# On peut ainsi rattraper une erreur precise ou toutes les erreurs "etudiantes".
class ErreurEtudiant < StandardError; end
class AgeInvalideError < ErreurEtudiant; end
class MoyenneInvalideError < ErreurEtudiant; end
class MontantBourseInvalideError < ErreurEtudiant; end

puts "============================================================"
puts "DAY 6 - POO, MODULES ET EXCEPTIONS EN RUBY"
puts "============================================================"

# ==================================================
# 1. CLASSE ETUDIANT : OBJETS, ATTRIBUTS ET initialize
# ==================================================

puts "\n=== 1. CLASSE ETUDIANT : OBJETS, ATTRIBUTS ET initialize ==="

class Etudiant
  # Mixins : les methodes de ces modules deviennent des methodes d'instance
  include Affichable
  include Evaluable

  # Extend : les methodes de ce module deviennent des methodes de CLASSE
  extend OutilsPromotion

  # attr_reader : lecture seule depuis l'exterieur
  attr_reader :id, :nom, :age, :moyenne

  # attr_writer : ecriture seule depuis l'exterieur
  attr_writer :commentaire

  # attr_accessor : lecture ET ecriture depuis l'exterieur
  attr_accessor :classe

  # initialize est appele automatiquement par Etudiant.new
  def initialize(id, nom, age, moyenne, classe: "Non définie")
    @id = id
    @nom = nom
    @age = age
    @moyenne = moyenne
    @classe = classe
    @commentaire = "Aucun commentaire"
    verifier_donnees! # valide l'age et la moyenne (voit les exceptions plus bas)
  end

  # Setters personnalises : ils controlent la valeur avant de la stocker
  def age=(nouvel_age)
    verifier_age!(nouvel_age)
    @age = nouvel_age
  end

  def moyenne=(nouvelle_moyenne)
    verifier_moyenne!(nouvelle_moyenne)
    @moyenne = nouvelle_moyenne
  end

  # Methode d'instance : utilise l'attribut @commentaire, accessible en ecriture seule
  def resume
    "#{nom} - #{@commentaire}"
  end

  # Redefinition de to_s : utilisee par puts, print et l'interpolation #{...}
  def to_s
    "#{nom} (#{moyenne}/20)"
  end

  private

  def verifier_donnees!
    verifier_age!(@age)
    verifier_moyenne!(@moyenne)
  end

  def verifier_age!(age)
    return if age.is_a?(Integer) && age.between?(15, 99)

    raise AgeInvalideError, "Âge invalide : #{age.inspect} (attendu : entier entre 15 et 99)"
  end

  def verifier_moyenne!(moyenne)
    return if moyenne.is_a?(Numeric) && moyenne.between?(0, 20)

    raise MoyenneInvalideError, "Moyenne invalide : #{moyenne.inspect} (attendu : nombre entre 0 et 20)"
  end
end

# Creation des objets avec Etudiant.new (donnees du day3/day4/day5)
etudiants = [
  Etudiant.new(1, "Amina",   20, 15.5, classe: "A"),
  Etudiant.new(2, "Youssef", 22, 13.8, classe: "B"),
  Etudiant.new(3, "Sofia",   21, 16.2, classe: "A"),
  Etudiant.new(4, "Amine",   23, 11.4, classe: "B")
]

amina = etudiants[0]
sofia = etudiants[2]

puts "Objets créés : #{etudiants.size}"
etudiants.each { |etudiant| puts "  #{etudiant.afficher}" }

puts "Classe d'Amina : #{amina.class}"
puts "Attributs lus : id=#{amina.id}, nom=#{amina.nom}, age=#{amina.age}, moyenne=#{amina.moyenne}, classe=#{amina.classe}"
puts "to_s redéfini : #{amina}"

# ==================================================
# 2. attr_reader, attr_writer ET attr_accessor
# ==================================================

puts "\n=== 2. attr_reader, attr_writer ET attr_accessor ==="

# attr_reader : on peut LIRE, mais pas ecrire
puts "attr_reader  -> nom = #{amina.nom} (lecture autorisée)"

# attr_writer : on peut ECRIRE, mais pas lire directement
amina.commentaire = "Dossier complet"
puts "attr_writer  -> commentaire= affecté, puis relu via resume : #{amina.resume}"

# attr_accessor : on peut LIRE et ECRIRE
amina.classe = "A+"
puts "attr_accessor -> nouvelle classe : #{amina.classe}"
amina.classe = "A" # on rétablit la classe d'origine pour la suite
puts "attr_accessor -> classe rétablie : #{amina.classe}"

# respond_to? permet de verifier quelles methodes sont generees
puts "  respond_to?(:nom)           => #{amina.respond_to?(:nom)}"
puts "  respond_to?(:nom=)          => #{amina.respond_to?(:nom=)}"
puts "  respond_to?(:commentaire)   => #{amina.respond_to?(:commentaire)}"
puts "  respond_to?(:commentaire=)  => #{amina.respond_to?(:commentaire=)}"
puts "  respond_to?(:classe)        => #{amina.respond_to?(:classe)}"
puts "  respond_to?(:classe=)       => #{amina.respond_to?(:classe=)}"

# ==================================================
# 3. METHODES D'INSTANCE ET METHODES DE CLASSE (self.)
# ==================================================

puts "\n=== 3. METHODES D'INSTANCE ET METHODES DE CLASSE (self.) ==="

# Methodes d'instance : elles s'appliquent a UN objet (admis?, mention, statut viennent du module Evaluable)
puts "Méthodes d'instance :"
etudiants.each do |etudiant|
  puts "  #{etudiant.nom} : admis?=#{etudiant.admis?} | mention=#{etudiant.mention} | statut=#{etudiant.statut}"
end

# Methodes de classe : elles s'appellent sur la CLASSE et sont definies avec self.
class Etudiant
  # Retourne le seuil d'admission defini dans le module Evaluable
  def self.seuil_admission
    Evaluable::SEUIL_ADMISSION
  end

  # Factory : construit un Etudiant a partir d'un hash (comme ceux du day3)
  def self.creer_depuis_hash(donnees)
    new(
      donnees.fetch(:id),
      donnees.fetch(:nom),
      donnees.fetch(:age),
      donnees.fetch(:moyenne_generale),
      classe: donnees.fetch(:classe, "Non définie")
    )
  end

  # Retourne le meilleur etudiant (moyenne decroissante, puis id croissant en cas d'egalite)
  def self.meilleur(etudiants)
    etudiants.max_by { |etudiant| [etudiant.moyenne, -etudiant.id] }
  end

  # Trie les etudiants par moyenne decroissante, puis par id croissant
  def self.trier_par_moyenne(etudiants)
    etudiants.sort_by { |etudiant| [-etudiant.moyenne, etudiant.id] }
  end
end

puts "Méthodes de classe :"
puts "  Etudiant.seuil_admission = #{Etudiant.seuil_admission}"
meilleur = Etudiant.meilleur(etudiants)
puts "  Etudiant.meilleur(etudiants) = #{meilleur.nom} (#{meilleur.moyenne})"
classement = Etudiant.trier_par_moyenne(etudiants)
puts "  Etudiant.trier_par_moyenne(etudiants) = #{classement.map(&:nom).join(' > ')}"

# Utilisation de la factory avec un hash du day3 enrichi d'une classe
nadia = Etudiant.creer_depuis_hash(
  { id: 5, nom: "Nadia", age: 19, moyenne_generale: 14.7, classe: "A" }
)
puts "  Factory Etudiant.creer_depuis_hash : #{nadia.afficher}"

# ==================================================
# 4. HERITAGE : EtudiantBoursier < Etudiant ET super
# ==================================================

puts "\n=== 4. HERITAGE : EtudiantBoursier < Etudiant ET super ==="

# EtudiantBoursier herite de tous les attributs et methodes d'Etudiant
class EtudiantBoursier < Etudiant
  attr_reader :montant_bourse

  def initialize(id, nom, age, moyenne, montant_bourse, classe: "Non définie")
    # super(...) appelle Etudiant#initialize avec les arguments choisis.
    # On ne transmet pas montant_bourse au parent : il n'en a pas besoin.
    super(id, nom, age, moyenne, classe: classe)
    @montant_bourse = montant_bourse
    verifier_bourse!(@montant_bourse)
  end

  # Redefinition de afficher : on reutilise le parent avec super, puis on complete
  def afficher
    "#{super} | bourse : #{format('%.2f', montant_bourse)} €"
  end

  # Redefinition de statut : super appelle Evaluable#statut via l'heritage
  def statut
    "#{super} (boursier)"
  end

  private

  def verifier_bourse!(montant)
    return if montant.is_a?(Numeric) && montant >= 0

    raise MontantBourseInvalideError, "Montant de bourse invalide : #{montant.inspect} (attendu : nombre positif ou nul)"
  end
end

youssef_boursier = EtudiantBoursier.new(2, "Youssef", 22, 13.8, 1500.0, classe: "B")
amine_boursier = EtudiantBoursier.new(4, "Amine", 23, 11.4, 900.0, classe: "B")

puts "EtudiantBoursier < Etudiant ? #{EtudiantBoursier < Etudiant}"
puts "Youssef boursier est-il un Etudiant ? #{youssef_boursier.is_a?(Etudiant)}"
puts "  youssef_boursier.afficher : #{youssef_boursier.afficher}"
puts "  youssef_boursier.statut   : #{youssef_boursier.statut}"
puts "  amine_boursier.afficher   : #{amine_boursier.afficher}"
puts "  amine_boursier.statut     : #{amine_boursier.statut}"
puts "  Héritage des accesseurs   : youssef_boursier.classe = #{youssef_boursier.classe}, youssef_boursier.montant_bourse = #{youssef_boursier.montant_bourse}"

# ==================================================
# 5. POLYMORPHISME : REDEFINITION ET DUCK TYPING
# ==================================================

puts "\n=== 5. POLYMORPHISME : REDEFINITION ET DUCK TYPING ==="

# Polymorphisme d'heritage : le meme appel produit un comportement different
# selon la classe reelle de l'objet (Etudiant ou EtudiantBoursier).
promotion_initiale = [amina, youssef_boursier, sofia, amine_boursier]

puts "Polymorphisme d'héritage (même appel, comportements différents) :"
promotion_initiale.each do |etudiant|
  puts "  #{etudiant.afficher}"
  puts "    statut : #{etudiant.statut} | admis? : #{etudiant.admis?} | mention : #{etudiant.mention}"
end

# Duck typing : une classe sans lien d'heritage peut etre utilisee si elle
# repond aux memes methodes (ici afficher).
class Enseignant
  attr_reader :nom, :matiere

  def initialize(nom, matiere)
    @nom = nom
    @matiere = matiere
  end

  def afficher
    "Professeur #{nom} - matière : #{matiere}"
  end
end

prof = Enseignant.new("M. Martin", "Ruby")

def presenter(objets)
  objets.each { |objet| puts "  #{objet.afficher}" }
end

puts "Duck typing (Etudiant, EtudiantBoursier et Enseignant répondent à afficher) :"
presenter([amina, prof, youssef_boursier])
puts "  M. Martin est-il un Etudiant ? #{prof.is_a?(Etudiant)} (pourtant presenter l'accepte)"

# ==================================================
# 6. MODULES ET MIXINS : include, extend ET ancestors
# ==================================================

puts "\n=== 6. MODULES ET MIXINS : include, extend ET ancestors ==="

# include : les modules inclus apparaissent dans la chaine d'ancetres de la classe
puts "  Etudiant.ancestors : #{Etudiant.ancestors.join(' > ')}"
puts "  Etudiant.include?(Evaluable)  => #{Etudiant.include?(Evaluable)}"
puts "  Etudiant.include?(Affichable) => #{Etudiant.include?(Affichable)}"

# Les methodes des modules inclus sont utilisables sur les objets
puts "  amina.admis? (module Evaluable)   => #{amina.admis?}"
puts "  amina.mention (module Evaluable)  => #{amina.mention}"
puts "  amina.afficher (module Affichable) => #{amina.afficher}"

# extend : les methodes du module deviennent des methodes de classe
puts "  Etudiant.respond_to?(:moyenne_generale) => #{Etudiant.respond_to?(:moyenne_generale)}"
puts "  Etudiant.moyenne_generale(etudiants)    = #{Etudiant.moyenne_generale(etudiants)}"
admis_module, non_admis_module = Etudiant.repartition_admis(etudiants)
puts "  Etudiant.repartition_admis(etudiants)   = #{admis_module.map(&:nom).join(', ')} / #{non_admis_module.map(&:nom).join(', ')}"
puts "  OutilsPromotion dans Etudiant.ancestors ? #{Etudiant.ancestors.include?(OutilsPromotion)} (extend ajoute des méthodes de classe, pas des méthodes d'instance)"

# ==================================================
# 7. EXCEPTIONS : begin/rescue/else/ensure ET EXCEPTIONS PERSONNALISEES
# ==================================================

puts "\n=== 7. EXCEPTIONS : begin/rescue/else/ensure ET EXCEPTIONS PERSONNALISEES ==="

# --- 7.1 begin/rescue/else/ensure avec une exception standard ------------
puts "\n--- 7.1 begin/rescue/else/ensure avec ZeroDivisionError ---"

def diviser(a, b)
  begin
    resultat = a / b
  rescue ZeroDivisionError => e
    "Erreur attrapée : #{e.class} - #{e.message}"
  else
    # Le bloc else ne s'execute que si aucune exception n'a ete levee
    "Résultat de #{a} / #{b} = #{resultat}"
  ensure
    # Le bloc ensure s'execute TOUJOURS, qu'il y ait eu une exception ou non
    puts "  [ensure] La méthode diviser(#{a}, #{b}) est terminée."
  end
end

puts "Division valide :"
puts "  #{diviser(10, 2)}"
puts "Division par zéro :"
puts "  #{diviser(10, 0)}"

# --- 7.2 Exceptions personnalisees a la creation -------------------------
puts "\n--- 7.2 Exceptions personnalisées à la création ---"

puts "  Hiérarchie : #{AgeInvalideError.ancestors.take(4).join(' < ')}"

begin
  Etudiant.new(6, "Sans âge valide", 12, 10.0)
rescue AgeInvalideError => e
  puts "  AgeInvalideError attrapée : #{e.message}"
end

begin
  Etudiant.new(7, "Sans moyenne valide", 20, 25.0)
rescue MoyenneInvalideError => e
  puts "  MoyenneInvalideError attrapée : #{e.message}"
end

begin
  EtudiantBoursier.new(8, "Bourse négative", 20, 14.0, -50)
rescue MontantBourseInvalideError => e
  puts "  MontantBourseInvalideError attrapée : #{e.message}"
end

# --- 7.3 Validation des setters et etat preserve -------------------------
puts "\n--- 7.3 Validation des setters et état préservé ---"

puts "  Amina avant : age=#{amina.age}, moyenne=#{amina.moyenne}"

begin
  amina.age = 12
rescue AgeInvalideError => e
  puts "  age= refusé : #{e.message}"
ensure
  puts "  age après la tentative : #{amina.age} (inchangé)"
end

begin
  amina.moyenne = 25
rescue ErreurEtudiant => e # attrape MoyenneInvalideError grace a l'heritage
  puts "  moyenne= refusé (#{e.class}) : #{e.message}"
ensure
  puts "  moyenne après la tentative : #{amina.moyenne} (inchangée)"
end

# --- 7.4 Methode avec begin/rescue/else/ensure ---------------------------
puts "\n--- 7.4 Méthode complète avec begin/rescue/else/ensure ---"

def creer_etudiant_valide(id, nom, age, moyenne)
  begin
    etudiant = Etudiant.new(id, nom, age, moyenne)
  rescue ErreurEtudiant => e
    puts "  [rescue] Création refusée (#{e.class}) : #{e.message}"
    nil
  else
    puts "  [else] Création réussie : #{etudiant.afficher}"
    etudiant
  ensure
    puts "  [ensure] Fin de la tentative de création."
  end
end

puts "Création valide :"
etudiant_cree = creer_etudiant_valide(10, "Karim", 18, 12.5)
puts "  Retour : #{etudiant_cree.nil? ? 'nil' : etudiant_cree.nom}"

puts "Création invalide :"
etudiant_refuse = creer_etudiant_valide(11, "Test", 14, 10.0)
puts "  Retour : #{etudiant_refuse.nil? ? 'nil' : etudiant_refuse.nom}"

# ==================================================
# 8. MINI-PROJET : PROMOTION, POLYMORPHISME ET GESTION DES ERREURS
# ==================================================

puts "\n=== 8. MINI-PROJET : PROMOTION, POLYMORPHISME ET GESTION DES ERREURS ==="

promotion = promotion_initiale.dup # copie du tableau : la promotion initiale reste intacte

def afficher_promotion(titre, promotion)
  puts titre
  classement = Etudiant.trier_par_moyenne(promotion)
  classement.each_with_index do |etudiant, index|
    puts "  #{index + 1}. #{etudiant.afficher}"
    puts "     statut : #{etudiant.statut} | mention : #{etudiant.mention}"
  end
end

afficher_promotion("Promotion initiale (#{promotion.size} étudiants) :", promotion)

# Controler le type a l'inscription : contrairement a presenter (duck typing),
# on exige ici explicitement un objet de la famille Etudiant.
def ajouter_etudiant(promotion, candidat)
  raise ArgumentError, "Seul un Etudiant peut être inscrit dans la promotion" unless candidat.is_a?(Etudiant)

  promotion << candidat
  promotion
end

begin
  ajouter_etudiant(promotion, prof)
rescue ArgumentError => e
  puts "  Ajout refusé : #{e.message}"
end

ajouter_etudiant(promotion, nadia)
puts "  Nadia a été ajoutée : la promotion compte maintenant #{promotion.size} étudiants."

afficher_promotion("Promotion finale (#{promotion.size} étudiants) :", promotion)

boursiers = promotion.grep(EtudiantBoursier)
total_bourses = boursiers.sum(&:montant_bourse)

puts format("  Moyenne générale de la promotion : %.2f/20", Etudiant.moyenne_generale(promotion))
puts "  Admis : #{promotion.count(&:admis?)} / #{promotion.size}"
puts "  Boursiers : #{boursiers.map(&:nom).join(', ')} (#{boursiers.size})"
puts format("  Montant total des bourses : %.2f €", total_bourses)

# ==================================================
# RESUME
# ==================================================

puts "\n============================================================"
puts "EXERCICE DAY 6 TERMINE AVEC SUCCES !"
puts "============================================================"
