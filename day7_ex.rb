# ============================================================
# DAY 7 - ENUMERABLE AVANCE, METAPROGRAMMATION, REGEX ET E/S JSON/CSV
# ============================================================
# Objectifs :
#  - approfondir Enumerable : group_by, tally, partition, each_with_object,
#    filter_map, zip, each_slice, each_cons, lazy...
#  - creer une collection personnalisee en incluant le module Enumerable
#  - decouvrir la metaprogrammation : define_method, method_missing,
#    respond_to_missing?, send, public_send, instance_variable_get
#  - utiliser les expressions regulieres : validation, captures nommees, scan, gsub
#  - lire et ecrire des fichiers JSON et CSV dans un dossier temporaire propre
#  - realiser un mini-projet : rapport de promotion exporte et reimporte
#
# Fil rouge : les etudiants des days precedents (Amina, Youssef, Sofia, Amine, Nadia).
# Le programme est autonome, deterministe et n'ecrit aucun fichier dans le depot.

require 'csv'
require 'json'
require 'tmpdir'

# ==================================================
# OUTILS DE TEST
# ==================================================

TESTS = { reussis: 0, total: 0 }

def verifier(condition, description)
  TESTS[:total] += 1
  raise "Echec du test : #{description}" unless condition

  TESTS[:reussis] += 1
  puts "  [OK] #{description}"
end

def proche?(valeur, attendue, tolerance = 1e-9)
  (valeur - attendue).abs < tolerance
end

def fmt(valeur)
  format('%.2f', valeur)
end

def capturer
  yield
  nil
rescue StandardError => erreur
  erreur
end

# ==================================================
# MODELE ET DONNEES DE DEPART
# ==================================================

class ErreurEtudiant < StandardError; end

class Etudiant
  SEUIL_ADMISSION = 12.0

  attr_reader :id, :nom, :age, :moyenne, :filiere, :competences

  def initialize(id:, nom:, age:, moyenne:, filiere:, competences: [])
    @id = id
    @nom = nom
    @age = age
    @moyenne = moyenne
    @filiere = filiere
    @competences = competences.dup
    verifier_donnees!
  end

  def admis?
    moyenne >= SEUIL_ADMISSION
  end

  def mention
    return "Bien" if moyenne >= 14
    return "Assez bien" if moyenne >= 12

    "Insuffisant"
  end

  def to_h
    {
      id: id,
      nom: nom,
      age: age,
      moyenne: moyenne,
      filiere: filiere,
      competences: competences.dup
    }
  end

  def to_s
    "#{nom} (#{fmt(moyenne)}/20, #{filiere})"
  end

  private

  def verifier_donnees!
    raise ErreurEtudiant, "Nom invalide : #{nom.inspect}" unless nom.is_a?(String) && !nom.strip.empty?
    raise ErreurEtudiant, "Age invalide : #{age.inspect} (attendu : entier entre 15 et 99)" unless age.is_a?(Integer) && age.between?(15, 99)
    raise ErreurEtudiant, "Moyenne invalide : #{moyenne.inspect} (attendu : nombre entre 0 et 20)" unless moyenne.is_a?(Numeric) && moyenne.between?(0, 20)
    raise ErreurEtudiant, "Filiere invalide : #{filiere.inspect}" unless filiere.is_a?(String) && !filiere.strip.empty?
    raise ErreurEtudiant, "Competences invalides : #{competences.inspect}" unless competences.is_a?(Array) && competences.all? { |c| c.is_a?(String) }
  end
end

ETUDIANTS = [
  Etudiant.new(id: 1, nom: "Amina",   age: 20, moyenne: 15.5, filiere: "Informatique",  competences: ["Python", "SQL", "Git"]),
  Etudiant.new(id: 2, nom: "Youssef", age: 22, moyenne: 13.8, filiere: "Data",          competences: ["Python", "Excel"]),
  Etudiant.new(id: 3, nom: "Sofia",   age: 21, moyenne: 16.2, filiere: "Informatique",  competences: ["JavaScript", "Git", "SQL"]),
  Etudiant.new(id: 4, nom: "Amine",   age: 23, moyenne: 11.4, filiere: "Data",          competences: ["Excel", "SQL"]),
  Etudiant.new(id: 5, nom: "Nadia",   age: 19, moyenne: 14.7, filiere: "Mathematiques", competences: ["Python", "R"])
].freeze

# ==================================================
# COLLECTION PERSONNALISEE : PROMOTION
# ==================================================

class Promotion
  include Enumerable

  def initialize(etudiants = [])
    @etudiants = []
    etudiants.each { |etudiant| ajouter(etudiant) }
  end

  # each est la seule methode obligatoire pour inclure Enumerable.
  # Sans bloc, on renvoie un Enumerator (comme les collections Ruby).
  def each
    return enum_for(:each) unless block_given?

    @etudiants.each { |etudiant| yield etudiant }
    self
  end

  def ajouter(etudiant)
    raise ArgumentError, "Seul un Étudiant peut être ajouté à la promotion." unless etudiant.is_a?(Etudiant)

    @etudiants << etudiant
    self
  end

  def <<(etudiant)
    ajouter(etudiant)
  end

  def size
    @etudiants.size
  end

  alias length size

  def empty?
    @etudiants.empty?
  end

  def moyenne_generale
    return 0.0 if empty?

    (sum(&:moyenne) / size).round(2)
  end

  def admis
    select(&:admis?)
  end

  def classement
    sort_by { |etudiant| [-etudiant.moyenne, etudiant.id] }
  end

  def filieres
    map(&:filiere).uniq.sort
  end

  def to_s
    "Promotion(#{size} étudiants, moyenne #{fmt(moyenne_generale)})"
  end
end

puts "============================================================"
puts "DAY 7 - ENUMERABLE AVANCE, METAPROGRAMMATION, REGEX ET E/S"
puts "============================================================"

# ==================================================
# 1. ENUMERABLE AVANCE
# ==================================================

puts "\n=== 1. ENUMERABLE AVANCE ==="

# --- 1.1 group_by : regrouper les elements par cle ------------------------
groupes_filiere = ETUDIANTS.group_by(&:filiere)
puts "Filières : #{groupes_filiere.transform_values { |groupe| groupe.map(&:nom) }}"
verifier(groupes_filiere.keys == ["Informatique", "Data", "Mathematiques"],
         "group_by : filières dans l'ordre d'apparition")
verifier(groupes_filiere.transform_values(&:size) == { "Informatique" => 2, "Data" => 2, "Mathematiques" => 1 },
         "group_by : effectifs par filière")

# --- 1.2 tally : compter les occurrences -----------------------------------
repartition_mentions = ETUDIANTS.map(&:mention).tally
puts "Mentions : #{repartition_mentions}"
verifier(repartition_mentions == { "Bien" => 3, "Assez bien" => 1, "Insuffisant" => 1 },
         "tally : répartition des mentions")
verifier(ETUDIANTS.flat_map(&:competences).tally["SQL"] == 3,
         "tally : SQL maîtrisé par 3 étudiants")

competences_uniques = ETUDIANTS.flat_map(&:competences).uniq.sort
puts "Compétences distinctes : #{competences_uniques.join(', ')}"
verifier(competences_uniques == ["Excel", "Git", "JavaScript", "Python", "R", "SQL"],
         "flat_map + uniq + sort : compétences distinctes")

# --- 1.3 partition : separer en deux groupes -------------------------------
admis, non_admis = ETUDIANTS.partition(&:admis?)
puts "Admis : #{admis.map(&:nom).join(', ')}"
puts "Non admis : #{non_admis.map(&:nom).join(', ')}"
verifier(admis.map(&:nom) == ["Amina", "Youssef", "Sofia", "Nadia"] && non_admis.map(&:nom) == ["Amine"],
         "partition : admis (>= 12) et non admis")

# --- 1.4 each_with_object : construire un nouvel objet en un passage --------
moyennes_par_nom = ETUDIANTS.each_with_object({}) { |etudiant, acc| acc[etudiant.nom] = etudiant.moyenne }
puts "Moyennes par nom : #{moyennes_par_nom}"
verifier(moyennes_par_nom.keys == ["Amina", "Youssef", "Sofia", "Amine", "Nadia"],
         "each_with_object : ordre des clés conservé")
verifier(moyennes_par_nom["Sofia"] == 16.2,
         "each_with_object : moyenne de Sofia")

# --- 1.5 filter_map, min_by, max_by, minmax_by ------------------------------
noms_moyenne_haute = ETUDIANTS.filter_map { |etudiant| etudiant.nom if etudiant.moyenne >= 15 }
puts "Moyenne >= 15 : #{noms_moyenne_haute.join(', ')}"
verifier(noms_moyenne_haute == ["Amina", "Sofia"],
         "filter_map : noms avec moyenne >= 15")
verifier(ETUDIANTS.min_by(&:moyenne).nom == "Amine",
         "min_by : moyenne la plus basse = Amine")
verifier(ETUDIANTS.max_by(&:moyenne).nom == "Sofia",
         "max_by : meilleure moyenne = Sofia")
verifier(ETUDIANTS.minmax_by(&:moyenne).map(&:nom) == ["Amine", "Sofia"],
         "minmax_by : minimum et maximum")

# --- 1.6 sort_by : trier sans modifier la collection ------------------------
classement = ETUDIANTS.sort_by { |etudiant| [-etudiant.moyenne, etudiant.id] }
puts "Classement : #{classement.map(&:nom).join(' > ')}"
verifier(classement.map(&:nom) == ["Sofia", "Amina", "Nadia", "Youssef", "Amine"],
         "sort_by : classement par moyenne décroissante")
verifier(ETUDIANTS.first.nom == "Amina",
         "sort_by : tableau d'origine inchangé")

# --- 1.7 sum : total et moyenne ---------------------------------------------
total_moyennes = ETUDIANTS.sum(&:moyenne)
moyenne_promotion = (total_moyennes / ETUDIANTS.size).round(2)
puts "Total des moyennes : #{fmt(total_moyennes)} | moyenne : #{fmt(moyenne_promotion)}"
verifier(proche?(total_moyennes, 71.6), "sum : total des moyennes = 71.6")
verifier(proche?(moyenne_promotion, 14.32), "sum : moyenne générale = 14.32")

# --- 1.8 zip et to_h : associer deux collections ----------------------------
paires = ETUDIANTS.map(&:nom).zip(ETUDIANTS.map(&:age))
verifier(paires.first == ["Amina", 20] && paires.last == ["Nadia", 19],
         "zip : noms associés aux âges")
ages_par_id = ETUDIANTS.to_h { |etudiant| [etudiant.id, etudiant.age] }
verifier(ages_par_id == { 1 => 20, 2 => 22, 3 => 21, 4 => 23, 5 => 19 },
         "to_h : table id => âge")

# --- 1.9 each_slice et each_cons --------------------------------------------
tranches = ETUDIANTS.each_slice(2).map { |tranche| tranche.map(&:nom) }
verifier(tranches == [["Amina", "Youssef"], ["Sofia", "Amine"], ["Nadia"]],
         "each_slice(2) : découpage en blocs de 2")
paires_consecutives = ETUDIANTS.each_cons(2).map { |a, b| "#{a.nom}-#{b.nom}" }
verifier(paires_consecutives.size == 4 && paires_consecutives.first == "Amina-Youssef" && paires_consecutives.last == "Amine-Nadia",
         "each_cons(2) : paires consécutives")

# --- 1.10 lazy : evaluer une suite infinie a la demande ---------------------
multiples_de_trois = (1..Float::INFINITY).lazy.select { |n| (n % 3).zero? }.map { |n| n * 2 }.first(5)
puts "Premiers multiples de 3 doublés : #{multiples_de_trois.join(', ')}"
verifier(multiples_de_trois == [6, 12, 18, 24, 30],
         "lazy : suite infinie évaluée jusqu'à 5 éléments")

# ==================================================
# 2. COLLECTION PERSONNALISEE : PROMOTION ET MODULE ENUMERABLE
# ==================================================

puts "\n=== 2. COLLECTION PERSONNALISEE : PROMOTION ET MODULE ENUMERABLE ==="

promotion = Promotion.new(ETUDIANTS)

verifier(Promotion.ancestors.include?(Enumerable), "Promotion inclut le module Enumerable")
verifier(promotion.is_a?(Enumerable), "Une instance de Promotion est un Enumerable")
puts "Promotion : #{promotion}"
verifier(promotion.size == 5 && promotion.length == 5 && !promotion.empty?,
         "size, length et empty?")
verifier(promotion.to_s == "Promotion(5 étudiants, moyenne 14.32)",
         "to_s : résumé déterministe")
verifier(proche?(promotion.moyenne_generale, 14.32), "moyenne_generale : 14.32")
verifier(Promotion.new.moyenne_generale == 0.0 && Promotion.new.empty?,
         "Promotion vide : moyenne 0.0")

# each sans bloc renvoie un Enumerator : les methodes Enumerable l'utilisent.
enumeration = promotion.each
verifier(enumeration.is_a?(Enumerator), "each sans bloc renvoie un Enumerator")
verifier(enumeration.map(&:nom) == ["Amina", "Youssef", "Sofia", "Amine", "Nadia"],
         "Enumerable#map via each")
verifier(promotion.map(&:nom).first(2) == ["Amina", "Youssef"] && promotion.first(2).map(&:nom) == ["Amina", "Youssef"],
         "map et first hérités d'Enumerable")
verifier(promotion.select(&:admis?).map(&:nom) == ["Amina", "Youssef", "Sofia", "Nadia"],
         "select hérité d'Enumerable")
verifier(promotion.reject(&:admis?).map(&:nom) == ["Amine"],
         "reject hérité d'Enumerable")
verifier(promotion.count(&:admis?) == 4,
         "count avec bloc hérité d'Enumerable")
verifier(promotion.min_by(&:moyenne).nom == "Amine" && promotion.max_by(&:moyenne).nom == "Sofia",
         "min_by et max_by hérités d'Enumerable")
verifier(promotion.sort_by(&:nom).map(&:nom) == ["Amina", "Amine", "Nadia", "Sofia", "Youssef"],
         "sort_by hérité d'Enumerable")
verifier(promotion.filieres == ["Data", "Informatique", "Mathematiques"],
         "filieres : tri alphabétique")
verifier(promotion.classement.map(&:nom) == ["Sofia", "Amina", "Nadia", "Youssef", "Amine"],
         "classement : moyenne décroissante puis id")
verifier(promotion.admis.map(&:nom) == ["Amina", "Youssef", "Sofia", "Nadia"],
         "admis : sélection des étudiants >= 12")

retour_each = promotion.each { |etudiant| etudiant.nom }
verifier(retour_each.equal?(promotion), "each avec bloc renvoie la promotion")

# Copie independante : ajouter a la copie ne modifie pas la promotion d'origine.
promotion_copie = Promotion.new(promotion.first(2))
verifier(promotion_copie.size == 2 && promotion.size == 5,
         "initialize copie les étudiants sans modifier l'original")
ajout = promotion_copie.ajouter(ETUDIANTS[2])
verifier(ajout.equal?(promotion_copie) && promotion_copie.size == 3 && promotion_copie.to_a.last.nom == "Sofia",
         "ajouter : chaînage et prise en compte")
verifier((promotion_copie << ETUDIANTS[4]).size == 4,
         "opérateur << : ajout d'un étudiant")

erreur_ajout = capturer { promotion_copie.ajouter("pas un étudiant") }
verifier(erreur_ajout.is_a?(ArgumentError) && erreur_ajout.message.include?("promotion"),
         "ajouter refuse un objet qui n'est pas un Étudiant")
verifier(promotion_copie.size == 4, "un ajout refusé ne modifie pas la collection")
erreur_construction = capturer { Promotion.new([Object.new]) }
verifier(erreur_construction.is_a?(ArgumentError),
         "initialize valide que chaque élément est un Étudiant")

# Validation du modele Etudiant (exceptions personnalisees).
erreur_age = capturer { Etudiant.new(id: 9, nom: "Invalide", age: 14, moyenne: 10.0, filiere: "Data") }
verifier(erreur_age.is_a?(ErreurEtudiant) && erreur_age.message.include?("Age"),
         "Etudiant : âge invalide refusé")
erreur_moyenne = capturer { Etudiant.new(id: 10, nom: "Invalide", age: 20, moyenne: 25.0, filiere: "Data") }
verifier(erreur_moyenne.is_a?(ErreurEtudiant) && erreur_moyenne.message.include?("Moyenne"),
         "Etudiant : moyenne invalide refusée")

# ==================================================
# 3. METAPROGRAMMATION : define_method, method_missing, send ET public_send
# ==================================================

puts "\n=== 3. METAPROGRAMMATION : define_method, method_missing, send ET public_send ==="

# --- 3.1 Introspection : instance_variables et instance_variable_get --------
amina = ETUDIANTS[0]
verifier(amina.instance_variables.map(&:to_s).sort == ["@age", "@competences", "@filiere", "@id", "@moyenne", "@nom"],
         "instance_variables : liste des attributs internes")
verifier(amina.instance_variable_get(:@moyenne) == 15.5,
         "instance_variable_get : lecture de @moyenne")
verifier(Etudiant.const_defined?(:SEUIL_ADMISSION) && Etudiant.const_get(:SEUIL_ADMISSION) == 12.0,
         "const_defined? et const_get : constante SEUIL_ADMISSION")

# --- 3.2 Macro de classe avec define_method ---------------------------------
# extend rend les methodes du module disponibles comme methodes de CLASSE.
# attr_suivi genere des lecteurs, des ecrivains et un historique des affectations.
module AttributsSuivis
  def attr_suivi(*noms)
    noms.each do |nom|
      attr_reader nom
      define_method("#{nom}=") do |valeur|
        @historique ||= []
        @historique << [nom, valeur]
        instance_variable_set("@#{nom}", valeur)
      end
    end

    define_method(:historique) do
      (@historique || []).dup
    end
  end
end

class FicheSuivie
  extend AttributsSuivis
  attr_suivi :nom, :moyenne
end

verifier(FicheSuivie.respond_to?(:attr_suivi), "macro de classe : attr_suivi disponible via extend")
verifier(FicheSuivie.instance_methods(false).sort == [:historique, :moyenne, :moyenne=, :nom, :nom=].sort,
         "define_method : méthodes générées sur la classe")

fiche = FicheSuivie.new
fiche.nom = "Amina"
fiche.moyenne = 15.5
fiche.moyenne = 16.0
verifier(fiche.nom == "Amina" && fiche.moyenne == 16.0,
         "define_method : accesseurs générés dynamiquement")
verifier(fiche.historique == [[:nom, "Amina"], [:moyenne, 15.5], [:moyenne, 16.0]],
         "define_method : historique des affectations")
verifier(FicheSuivie.instance_method(:nom=).owner == FicheSuivie,
         "define_method : le writer appartient à la classe")
historique_copie = fiche.historique
historique_copie << [:test, 1]
verifier(fiche.historique.size == 3, "historique : copie défensive")
verifier(fiche.instance_variable_get(:@moyenne) == 16.0,
         "instance_variable_set : valeur stockée dans @moyenne")

# --- 3.3 send et public_send : methodes publiques et privees ----------------
verifier(amina.public_send(:mention) == "Bien", "public_send : appel d'une méthode publique")
verifier(amina.respond_to?(:verifier_donnees!) == false,
         "respond_to? : méthode privée invisible par défaut")
verifier(amina.respond_to?(:verifier_donnees!, true) == true,
         "respond_to? : méthode privée visible avec include_private")
erreur_privee = capturer { amina.public_send(:verifier_donnees!) }
verifier(erreur_privee.is_a?(NoMethodError),
         "public_send refuse d'appeler une méthode privée")
verifier(capturer { amina.send(:verifier_donnees!) }.nil?,
         "send permet d'appeler la méthode privée")

# --- 3.4 method_missing et respond_to_missing? ------------------------------
# RegistreNotes stocke des notes dans un hash et expose chaque cle comme
# une methode dynamique : registre.amina, registre.sofia = 16.2, etc.
class RegistreNotes
  def initialize
    @notes = {}
  end

  def enregistrer(nom, note)
    @notes[nom.to_sym] = note
    self
  end

  def method_missing(nom, *arguments, &bloc)
    cle = nom.to_s
    if cle.end_with?("=") && arguments.size == 1
      @notes[cle.chomp("=").to_sym] = arguments.first
    elsif arguments.empty? && @notes.key?(nom)
      @notes[nom]
    else
      super
    end
  end

  def respond_to_missing?(nom, include_private = false)
    cle = nom.to_s
    @notes.key?(nom) || (cle.end_with?("=") && @notes.key?(cle.chomp("=").to_sym)) || super
  end
end

registre = RegistreNotes.new
registre.enregistrer(:amina, 15.5).enregistrer(:youssef, 13.8)
verifier(registre.amina == 15.5 && registre.youssef == 13.8,
         "method_missing : lecture dynamique des notes")
registre.sofia = 16.2
verifier(registre.sofia == 16.2,
         "method_missing : affectation dynamique d'une note")
verifier(registre.respond_to?(:amina) && registre.respond_to?(:sofia=),
         "respond_to_missing? : méthodes dynamiques reconnues")
verifier(!registre.respond_to?(:inexistant),
         "respond_to_missing? : méthode inconnue rejetée")
verifier(registre.public_send(:amina) == 15.5,
         "public_send : passe par method_missing pour une méthode dynamique")
erreur_inconnue = capturer { registre.inexistant }
verifier(erreur_inconnue.is_a?(NoMethodError),
         "method_missing : super lève NoMethodError pour l'inconnu")
erreur_arguments = capturer { registre.enregistrer(:sans_note) }
verifier(erreur_arguments.is_a?(ArgumentError),
         "enregistrer : argument manquant")

# ==================================================
# 4. EXPRESSIONS REGULIERES
# ==================================================

puts "\n=== 4. EXPRESSIONS REGULIERES ==="

EMAIL_REGEX = /\A(?<utilisateur>[a-z0-9._%+-]+)@(?<domaine>[a-z0-9.-]+\.[a-z]{2,})\z/i
EMAIL_TEXTE_REGEX = /(?<utilisateur>[a-z0-9._%+-]+)@(?<domaine>[a-z0-9.-]+\.[a-z]{2,})/i
CODE_ETUDIANT_REGEX = /\AETUD-\d{3}\z/
NOMBRE_DECIMAL_REGEX = /\d+\.\d+/

# --- 4.1 Validation d'adresses e-mail ---------------------------------------
emails_valides = ["amina@univ.ma", "youssef.bs@example.com", "sofia+ruby@ecole.org"]
emails_invalides = ["amina@", "amina.univ.ma", "a b@univ.ma", "@univ.ma", "sofia@ecole"]
puts "E-mails valides : #{emails_valides.join(', ')}"
verifier(emails_valides.all? { |email| EMAIL_REGEX.match?(email) },
         "regex : adresses e-mail valides acceptées")
verifier(emails_invalides.none? { |email| EMAIL_REGEX.match?(email) },
         "regex : adresses e-mail invalides rejetées")

# --- 4.2 Captures nommees ---------------------------------------------------
correspondance = EMAIL_REGEX.match("amina.benali@univ.ma")
puts "Email analysé : #{correspondance[:utilisateur]} @ #{correspondance[:domaine]}"
verifier(!correspondance.nil? && correspondance[:utilisateur] == "amina.benali" && correspondance[:domaine] == "univ.ma",
         "regex : captures nommées utilisateur et domaine")
verifier(correspondance.names.sort == ["domaine", "utilisateur"],
         "regex : noms des groupes nommés")
verifier(correspondance.named_captures == { "utilisateur" => "amina.benali", "domaine" => "univ.ma" },
         "regex : named_captures retourne un hash")
verifier(EMAIL_REGEX.match("sofia@univ.ma")[:utilisateur] == "sofia",
         "regex : nouvelle correspondance indépendante")

# --- 4.3 scan : extraire toutes les occurrences -----------------------------
texte_notes = "Notes : 15.5, 13.8 et 16.2 ; moyenne 15.17."
notes_texte = texte_notes.scan(NOMBRE_DECIMAL_REGEX).map(&:to_f)
puts "Nombres extraits : #{notes_texte.join(', ')}"
verifier(notes_texte == [15.5, 13.8, 16.2, 15.17],
         "scan : extraction des nombres décimaux")
verifier(proche?(notes_texte.sum, 60.67),
         "scan : somme des nombres extraits")

dates = "2026-09-01, 2026-12-31 et 2027-01-01".scan(/(\d{4})-(\d{2})-(\d{2})/)
verifier(dates.size == 3 && dates.first == ["2026", "09", "01"] && dates.last == ["2027", "01", "01"],
         "scan : groupes capturés pour des dates ISO")

# --- 4.4 Validation de codes etudiant ---------------------------------------
codes_valides = ["ETUD-001", "ETUD-042", "ETUD-999"]
codes_invalides = ["ETUD-01", "ETUD-0001", "etud-001", "ETU-001"]
verifier(codes_valides.all? { |code| CODE_ETUDIANT_REGEX.match?(code) },
         "regex : codes étudiants valides")
verifier(codes_invalides.none? { |code| CODE_ETUDIANT_REGEX.match?(code) },
         "regex : codes étudiants invalides rejetés")

# --- 4.5 gsub, sub et normalisation -----------------------------------------
nom_sale = "  Amina    Benali  "
nom_propre = nom_sale.gsub(/\s+/, " ").strip
verifier(nom_propre == "Amina Benali",
         "gsub + strip : normalisation des espaces")

annuaire = "Amina <amina@univ.ma>, Sofia <sofia@univ.ma>, Youssef <youssef@example.com>"
anonymise = annuaire.gsub(EMAIL_TEXTE_REGEX) { "[email]" }
remplacements = annuaire.scan(EMAIL_TEXTE_REGEX).size
verifier(remplacements == 3 && anonymise == "Amina <[email]>, Sofia <[email]>, Youssef <[email]>",
         "gsub avec bloc : anonymisation des adresses e-mail")
domaines = annuaire.scan(EMAIL_TEXTE_REGEX).map(&:last).uniq.sort
verifier(domaines == ["example.com", "univ.ma"],
         "scan : domaines distincts extraits")

competences_brutes = "Python; SQL, Git ;Excel"
competences_propres = competences_brutes.split(/\s*[,;]\s*/)
verifier(competences_propres == ["Python", "SQL", "Git", "Excel"],
         "split avec regex : séparateurs virgule et point-virgule")

phrase = "ruby ruby RUBY"
verifier(phrase.sub(/ruby/i, "Ruby") == "Ruby ruby RUBY" && phrase.gsub(/ruby/i, "Ruby") == "Ruby Ruby Ruby",
         "sub et gsub : première occurrence ou toutes les occurrences")

# ==================================================
# 5. ENTREES/SORTIES : JSON, CSV ET DOSSIER TEMPORAIRE
# ==================================================

puts "\n=== 5. ENTREES/SORTIES : JSON, CSV ET DOSSIER TEMPORAIRE ==="

# Exporte une liste d'etudiants au format CSV (en-tetes + competences separees par ;).
def exporter_csv(etudiants, chemin)
  contenu = CSV.generate(write_headers: true, headers: %w[id nom age moyenne filiere competences]) do |csv|
    etudiants.each do |etudiant|
      csv << [etudiant.id, etudiant.nom, etudiant.age, etudiant.moyenne,
              etudiant.filiere, etudiant.competences.join(";")]
    end
  end
  File.write(chemin, contenu, encoding: "UTF-8")
end

def etudiant_depuis_ligne_csv(ligne)
  Etudiant.new(
    id: ligne["id"].to_i,
    nom: ligne["nom"],
    age: ligne["age"].to_i,
    moyenne: ligne["moyenne"].to_f,
    filiere: ligne["filiere"],
    competences: ligne["competences"].to_s.split(";").reject(&:empty?)
  )
end

def importer_csv(chemin)
  lignes = CSV.parse(File.read(chemin, encoding: "UTF-8"), headers: true)
  Promotion.new(lignes.map { |ligne| etudiant_depuis_ligne_csv(ligne) })
end

def exporter_json(etudiants, chemin)
  File.write(chemin, JSON.pretty_generate(etudiants.map(&:to_h)), encoding: "UTF-8")
end

def importer_json(chemin)
  donnees = JSON.parse(File.read(chemin, encoding: "UTF-8"))
  Promotion.new(donnees.map do |ligne|
    Etudiant.new(
      id: ligne["id"],
      nom: ligne["nom"],
      age: ligne["age"],
      moyenne: ligne["moyenne"],
      filiere: ligne["filiere"],
      competences: ligne["competences"]
    )
  end)
end

dossier_temporaire = nil
fichier_csv = nil
fichier_json = nil

Dir.mktmpdir("ruby50-day7-") do |dossier|
  dossier_temporaire = dossier
  fichier_csv = File.join(dossier, "etudiants.csv")
  fichier_json = File.join(dossier, "etudiants.json")

  exporter_csv(ETUDIANTS, fichier_csv)
  exporter_json(ETUDIANTS, fichier_json)

  verifier(File.exist?(fichier_csv) && File.size(fichier_csv).positive?,
           "CSV : fichier créé dans le dossier temporaire")
  verifier(File.exist?(fichier_json) && File.size(fichier_json).positive?,
           "JSON : fichier créé dans le dossier temporaire")
  dossier_hors_depot = !File.expand_path(dossier).start_with?(File.expand_path(__dir__))
  verifier(dossier_hors_depot, "dossier temporaire situé hors du dépôt")

  # Lecture et verification du CSV
  lignes_csv = CSV.parse(File.read(fichier_csv, encoding: "UTF-8"), headers: true)
  verifier(lignes_csv.headers == %w[id nom age moyenne filiere competences],
           "CSV : en-têtes conformes")
  verifier(lignes_csv.size == 5, "CSV : 5 lignes étudiants")
  verifier(lignes_csv[0]["nom"] == "Amina" && lignes_csv[0]["moyenne"] == "15.5",
           "CSV : valeurs de la première ligne")
  verifier(lignes_csv[0]["competences"] == "Python;SQL;Git",
           "CSV : compétences séparées par des points-virgules")
  verifier(lignes_csv[2]["filiere"] == "Informatique",
           "CSV : lecture par en-tête de colonne")

  # Lecture et verification du JSON
  donnees_json = JSON.parse(File.read(fichier_json, encoding: "UTF-8"))
  verifier(donnees_json.is_a?(Array) && donnees_json.size == 5,
           "JSON : tableau de 5 étudiants")
  verifier(donnees_json[0]["nom"] == "Amina" && donnees_json[0]["moyenne"] == 15.5,
           "JSON : types conservés pour Amina")
  verifier(donnees_json[2]["competences"] == ["JavaScript", "Git", "SQL"],
           "JSON : tableau de compétences conservé")
  verifier(donnees_json.last["filiere"] == "Mathematiques",
           "JSON : dernière étudiante Nadia")

  # Accents UTF-8 conserves dans un aller-retour JSON
  rapport_unicode = { "message" => "Réussi", "etudiants" => donnees_json }
  fichier_unicode = File.join(dossier, "unicode.json")
  File.write(fichier_unicode, JSON.pretty_generate(rapport_unicode), encoding: "UTF-8")
  relu_unicode = JSON.parse(File.read(fichier_unicode, encoding: "UTF-8"))
  verifier(relu_unicode["message"] == "Réussi",
           "JSON : accents UTF-8 conservés au aller-retour")

  # Reimport via les fonctions de lecture
  promotion_csv = importer_csv(fichier_csv)
  promotion_json = importer_json(fichier_json)
  verifier(promotion_csv.size == 5 && promotion_csv.map(&:nom) == ETUDIANTS.map(&:nom),
           "CSV : réimport complet via Promotion")
  verifier(promotion_json.size == 5 && promotion_json.map(&:nom) == ETUDIANTS.map(&:nom),
           "JSON : réimport complet via Promotion")
  verifier(promotion_json.first.competences == ["Python", "SQL", "Git"],
           "JSON : compétences restaurées après réimport")

  # Gestion des erreurs d'E/S
  erreur_absent = capturer { File.read(File.join(dossier, "absent.txt"), encoding: "UTF-8") }
  verifier(erreur_absent.is_a?(Errno::ENOENT),
           "E/S : lecture d'un fichier absent lève Errno::ENOENT")
  erreur_json = capturer { JSON.parse("{invalide") }
  verifier(erreur_json.is_a?(JSON::ParserError),
           "JSON : contenu invalide lève JSON::ParserError")
end

verifier(dossier_temporaire && !Dir.exist?(dossier_temporaire),
         "nettoyage : dossier temporaire supprimé")
verifier(!File.exist?(fichier_csv) && !File.exist?(fichier_json),
         "nettoyage : fichiers CSV et JSON supprimés")

# ==================================================
# 6. MINI-PROJET : RAPPORT DE PROMOTION ET PERSISTANCE
# ==================================================

puts "\n=== 6. MINI-PROJET : RAPPORT DE PROMOTION ET PERSISTANCE ==="

# Construit un rapport entierement serialisable en JSON (cles texte).
def construire_rapport(promotion)
  classement = promotion.classement
  admis = classement.select(&:admis?)
  non_admis = classement.reject(&:admis?)
  par_filiere = promotion.group_by(&:filiere)

  {
    "nombre_etudiants" => promotion.size,
    "moyenne_generale" => promotion.moyenne_generale,
    "taux_admission" => promotion.size.zero? ? 0.0 : (admis.size * 100.0 / promotion.size).round(1),
    "meilleur" => classement.first&.nom || "aucun",
    "admis" => admis.map(&:nom),
    "non_admis" => non_admis.map(&:nom),
    "filieres" => promotion.filieres,
    "repartition_mentions" => promotion.map(&:mention).tally.sort.to_h,
    "moyenne_par_filiere" => par_filiere.transform_values { |groupe| (groupe.sum(&:moyenne) / groupe.size).round(2) },
    "meilleur_par_filiere" => par_filiere.transform_values { |groupe| groupe.max_by(&:moyenne).nom },
    "etudiants" => classement.map { |etudiant| etudiant.to_h.transform_keys(&:to_s) }
  }
end

promotion = Promotion.new(ETUDIANTS)
rapport = construire_rapport(promotion)

puts "Promotion : #{promotion}"
puts "Classement :"
promotion.classement.each_with_index do |etudiant, index|
  puts "  #{index + 1}. #{etudiant.nom} - #{fmt(etudiant.moyenne)}/20 - #{etudiant.mention}"
end
puts "Rapport JSON :"
puts JSON.pretty_generate(rapport)

verifier(rapport["nombre_etudiants"] == 5, "mini-projet : 5 étudiants")
verifier(proche?(rapport["moyenne_generale"], 14.32), "mini-projet : moyenne générale 14.32")
verifier(proche?(rapport["taux_admission"], 80.0), "mini-projet : taux d'admission 80 %")
verifier(rapport["meilleur"] == "Sofia", "mini-projet : meilleure étudiante Sofia")
verifier(rapport["admis"] == ["Sofia", "Amina", "Nadia", "Youssef"],
         "mini-projet : admis triés par mérite")
verifier(rapport["non_admis"] == ["Amine"], "mini-projet : non admis")
verifier(rapport["filieres"] == ["Data", "Informatique", "Mathematiques"],
         "mini-projet : filières triées")
verifier(rapport["repartition_mentions"] == { "Assez bien" => 1, "Bien" => 3, "Insuffisant" => 1 },
         "mini-projet : répartition des mentions")

moyennes_filieres = rapport["moyenne_par_filiere"]
verifier(moyennes_filieres.keys == ["Informatique", "Data", "Mathematiques"] &&
         proche?(moyennes_filieres["Informatique"], 15.85) &&
         proche?(moyennes_filieres["Data"], 12.6) &&
         proche?(moyennes_filieres["Mathematiques"], 14.7),
         "mini-projet : moyenne par filière")
verifier(rapport["meilleur_par_filiere"] == { "Informatique" => "Sofia", "Data" => "Youssef", "Mathematiques" => "Nadia" },
         "mini-projet : meilleur par filière")
verifier(rapport["etudiants"].map { |etudiant| etudiant["nom"] } == ["Sofia", "Amina", "Nadia", "Youssef", "Amine"],
         "mini-projet : étudiants triés dans le rapport")
verifier(rapport["etudiants"].first.keys == %w[id nom age moyenne filiere competences],
         "mini-projet : clés de chaque étudiant")
verifier(JSON.parse(JSON.generate(rapport)) == rapport,
         "mini-projet : rapport sérialisable sans perte")

# Rapport vide : aucune exception, valeurs neutres
rapport_vide = construire_rapport(Promotion.new)
verifier(rapport_vide["nombre_etudiants"].zero? && rapport_vide["moyenne_generale"] == 0.0 && rapport_vide["taux_admission"] == 0.0,
         "mini-projet : rapport vide sans erreur (effectifs et moyennes)")
verifier(rapport_vide["meilleur"] == "aucun" && rapport_vide["admis"] == [] && rapport_vide["non_admis"] == [] && rapport_vide["etudiants"] == [],
         "mini-projet : rapport vide (listes et meilleur)")
verifier(rapport_vide["filieres"] == [] && rapport_vide["repartition_mentions"] == {} &&
         rapport_vide["moyenne_par_filiere"] == {} && rapport_vide["meilleur_par_filiere"] == {},
         "mini-projet : rapport vide (groupements)")

# Persistance complete dans un dossier temporaire, puis relecture et nettoyage.
dossier_projet = nil
fichiers_projet = {}

Dir.mktmpdir("ruby50-day7-projet-") do |dossier|
  dossier_projet = dossier
  csv_projet = File.join(dossier, "promotion.csv")
  json_projet = File.join(dossier, "promotion.json")
  rapport_projet = File.join(dossier, "rapport.json")
  fichiers_projet = { csv: csv_projet, json: json_projet, rapport: rapport_projet }

  exporter_csv(promotion.classement, csv_projet)
  exporter_json(promotion.classement, json_projet)
  File.write(rapport_projet, JSON.pretty_generate(rapport), encoding: "UTF-8")

  verifier([csv_projet, json_projet, rapport_projet].all? { |chemin| File.exist?(chemin) },
           "mini-projet : export CSV, JSON et rapport créés")
  verifier(File.read(csv_projet, encoding: "UTF-8").include?("Informatique") &&
           File.read(json_projet, encoding: "UTF-8").include?("Nadia"),
           "mini-projet : contenus exportés non vides")

  csv_relu = CSV.parse(File.read(csv_projet, encoding: "UTF-8"), headers: true)
  verifier(csv_relu.headers == %w[id nom age moyenne filiere competences] && csv_relu.size == 5,
           "mini-projet : CSV exporté avec en-têtes et 5 lignes")
  verifier(csv_relu[0]["nom"] == "Sofia" && csv_relu[4]["nom"] == "Amine",
           "mini-projet : CSV trié par classement")
  verifier(csv_relu[0]["competences"] == "JavaScript;Git;SQL",
           "mini-projet : compétences de Sofia dans le CSV")

  json_relu = JSON.parse(File.read(json_projet, encoding: "UTF-8"))
  verifier(json_relu.is_a?(Array) && json_relu.size == 5 && json_relu[0]["nom"] == "Sofia",
           "mini-projet : JSON étudiant trié par classement")
  verifier(json_relu[4]["moyenne"] == 11.4 && json_relu[4]["competences"] == ["Excel", "SQL"],
           "mini-projet : valeurs JSON de la dernière ligne")

  rapport_relu = JSON.parse(File.read(rapport_projet, encoding: "UTF-8"))
  verifier(rapport_relu == rapport,
           "mini-projet : rapport JSON relu identique au rapport en mémoire")
  texte_rapport = File.read(rapport_projet, encoding: "UTF-8")
  verifier(texte_rapport.start_with?("{") && texte_rapport.strip.end_with?("}") &&
           texte_rapport.include?('"meilleur": "Sofia"'),
           "mini-projet : rapport JSON lisible et bien formé")
  verifier(rapport_relu["repartition_mentions"] == { "Assez bien" => 1, "Bien" => 3, "Insuffisant" => 1 },
           "mini-projet : mentions relues depuis le JSON")

  promotion_csv = importer_csv(csv_projet)
  promotion_json = importer_json(json_projet)
  classement_attendu = ["Sofia", "Amina", "Nadia", "Youssef", "Amine"]
  verifier(promotion_csv.size == 5 && proche?(promotion_csv.moyenne_generale, 14.32) &&
           promotion_csv.classement.map(&:nom) == classement_attendu,
           "mini-projet : réimport CSV fidèle (promotion et classement)")
  verifier(promotion_json.size == 5 && promotion_json.classement.map(&:nom) == classement_attendu,
           "mini-projet : réimport JSON fidèle (promotion et classement)")
  verifier(promotion_csv.to_a.map(&:to_h) == promotion.classement.map(&:to_h),
           "mini-projet : CSV relu égal aux étudiants de départ")
  verifier(promotion_json.to_a.map(&:to_h) == promotion.classement.map(&:to_h),
           "mini-projet : JSON relu égal aux étudiants de départ")
  verifier(construire_rapport(promotion_csv) == rapport && construire_rapport(promotion_json) == rapport,
           "mini-projet : rapport reconstruit identique après réimport CSV et JSON")
end

verifier(dossier_projet && !Dir.exist?(dossier_projet),
         "mini-projet : dossier temporaire supprimé")
verifier(fichiers_projet.values.none? { |chemin| File.exist?(chemin) },
         "mini-projet : fichiers exportés supprimés avec le dossier")

# ==================================================
# RESUME
# ==================================================

puts "\n=== RESUME ==="
puts "Tests reussis : #{TESTS[:reussis]} / #{TESTS[:total]}"
raise "Tous les tests doivent reussir." unless TESTS[:reussis] == TESTS[:total]

puts "\n============================================================"
puts "EXERCICE DAY 7 TERMINE AVEC SUCCES !"
puts "============================================================"
