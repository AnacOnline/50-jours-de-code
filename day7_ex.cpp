// ============================================================
// DAY 7 - C++ MODERNE : RAII, SMART POINTERS, TEMPLATES, STL, REGEX ET FICHIERS
// ============================================================
// Au programme :
// 1. POO moderne : encapsulation, heritage, polymorphisme, exceptions
// 2. RAII, unique_ptr, shared_ptr, weak_ptr et deleter personnalise
// 3. Templates, std::optional et std::variant
// 4. Algorithmes STL et lambdas
// 5. Conteneurs associatifs : map, set et unordered_map
// 6. Expressions regulieres : validation, extraction et remplacement
// 7. Fichiers, E/S JSON/CSV et mini-projet dans un dossier temporaire
//
// Fil rouge : Amina, Youssef, Sofia et Amine (donnees historiques de la branche cpp).
// Programme autonome, deterministe, sans dependance externe ni fichier genere dans le depot.

#include <algorithm>
#include <cctype>
#include <cmath>
#include <filesystem>
#include <fstream>
#include <functional>
#include <iomanip>
#include <iostream>
#include <iterator>
#include <limits>
#include <map>
#include <memory>
#include <numeric>
#include <optional>
#include <regex>
#include <set>
#include <sstream>
#include <stdexcept>
#include <system_error>
#include <string>
#include <type_traits>
#include <unordered_map>
#include <utility>
#include <variant>
#include <vector>

using namespace std;
namespace fs = std::filesystem;

// ============================================================
// OUTILS DE TEST
// ============================================================

int testsReussis = 0;
int testsTotal = 0;

double arrondir2(double valeur) {
    return round(valeur * 100.0) / 100.0;
}

string fmt(double valeur) {
    ostringstream flux;
    flux << fixed << setprecision(2) << valeur;
    return flux.str();
}

bool proche(double a, double b, double tolerance = 1e-9) {
    return fabs(a - b) < tolerance;
}

void verifier(bool condition, const string& description) {
    ++testsTotal;
    if (!condition) {
        throw runtime_error("Echec du test : " + description);
    }
    ++testsReussis;
    cout << "  [OK] " << description << "\n";
}

template <typename Exception, typename Action>
bool leve(Action action) {
    try {
        action();
    } catch (const Exception&) {
        return true;
    } catch (...) {
        return false;
    }
    return false;
}

void afficherSection(const string& titre) {
    cout << "\n=== " << titre << " ===\n";
}

// ============================================================
// EXCEPTIONS PERSONNALISEES
// ============================================================

class ErreurEtudiant : public runtime_error {
public:
    using runtime_error::runtime_error;
};

class AgeInvalide : public ErreurEtudiant {
public:
    using ErreurEtudiant::ErreurEtudiant;
};

class MoyenneInvalide : public ErreurEtudiant {
public:
    using ErreurEtudiant::ErreurEtudiant;
};

class MontantBourseInvalide : public ErreurEtudiant {
public:
    using ErreurEtudiant::ErreurEtudiant;
};

class ErreurFichier : public runtime_error {
public:
    using runtime_error::runtime_error;
};

class ErreurFormat : public runtime_error {
public:
    using runtime_error::runtime_error;
};

// ============================================================
// CLASSE ETUDIANT
// ============================================================

class Etudiant {
public:
    static constexpr double SEUIL_ADMISSION = 12.0;

    Etudiant(int id, string nom, int age, double moyenne,
             string filiere = "Non definie", vector<string> competences = {})
        : id_(id),
          nom_(move(nom)),
          age_(age),
          moyenne_(moyenne),
          filiere_(move(filiere)),
          competences_(move(competences)) {
        valider();
    }

    virtual ~Etudiant() = default;

    int id() const { return id_; }
    const string& nom() const { return nom_; }
    int age() const { return age_; }
    double moyenne() const { return moyenne_; }
    const string& filiere() const { return filiere_; }
    const vector<string>& competences() const { return competences_; }

    void age(int nouvelAge) {
        verifierAge(nouvelAge);
        age_ = nouvelAge;
    }

    void moyenne(double nouvelleMoyenne) {
        verifierMoyenne(nouvelleMoyenne);
        moyenne_ = nouvelleMoyenne;
    }

    bool admis() const {
        return moyenne_ >= SEUIL_ADMISSION;
    }

    string mention() const {
        if (moyenne_ >= 14.0) {
            return "Bien";
        }
        if (moyenne_ >= 12.0) {
            return "Assez bien";
        }
        return "Insuffisant";
    }

    virtual string statut() const {
        return admis() ? "Admis" : "Non admis";
    }

    virtual string type() const {
        return "Etudiant";
    }

    virtual string afficher() const {
        return nom_ + " (" + to_string(age_) + " ans, " + filiere_
            + ") - moyenne : " + fmt(moyenne_) + "/20";
    }

    string resume() const {
        return nom_ + " - " + statut();
    }

private:
    int id_;
    string nom_;
    int age_;
    double moyenne_;
    string filiere_;
    vector<string> competences_;

    static bool estBlanc(const string& texte) {
        return texte.find_first_not_of(" \t\r\n") == string::npos;
    }

    static void verifierAge(int age) {
        if (age < 15 || age > 99) {
            throw AgeInvalide("Age invalide : entier entre 15 et 99 attendu");
        }
    }

    static void verifierMoyenne(double moyenne) {
        if (!isfinite(moyenne) || moyenne < 0.0 || moyenne > 20.0) {
            throw MoyenneInvalide("Moyenne invalide : nombre entre 0 et 20 attendu");
        }
    }

    void valider() const {
        if (id_ <= 0) {
            throw ErreurEtudiant("Identifiant invalide : entier strictement positif attendu");
        }
        if (estBlanc(nom_)) {
            throw ErreurEtudiant("Nom invalide : texte non vide attendu");
        }
        verifierAge(age_);
        verifierMoyenne(moyenne_);
        if (estBlanc(filiere_)) {
            throw ErreurEtudiant("Filiere invalide : texte non vide attendu");
        }
        for (const string& competence : competences_) {
            if (estBlanc(competence)) {
                throw ErreurEtudiant("Competence invalide : texte non vide attendu");
            }
        }
    }
};

// ============================================================
// CLASSE ETUDIANT BOURSIER
// ============================================================

class EtudiantBoursier : public Etudiant {
public:
    EtudiantBoursier(int id, string nom, int age, double moyenne, double montantBourse,
                     string filiere = "Non definie", vector<string> competences = {})
        : Etudiant(id, move(nom), age, moyenne, move(filiere), move(competences)),
          montantBourse_(montantBourse) {
        verifierMontant(montantBourse_);
    }

    double montantBourse() const {
        return montantBourse_;
    }

    void montantBourse(double montant) {
        verifierMontant(montant);
        montantBourse_ = montant;
    }

    string statut() const override {
        return Etudiant::statut() + " (boursier)";
    }

    string type() const override {
        return "EtudiantBoursier";
    }

    string afficher() const override {
        return Etudiant::afficher() + " | bourse : " + fmt(montantBourse_) + " EUR";
    }

private:
    double montantBourse_;

    static void verifierMontant(double montant) {
        if (!isfinite(montant) || montant < 0.0) {
            throw MontantBourseInvalide("Montant de bourse invalide : nombre positif ou nul attendu");
        }
    }
};

// ============================================================
// DONNEES DE DEPART
// ============================================================

vector<unique_ptr<Etudiant>> creerPromotion() {
    vector<unique_ptr<Etudiant>> liste;
    liste.push_back(make_unique<Etudiant>(
        1, "Amina", 20, 15.5, "Informatique",
        vector<string>{"Python", "SQL", "Git"}
    ));
    liste.push_back(make_unique<EtudiantBoursier>(
        2, "Youssef", 22, 13.8, 1500.0, "Data",
        vector<string>{"Python", "Excel"}
    ));
    liste.push_back(make_unique<Etudiant>(
        3, "Sofia", 21, 16.2, "Informatique",
        vector<string>{"C++", "Git", "SQL"}
    ));
    liste.push_back(make_unique<EtudiantBoursier>(
        4, "Amine", 23, 11.4, 900.0, "Data",
        vector<string>{"Excel", "SQL"}
    ));
    return liste;
}

vector<unique_ptr<Etudiant>> promotion = creerPromotion();
Etudiant& amina = *promotion[0];
EtudiantBoursier& youssef = static_cast<EtudiantBoursier&>(*promotion[1]);
Etudiant& sofia = *promotion[2];
EtudiantBoursier& amine = static_cast<EtudiantBoursier&>(*promotion[3]);

vector<const Etudiant*> pointeursPromotion() {
    vector<const Etudiant*> resultat;
    resultat.reserve(promotion.size());
    for (const unique_ptr<Etudiant>& etudiant : promotion) {
        resultat.push_back(etudiant.get());
    }
    return resultat;
}

// ============================================================
// 1. POO MODERNE : CLASSES, HERITAGE, POLYMORPHISME ET EXCEPTIONS
// ============================================================

void testerSection1() {
afficherSection("1. POO MODERNE : CLASSES, HERITAGE, POLYMORPHISME ET EXCEPTIONS");

cout << "Objets crees : " << promotion.size() << "\n";
for (const unique_ptr<Etudiant>& etudiant : promotion) {
    cout << "  " << etudiant->afficher() << "\n";
}

verifier(promotion.size() == 4, "promotion : 4 objets crees");
verifier(amina.id() == 1 && amina.nom() == "Amina" && amina.age() == 20 &&
    proche(amina.moyenne(), 15.5) && amina.filiere() == "Informatique",
    "getters : attributs d'Amina");
verifier(amina.competences().size() == 3 && amina.competences()[0] == "Python" &&
    amina.competences()[2] == "Git",
    "getters : competences d'Amina");
verifier(amina.afficher() == "Amina (20 ans, Informatique) - moyenne : 15.50/20",
    "afficher() : texte formate");
verifier(amina.admis() && youssef.admis() && sofia.admis() && !amine.admis(),
    "admis() : seuil d'admission a 12");
verifier(amina.mention() == "Bien" && sofia.mention() == "Bien" &&
    youssef.mention() == "Assez bien" && amine.mention() == "Insuffisant",
    "mention() : Bien, Assez bien, Insuffisant");
verifier(amina.statut() == "Admis" && youssef.statut() == "Admis (boursier)" &&
    amine.statut() == "Non admis (boursier)",
    "statut() : polymorphisme avec les boursiers");
verifier(proche(Etudiant::SEUIL_ADMISSION, 12.0),
    "constante statique SEUIL_ADMISSION = 12.0");
verifier(amina.type() == "Etudiant" && youssef.type() == "EtudiantBoursier",
    "type() virtuelle : Etudiant et EtudiantBoursier");

amina.age(21);
amina.moyenne(16.0);
bool settersValides = amina.age() == 21 && proche(amina.moyenne(), 16.0);
amina.age(20);
amina.moyenne(15.5);
verifier(settersValides, "setters valides : age et moyenne mis a jour");

verifier(leve<AgeInvalide>([&] { amina.age(12); }) && amina.age() == 20,
    "setter age refuse 12 et preserve l'etat");
verifier(leve<MoyenneInvalide>([&] { amina.moyenne(25.0); }) &&
    proche(amina.moyenne(), 15.5),
    "setter moyenne refuse 25 et preserve l'etat");

verifier(leve<AgeInvalide>([] {
    Etudiant test(9, "Test", 14, 10.0, "A", {});
}),
    "constructeur : AgeInvalide sous 15 ans");
verifier(leve<ErreurEtudiant>([] {
    Etudiant test(9, "Test", 14, 10.0, "A", {});
}),
    "AgeInvalide herite de ErreurEtudiant");
verifier(leve<MoyenneInvalide>([] {
    Etudiant test(9, "Test", 20, 25.0, "A", {});
}),
    "constructeur : MoyenneInvalide au-dessus de 20");
verifier(leve<MoyenneInvalide>([] {
    Etudiant test(9, "Test", 20, numeric_limits<double>::quiet_NaN(), "A", {});
}),
    "constructeur : moyenne NaN refusee");
verifier(leve<ErreurEtudiant>([] {
    Etudiant test(9, "   ", 20, 10.0, "A", {});
}),
    "constructeur : nom vide refuse");
verifier(leve<ErreurEtudiant>([] {
    Etudiant test(9, "Test", 20, 10.0, "   ", {});
}),
    "constructeur : filiere vide refusee");
verifier(leve<ErreurEtudiant>([] {
    Etudiant test(9, "Test", 20, 10.0, "A", vector<string>{"SQL", "  "});
}),
    "constructeur : competence vide refusee");
verifier(leve<ErreurEtudiant>([] {
    Etudiant test(0, "Test", 20, 10.0, "A", {});
}),
    "constructeur : identifiant nul refuse");

verifier(youssef.montantBourse() == 1500.0 && youssef.nom() == "Youssef" &&
    youssef.id() == 2,
    "EtudiantBoursier : attributs herites et montant");
verifier(youssef.afficher() ==
    "Youssef (22 ans, Data) - moyenne : 13.80/20 | bourse : 1500.00 EUR",
    "afficher() : super + specificite boursier");
verifier(youssef.resume() == "Youssef - Admis (boursier)" &&
    amina.resume() == "Amina - Admis",
    "resume() : statut polymorphe");

const Etudiant& youssefBase = youssef;
verifier(youssefBase.afficher().find("bourse : 1500.00 EUR") != string::npos &&
    youssefBase.type() == "EtudiantBoursier" &&
    dynamic_cast<const EtudiantBoursier*>(&amina) == nullptr,
    "polymorphisme : appel via reference de base");

verifier(leve<MontantBourseInvalide>([] {
    EtudiantBoursier test(8, "Test", 20, 14.0, -50.0, "A", {});
}),
    "bourse negative : MontantBourseInvalide");
verifier(leve<ErreurEtudiant>([] {
    EtudiantBoursier test(8, "Test", 20, 14.0, -50.0, "A", {});
}),
    "MontantBourseInvalide herite de ErreurEtudiant");
verifier(leve<MontantBourseInvalide>([&] { youssef.montantBourse(-1.0); }) &&
    youssef.montantBourse() == 1500.0,
    "setter montantBourse refuse une valeur negative et preserve l'etat");
youssef.montantBourse(1600.0);
verifier(youssef.montantBourse() == 1600.0,
    "setter montantBourse accepte une valeur valide");
youssef.montantBourse(1500.0);
verifier(leve<AgeInvalide>([] {
    EtudiantBoursier test(8, "Test", 12, 14.0, 500.0, "A", {});
}),
    "validation du parent appliquee au constructeur boursier");
}

// ============================================================
// 2. RAII, UNIQUE_PTR, SHARED_PTR, WEAK_PTR ET DELEGUE PERSONNALISE
// ============================================================

void testerSection2() {
afficherSection("2. RAII, UNIQUE_PTR, SHARED_PTR, WEAK_PTR ET DELEGUE PERSONNALISE");

{
    auto uniqueKarim = make_unique<Etudiant>(
        10, "Karim", 18, 12.5, "Data", vector<string>{"SQL"}
    );
    verifier(uniqueKarim != nullptr && uniqueKarim->nom() == "Karim" &&
        uniqueKarim->admis() && uniqueKarim->mention() == "Assez bien",
        "unique_ptr : objet cree par make_unique");

    auto deplace = move(uniqueKarim);
    verifier(uniqueKarim == nullptr && deplace != nullptr &&
        deplace->nom() == "Karim" && deplace->filiere() == "Data",
        "unique_ptr : transfert de propriete par move");
}

int ressourcesLiberees = 0;
{
    unique_ptr<int, function<void(int*)>> ressource(
        new int(42),
        [&ressourcesLiberees](int* pointeur) {
            ++ressourcesLiberees;
            delete pointeur;
        }
    );
    verifier(ressource != nullptr && *ressource == 42,
        "unique_ptr : deleter personnalise et valeur");
}
verifier(ressourcesLiberees == 1,
    "RAII : deleter appele automatiquement a la destruction");

shared_ptr<Etudiant> partage1 = make_shared<Etudiant>(
    11, "Nadia", 19, 14.7, "Mathematiques", vector<string>{"Python"}
);
weak_ptr<Etudiant> observation = partage1;
verifier(partage1.use_count() == 1 && !observation.expired() &&
    partage1->nom() == "Nadia",
    "shared_ptr : creation et weak_ptr non expire");
{
    shared_ptr<Etudiant> partage2 = partage1;
    verifier(partage1.use_count() == 2 && partage2->nom() == "Nadia",
        "shared_ptr : compteur de references a 2");

    shared_ptr<Etudiant> verrou = observation.lock();
    verifier(verrou != nullptr && verrou.get() == partage1.get() &&
        proche(verrou->moyenne(), 14.7),
        "weak_ptr : lock() retrouve l'objet partage");
}
verifier(partage1.use_count() == 1 && !observation.expired(),
    "shared_ptr : compteur revenu a 1 apres destruction du clone");
partage1.reset();
verifier(partage1 == nullptr && observation.expired() && observation.lock() == nullptr,
    "weak_ptr : expiration apres reset du dernier shared_ptr");
}

// ============================================================
// 3. TEMPLATES, STD::OPTIONAL ET STD::VARIANT
// ============================================================

template <typename T>
T maximumDe(const vector<T>& valeurs) {
    if (valeurs.empty()) {
        throw invalid_argument("maximumDe : liste vide");
    }
    return *max_element(valeurs.begin(), valeurs.end());
}

template <typename T>
T sommeGenerique(const vector<T>& valeurs) {
    return accumulate(valeurs.begin(), valeurs.end(), T{});
}

template <typename T>
string joindre(const vector<T>& valeurs, const string& separateur) {
    ostringstream flux;
    for (size_t i = 0; i < valeurs.size(); ++i) {
        if (i > 0) {
            flux << separateur;
        }
        flux << valeurs[i];
    }
    return flux.str();
}

template <typename T, typename Predicat>
vector<T> filtrer(const vector<T>& valeurs, Predicat predicat) {
    vector<T> resultat;
    copy_if(valeurs.begin(), valeurs.end(), back_inserter(resultat), predicat);
    return resultat;
}

template <typename T, typename U, typename Transformation>
vector<U> mapper(const vector<T>& valeurs, Transformation transformation) {
    vector<U> resultat;
    resultat.reserve(valeurs.size());
    transform(valeurs.begin(), valeurs.end(), back_inserter(resultat), transformation);
    return resultat;
}

optional<double> convertirEnDouble(const string& texte) {
    if (texte.empty()) {
        return nullopt;
    }
    try {
        size_t position = 0;
        double valeur = stod(texte, &position);
        if (position != texte.size()) {
            return nullopt;
        }
        return valeur;
    } catch (const invalid_argument&) {
        return nullopt;
    } catch (const out_of_range&) {
        return nullopt;
    }
}

using Valeur = variant<int, double, string>;

Valeur interpreterValeur(const string& texte) {
    if (!texte.empty()) {
        size_t position = 0;
        try {
            int entier = stoi(texte, &position);
            if (position == texte.size()) {
                return entier;
            }
        } catch (const invalid_argument&) {
        } catch (const out_of_range&) {
        }

        position = 0;
        try {
            double reel = stod(texte, &position);
            if (position == texte.size()) {
                return reel;
            }
        } catch (const invalid_argument&) {
        } catch (const out_of_range&) {
        }
    }
    return texte;
}

string decrireValeur(const Valeur& valeur) {
    return visit([](const auto& contenu) -> string {
        using T = decay_t<decltype(contenu)>;
        if constexpr (is_same_v<T, int>) {
            return "entier:" + to_string(contenu);
        } else if constexpr (is_same_v<T, double>) {
            return "reel:" + fmt(contenu);
        } else {
            return "texte:" + contenu;
        }
    }, valeur);
}

void testerSection3() {
afficherSection("3. TEMPLATES, STD::OPTIONAL ET STD::VARIANT");

verifier(maximumDe(vector<int>{3, 9, 2, 7}) == 9,
    "template maximumDe : entiers");
verifier(maximumDe(vector<string>{"Amina", "Sofia", "Youssef"}) == "Youssef",
    "template maximumDe : chaines");
verifier(leve<invalid_argument>([] {
    maximumDe(vector<int>{});
}),
    "template maximumDe : liste vide levee en exception");

verifier(sommeGenerique(vector<int>{1, 2, 3, 4}) == 10,
    "template sommeGenerique : entiers");
verifier(proche(sommeGenerique(vector<double>{1.5, 2.25, 0.25}), 4.0),
    "template sommeGenerique : doubles");
verifier(sommeGenerique(vector<string>{"C", "++"}) == "C++",
    "template sommeGenerique : chaines");

verifier(joindre(vector<int>{1, 2, 3}, " > ") == "1 > 2 > 3",
    "template joindre : entiers avec separateur");
verifier(joindre(vector<string>{"Amina", "Sofia"}, ", ") == "Amina, Sofia",
    "template joindre : chaines");
verifier(joindre(vector<string>{}, ", ").empty(),
    "template joindre : liste vide");

vector<int> pairs = filtrer(vector<int>{1, 2, 3, 4, 5, 6},
    [](int nombre) { return nombre % 2 == 0; });
verifier(joindre(pairs, ",") == "2,4,6",
    "template filtrer : nombres pairs");
vector<string> nomsEnA = filtrer(
    vector<string>{"Amina", "Amine", "Sofia"},
    [](const string& nom) { return nom[0] == 'A'; }
);
verifier(joindre(nomsEnA, ",") == "Amina,Amine",
    "template filtrer : predicat sur chaines");

vector<int> carres = mapper<int, int>(
    vector<int>{1, 2, 3, 4},
    [](int nombre) { return nombre * nombre; }
);
verifier(joindre(carres, ",") == "1,4,9,16",
    "template mapper : carres des entiers");
vector<string> nomsPromotion = mapper<const Etudiant*, string>(
    pointeursPromotion(),
    [](const Etudiant* etudiant) { return etudiant->nom(); }
);
verifier(joindre(nomsPromotion, ",") == "Amina,Youssef,Sofia,Amine",
    "template mapper : noms des etudiants");

optional<double> noteValide = convertirEnDouble("12.5");
verifier(noteValide.has_value() && proche(noteValide.value(), 12.5),
    "optional : conversion reussie de 12.5");
verifier(convertirEnDouble("-3.25").has_value() &&
    proche(convertirEnDouble("-3.25").value(), -3.25),
    "optional : nombre negatif accepte");
verifier(!convertirEnDouble("abc").has_value(),
    "optional : texte non numerique refuse");
verifier(!convertirEnDouble("12.5x").has_value(),
    "optional : caracteres parasites refuses");
verifier(!convertirEnDouble("").has_value(),
    "optional : chaine vide refusee");
verifier(!convertirEnDouble("1e999").has_value(),
    "optional : depassement de capacite refuse");
verifier(proche(convertirEnDouble("invalide").value_or(0.0), 0.0) &&
    proche(convertirEnDouble("8.25").value_or(0.0), 8.25),
    "optional : value_or avec valeur par defaut");

Valeur valeurInt = interpreterValeur("42");
Valeur valeurDouble = interpreterValeur("12.5");
Valeur valeurTexte = interpreterValeur("bonjour");
verifier(holds_alternative<int>(valeurInt) && get<int>(valeurInt) == 42,
    "variant : entier reconnaissable");
verifier(holds_alternative<double>(valeurDouble) &&
    proche(get<double>(valeurDouble), 12.5),
    "variant : nombre decimal reconnaissable");
verifier(holds_alternative<string>(valeurTexte) &&
    get<string>(valeurTexte) == "bonjour",
    "variant : texte par defaut");
verifier(valeurInt.index() == 0 && valeurDouble.index() == 1 &&
    valeurTexte.index() == 2,
    "variant : indices des alternatives");
verifier(decrireValeur(valeurInt) == "entier:42" &&
    decrireValeur(valeurDouble) == "reel:12.50" &&
    decrireValeur(valeurTexte) == "texte:bonjour",
    "variant : visite avec std::visit");
}

// ============================================================
// 4. ALGORITHMES STL ET LAMBDAS
// ============================================================

bool comparerParMoyenne(const Etudiant* a, const Etudiant* b) {
    if (a->moyenne() != b->moyenne()) {
        return a->moyenne() > b->moyenne();
    }
    return a->id() < b->id();
}

vector<const Etudiant*> trierParMoyenne(vector<const Etudiant*> liste) {
    sort(liste.begin(), liste.end(), comparerParMoyenne);
    return liste;
}

void testerSection4() {
afficherSection("4. ALGORITHMES STL ET LAMBDAS");

vector<const Etudiant*> pointeurs = pointeursPromotion();
vector<const Etudiant*> tries = trierParMoyenne(pointeurs);

verifier(joindre(mapper<const Etudiant*, string>(tries,
    [](const Etudiant* etudiant) { return etudiant->nom(); }), " > ")
    == "Sofia > Amina > Youssef > Amine",
    "tri : moyennes decroissantes");
verifier(pointeurs[0]->nom() == "Amina" && pointeurs[1]->nom() == "Youssef" &&
    pointeurs[2]->nom() == "Sofia" && pointeurs[3]->nom() == "Amine",
    "tri : la liste d'origine n'est pas modifiee");

Etudiant alpha(21, "Alpha", 20, 15.0, "Data");
Etudiant beta(20, "Beta", 20, 15.0, "Data");
vector<const Etudiant*> exAequo{&beta, &alpha};
vector<const Etudiant*> exAequoTraites = trierParMoyenne(exAequo);
verifier(exAequoTraites[0]->id() == 20 && exAequoTraites[1]->id() == 21,
    "tri : egalite de moyenne departagee par id croissant");

auto premierFort = find_if(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* etudiant) { return etudiant->moyenne() >= 16.0; });
verifier(premierFort != pointeurs.end() && (*premierFort)->nom() == "Sofia",
    "find_if : premier etudiant a 16 ou plus");

int nombreAdmis = count_if(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* etudiant) { return etudiant->admis(); });
verifier(nombreAdmis == 3, "count_if : 3 etudiants admis");

vector<const Etudiant*> admis;
copy_if(pointeurs.begin(), pointeurs.end(), back_inserter(admis),
    [](const Etudiant* etudiant) { return etudiant->admis(); });
verifier(joindre(mapper<const Etudiant*, string>(admis,
    [](const Etudiant* etudiant) { return etudiant->nom(); }), ",")
    == "Amina,Youssef,Sofia",
    "copy_if : noms des admis dans l'ordre d'origine");

vector<const Etudiant*> nonAdmis;
copy_if(pointeurs.begin(), pointeurs.end(), back_inserter(nonAdmis),
    [](const Etudiant* etudiant) { return !etudiant->admis(); });
verifier(nonAdmis.size() == 1 && nonAdmis[0]->nom() == "Amine",
    "copy_if : un seul non admis");

bool nomsNonVides = all_of(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* etudiant) { return !etudiant->nom().empty(); });
bool unSousDouze = any_of(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* etudiant) { return etudiant->moyenne() < 12.0; });
bool unAuDessusDeDixSept = any_of(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* etudiant) { return etudiant->moyenne() > 17.0; });
bool aucunAuDessusDeVingt = none_of(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* etudiant) { return etudiant->moyenne() > 20.0; });
verifier(nomsNonVides && unSousDouze && !unAuDessusDeDixSept && aucunAuDessusDeVingt,
    "all_of, any_of et none_of : predicats sur la promotion");

vector<string> mentions;
transform(pointeurs.begin(), pointeurs.end(), back_inserter(mentions),
    [](const Etudiant* etudiant) { return etudiant->mention(); });
verifier(joindre(mentions, ",") == "Bien,Assez bien,Bien,Insuffisant",
    "transform : mentions dans l'ordre d'origine");

vector<const Etudiant*> sansNonAdmis = pointeurs;
sansNonAdmis.erase(
    remove_if(sansNonAdmis.begin(), sansNonAdmis.end(),
        [](const Etudiant* etudiant) { return !etudiant->admis(); }),
    sansNonAdmis.end()
);
verifier(joindre(mapper<const Etudiant*, string>(sansNonAdmis,
    [](const Etudiant* etudiant) { return etudiant->nom(); }), ",")
    == "Amina,Youssef,Sofia",
    "remove_if + erase : supprime les non admis");

double totalMoyennes = accumulate(pointeurs.begin(), pointeurs.end(), 0.0,
    [](double accumulateur, const Etudiant* etudiant) {
        return accumulateur + etudiant->moyenne();
    });
verifier(proche(totalMoyennes, 56.9) && proche(arrondir2(totalMoyennes / 4.0), 14.23),
    "accumulate : total 56.9 et moyenne 14.23");

auto extremites = minmax_element(pointeurs.begin(), pointeurs.end(),
    [](const Etudiant* a, const Etudiant* b) {
        return a->moyenne() < b->moyenne();
    });
verifier(extremites.first != pointeurs.end() &&
    (*extremites.first)->nom() == "Amine" &&
    (*extremites.second)->nom() == "Sofia",
    "minmax_element : Amine et Sofia");

vector<int> nombres{1, 3, 5, 7, 9};
verifier(binary_search(nombres.begin(), nombres.end(), 7) &&
    !binary_search(nombres.begin(), nombres.end(), 4),
    "binary_search : 7 present, 4 absent");
auto borne = lower_bound(nombres.begin(), nombres.end(), 6);
verifier(borne != nombres.end() && *borne == 7 && (borne - nombres.begin()) == 3,
    "lower_bound : premier element superieur ou egal a 6");

vector<int> suite(5);
iota(suite.begin(), suite.end(), 1);
verifier(joindre(suite, ",") == "1,2,3,4,5",
    "iota : generation de 1 a 5");

vector<string> doublons{"Amina", "Amina", "Sofia", "Sofia", "Amine"};
auto finDoublons = unique(doublons.begin(), doublons.end());
doublons.erase(finDoublons, doublons.end());
verifier(joindre(doublons, ",") == "Amina,Sofia,Amine",
    "unique + erase : doublons consecutifs supprimes");

vector<const Etudiant*> ordreInverse = pointeurs;
reverse(ordreInverse.begin(), ordreInverse.end());
verifier(joindre(mapper<const Etudiant*, string>(ordreInverse,
    [](const Etudiant* etudiant) { return etudiant->nom(); }), ",")
    == "Amine,Sofia,Youssef,Amina",
    "reverse : ordre inverse");

vector<string> nomsTries = mapper<const Etudiant*, string>(pointeurs,
    [](const Etudiant* etudiant) { return etudiant->nom(); });
sort(nomsTries.begin(), nomsTries.end());
verifier(joindre(nomsTries, ",") == "Amina,Amine,Sofia,Youssef",
    "sort : noms par ordre alphabetique");
}

// ============================================================
// 5. CONTENEURS ASSOCIATIFS : MAP, SET ET UNORDERED_MAP
// ============================================================

set<string> competencesTriees(const vector<const Etudiant*>& liste) {
    set<string> resultat;
    for (const Etudiant* etudiant : liste) {
        for (const string& competence : etudiant->competences()) {
            resultat.insert(competence);
        }
    }
    return resultat;
}

void testerSection5() {
afficherSection("5. CONTENEURS ASSOCIATIFS : MAP, SET ET UNORDERED_MAP");

vector<const Etudiant*> pointeurs = pointeursPromotion();

map<string, double> notes;
for (const Etudiant* etudiant : pointeurs) {
    notes[etudiant->nom()] = etudiant->moyenne();
}
verifier(notes.size() == 4 && proche(notes.at("Sofia"), 16.2) &&
    proche(notes.at("Amine"), 11.4),
    "map : notes indexees par nom");

vector<string> clesNotes;
for (const auto& entree : notes) {
    clesNotes.push_back(entree.first);
}
verifier(joindre(clesNotes, ",") == "Amina,Amine,Sofia,Youssef",
    "map : cles triees alphabetiquement");

notes["Karim"] = 12.5;
notes.erase("Amine");
verifier(notes.size() == 4 && notes.count("Amine") == 0 &&
    notes.count("Karim") == 1 && proche(notes.at("Karim"), 12.5),
    "map : insertion et suppression de cles");
clesNotes.clear();
for (const auto& entree : notes) {
    clesNotes.push_back(entree.first);
}
verifier(joindre(clesNotes, ",") == "Amina,Karim,Sofia,Youssef",
    "map : ordre maintenu apres modifications");

map<string, vector<string>> groupes;
for (const Etudiant* etudiant : pointeurs) {
    groupes[etudiant->filiere()].push_back(etudiant->nom());
}
verifier(groupes.size() == 2 &&
    joindre(groupes.at("Data"), "|") == "Youssef|Amine" &&
    joindre(groupes.at("Informatique"), "|") == "Amina|Sofia",
    "map : groupement des noms par filiere");
vector<string> filieres;
for (const auto& entree : groupes) {
    filieres.push_back(entree.first);
}
verifier(joindre(filieres, ",") == "Data,Informatique",
    "map : filieres triees");

map<string, double> totauxParFiliere;
for (const Etudiant* etudiant : pointeurs) {
    totauxParFiliere[etudiant->filiere()] += etudiant->moyenne();
}
verifier(proche(totauxParFiliere.at("Data"), 25.2) &&
    proche(totauxParFiliere.at("Informatique"), 31.7),
    "map : cumul des moyennes par filiere");

set<string> competences = competencesTriees(pointeurs);
verifier(competences.size() == 5 &&
    joindre(vector<string>(competences.begin(), competences.end()), ",")
        == "C++,Excel,Git,Python,SQL",
    "set : competences uniques triees");
size_t tailleAvantInsertion = competences.size();
competences.insert("SQL");
verifier(competences.size() == 5 && tailleAvantInsertion == 5,
    "set : doublon ignore");
competences.erase("Excel");
verifier(competences.size() == 4 && competences.count("Excel") == 0 &&
    competences.count("SQL") == 1,
    "set : suppression de Excel");

set<string> competencesA{"Python", "SQL", "Git"};
set<string> competencesS{"C++", "Git", "SQL"};
set<string> unionCompetences;
set<string> intersectionCompetences;
set<string> differenceCompetences;
set_union(competencesA.begin(), competencesA.end(),
    competencesS.begin(), competencesS.end(),
    inserter(unionCompetences, unionCompetences.begin()));
set_intersection(competencesA.begin(), competencesA.end(),
    competencesS.begin(), competencesS.end(),
    inserter(intersectionCompetences, intersectionCompetences.begin()));
set_difference(competencesA.begin(), competencesA.end(),
    competencesS.begin(), competencesS.end(),
    inserter(differenceCompetences, differenceCompetences.begin()));
auto ensembleEnTexte = [](const set<string>& ensemble) {
    return joindre(vector<string>(ensemble.begin(), ensemble.end()), ",");
};
verifier(ensembleEnTexte(unionCompetences) == "C++,Git,Python,SQL" &&
    ensembleEnTexte(intersectionCompetences) == "Git,SQL" &&
    ensembleEnTexte(differenceCompetences) == "Python",
    "set : union, intersection et difference");

unordered_map<string, int> occurrences;
for (const Etudiant* etudiant : pointeurs) {
    for (const string& competence : etudiant->competences()) {
        occurrences[competence] += 1;
    }
}
verifier(occurrences.size() == 5 && occurrences.at("SQL") == 3 &&
    occurrences.at("C++") == 1 && occurrences.at("Python") == 2,
    "unordered_map : comptage des competences");
}

// ============================================================
// 6. EXPRESSIONS REGULIERES
// ============================================================

const regex EMAIL_REGEX(
    R"(^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$)",
    regex_constants::icase
);
const regex EMAIL_CAPTURE_REGEX(
    R"(^([a-z0-9._%+-]+)@([a-z0-9.-]+\.[a-z]{2,})$)",
    regex_constants::icase
);
const regex EMAIL_TEXTE_REGEX(
    R"([a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,})",
    regex_constants::icase
);
const regex CODE_ETUDIANT_REGEX(R"(^ETUD-[0-9]{3}$)");
const regex NOMBRE_DECIMAL_REGEX(R"([0-9]+\.[0-9]+)");
const regex DATE_ISO_REGEX(R"(([0-9]{4})-([0-9]{2})-([0-9]{2}))");
const regex ESPACES_REGEX(R"(\s+)");
const regex SEPARATEURS_REGEX(R"(\s*[,;]\s*)");
const regex MINUSCULE_REGEX("[a-z]");
const regex MAJUSCULE_REGEX("[A-Z]");
const regex CHIFFRE_REGEX("[0-9]");

bool emailValide(const string& email) {
    return regex_match(email, EMAIL_REGEX);
}

bool motDePasseValide(const string& motDePasse) {
    return motDePasse.size() >= 8 &&
        regex_search(motDePasse, MINUSCULE_REGEX) &&
        regex_search(motDePasse, MAJUSCULE_REGEX) &&
        regex_search(motDePasse, CHIFFRE_REGEX);
}

string normaliserEspaces(const string& texte) {
    string resultat = regex_replace(texte, ESPACES_REGEX, " ");
    size_t debut = resultat.find_first_not_of(' ');
    if (debut == string::npos) {
        return "";
    }
    size_t fin = resultat.find_last_not_of(' ');
    return resultat.substr(debut, fin - debut + 1);
}

void testerSection6() {
afficherSection("6. EXPRESSIONS REGULIERES");

vector<string> emailsValides{
    "amina@univ.ma",
    "youssef.bs@example.com",
    "sofia+ruby@ecole.org",
    "Amina.Benali@UNIV.MA"
};
vector<string> emailsInvalides{
    "amina@",
    "amina.univ.ma",
    "a b@univ.ma",
    "@univ.ma",
    "sofia@ecole"
};
bool tousEmailsValides = all_of(emailsValides.begin(), emailsValides.end(),
    [](const string& email) { return emailValide(email); });
bool tousEmailsInvalides = all_of(emailsInvalides.begin(), emailsInvalides.end(),
    [](const string& email) { return !emailValide(email); });
cout << "E-mails valides : " << joindre(emailsValides, ", ") << "\n";
verifier(tousEmailsValides, "regex : adresses e-mail valides acceptees");
verifier(tousEmailsInvalides, "regex : adresses e-mail invalides rejetees");
verifier(!regex_match("amina@univ.ma extra", EMAIL_REGEX) &&
    regex_search("amina@univ.ma", EMAIL_REGEX) &&
    regex_search("amina@univ.ma extra", EMAIL_TEXTE_REGEX),
    "regex : regex_match exige la correspondance complete");

smatch correspondanceEmail;
string emailAnalyse = "amina.benali@univ.ma";
bool captureOk = regex_match(
    emailAnalyse, correspondanceEmail, EMAIL_CAPTURE_REGEX
);
if (captureOk && correspondanceEmail.size() == 3) {
    cout << "Email analyse : " << correspondanceEmail[1].str()
         << " @ " << correspondanceEmail[2].str() << "\n";
}
verifier(captureOk && correspondanceEmail.size() == 3 &&
    correspondanceEmail[1].str() == "amina.benali" &&
    correspondanceEmail[2].str() == "univ.ma",
    "regex : groupes captures utilisateur et domaine");

vector<string> codesValides{"ETUD-001", "ETUD-042", "ETUD-999"};
vector<string> codesInvalides{"ETUD-01", "ETUD-0001", "etud-001", "ETU-001"};
verifier(all_of(codesValides.begin(), codesValides.end(),
    [](const string& code) { return regex_match(code, CODE_ETUDIANT_REGEX); }),
    "regex : codes etudiants valides");
verifier(all_of(codesInvalides.begin(), codesInvalides.end(),
    [](const string& code) { return !regex_match(code, CODE_ETUDIANT_REGEX); }),
    "regex : codes etudiants invalides rejetes");

verifier(motDePasseValide("Ruby2027"), "regex : mot de passe fort accepte");
verifier(!motDePasseValide("ruby2027") &&
    !motDePasseValide("RUBY2027") &&
    !motDePasseValide("Ruby27") &&
    !motDePasseValide("12345678"),
    "regex : mot de passe sans majuscule, minuscule, chiffre ou longueur refuse");

string texteNotes = "Notes : 15.5, 13.8 et 16.2 ; moyenne 14.23.";
vector<double> notesTexte;
for (sregex_iterator it(texteNotes.begin(), texteNotes.end(), NOMBRE_DECIMAL_REGEX), fin;
     it != fin; ++it) {
    notesTexte.push_back(stod(it->str()));
}
cout << "Nombres extraits : " << joindre(notesTexte, ", ") << "\n";
verifier(notesTexte.size() == 4 &&
    proche(notesTexte[0], 15.5) && proche(notesTexte[1], 13.8) &&
    proche(notesTexte[2], 16.2) && proche(notesTexte[3], 14.23),
    "sregex_iterator : extraction des nombres decimaux");
double sommeNotesTexte = accumulate(notesTexte.begin(), notesTexte.end(), 0.0);
verifier(proche(sommeNotesTexte, 59.73),
    "sregex_iterator : somme des nombres extraits");

string texteDates = "2026-09-01, 2026-12-31 et 2027-01-01";
vector<string> datesReconstruites;
for (sregex_iterator it(texteDates.begin(), texteDates.end(), DATE_ISO_REGEX), fin;
     it != fin; ++it) {
    datesReconstruites.push_back(
        (*it)[1].str() + "/" + (*it)[2].str() + "/" + (*it)[3].str()
    );
}
cout << "Dates analysees : " << joindre(datesReconstruites, ", ") << "\n";
verifier(datesReconstruites.size() == 3 &&
    datesReconstruites[0] == "2026/09/01" &&
    datesReconstruites[1] == "2026/12/31" &&
    datesReconstruites[2] == "2027/01/01",
    "sregex_iterator : groupes captures pour des dates ISO");

string annuaire =
    "Amina <amina@univ.ma>, Sofia <sofia@univ.ma>, Youssef <youssef@example.com>";
int nombreEmailsAnnuaire = 0;
for (sregex_iterator it(annuaire.begin(), annuaire.end(), EMAIL_TEXTE_REGEX), fin;
     it != fin; ++it) {
    ++nombreEmailsAnnuaire;
}
string annuaireAnonymise = regex_replace(annuaire, EMAIL_TEXTE_REGEX, "[email]");
verifier(nombreEmailsAnnuaire == 3 &&
    annuaireAnonymise == "Amina <[email]>, Sofia <[email]>, Youssef <[email]>",
    "regex_replace : anonymisation des adresses e-mail");

verifier(normaliserEspaces("  Amina    Benali  ") == "Amina Benali" &&
    normaliserEspaces(" \t \n ").empty(),
    "regex_replace : normalisation des espaces et trim");

string competencesTexte = "Python; SQL, Git ;Excel";
vector<string> jetons;
for (sregex_token_iterator it(
         competencesTexte.begin(), competencesTexte.end(), SEPARATEURS_REGEX, -1), fin;
     it != fin; ++it) {
    jetons.push_back(it->str());
}
verifier(jetons.size() == 4 &&
    joindre(jetons, "|") == "Python|SQL|Git|Excel",
    "sregex_token_iterator : decoupage sur virgules et points-virgules");

verifier(leve<regex_error>([] {
    regex invalide("(abc");
    (void)invalide;
}),
    "regex : motif invalide leve regex_error");
}

// ============================================================
// 7. FICHIERS, E/S JSON/CSV ET MINI-PROJET
// ============================================================

class DossierTemporaire {
public:
    DossierTemporaire() {
        chemin_ = fs::temp_directory_path() / "cpp50_day7_exercice";
        error_code erreur;
        fs::remove_all(chemin_, erreur);
        fs::create_directories(chemin_);
    }

    ~DossierTemporaire() {
        error_code erreur;
        fs::remove_all(chemin_, erreur);
    }

    DossierTemporaire(const DossierTemporaire&) = delete;
    DossierTemporaire& operator=(const DossierTemporaire&) = delete;

    const fs::path& chemin() const {
        return chemin_;
    }

private:
    fs::path chemin_;
};

string enMinuscules(string texte) {
    transform(texte.begin(), texte.end(), texte.begin(),
        [](unsigned char caractere) {
            return static_cast<char>(tolower(caractere));
        }
    );
    return texte;
}

bool estHorsDe(const fs::path& dossier, const fs::path& depot) {
    fs::path dossierCanonique = fs::weakly_canonical(dossier);
    fs::path depotCanonique = fs::weakly_canonical(depot);
    auto itDossier = dossierCanonique.begin();
    for (auto itDepot = depotCanonique.begin();
         itDepot != depotCanonique.end(); ++itDepot) {
        if (itDossier == dossierCanonique.end()) {
            return true;
        }
        if (enMinuscules((*itDossier).string()) != enMinuscules((*itDepot).string())) {
            return true;
        }
        ++itDossier;
    }
    return false;
}

void ecrireTexte(const fs::path& chemin, const string& contenu) {
    ofstream fichier(chemin, ios::binary);
    if (!fichier) {
        throw ErreurFichier("Impossible d'ouvrir le fichier en ecriture");
    }
    fichier.write(contenu.data(), static_cast<streamsize>(contenu.size()));
    if (!fichier) {
        throw ErreurFichier("Erreur lors de l'ecriture du fichier");
    }
}

string lireTexte(const fs::path& chemin) {
    ifstream fichier(chemin, ios::binary);
    if (!fichier) {
        throw ErreurFichier("Impossible d'ouvrir le fichier en lecture");
    }
    ostringstream flux;
    flux << fichier.rdbuf();
    if (fichier.bad()) {
        throw ErreurFichier("Erreur lors de la lecture du fichier");
    }
    return flux.str();
}

string sansRetourLigne(string ligne) {
    if (!ligne.empty() && ligne.back() == '\r') {
        ligne.pop_back();
    }
    return ligne;
}

vector<string> decouper(const string& ligne, char separateur) {
    vector<string> champs;
    string champ;
    istringstream flux(ligne);
    while (getline(flux, champ, separateur)) {
        champs.push_back(champ);
    }
    if (!ligne.empty() && ligne.back() == separateur) {
        champs.push_back("");
    }
    return champs;
}

struct LigneClassement {
    int rang;
    int id;
    string nom;
    double moyenne;
    string mention;
    string email;
    string filiere;
};

struct CompteMention {
    string mention;
    int nombre;
};

struct StatFiliere {
    string filiere;
    int effectif;
    double moyenne;
};

struct StatCompetence {
    string competence;
    int occurrences;
};

struct Statistiques {
    int effectif = 0;
    int admis = 0;
    int nonAdmis = 0;
    double tauxReussite = 0.0;
    double moyenneGenerale = 0.0;
    double moyenneAdmis = 0.0;
    vector<CompteMention> mentions;
    vector<StatFiliere> parFiliere;
    vector<StatCompetence> competences;
};

double moyenneDe(const vector<const Etudiant*>& liste) {
    if (liste.empty()) {
        return 0.0;
    }
    double total = accumulate(liste.begin(), liste.end(), 0.0,
        [](double accumulateur, const Etudiant* etudiant) {
            return accumulateur + etudiant->moyenne();
        }
    );
    return arrondir2(total / static_cast<double>(liste.size()));
}

Statistiques calculerStatistiques(const vector<const Etudiant*>& liste) {
    Statistiques stats;
    stats.effectif = static_cast<int>(liste.size());

    vector<const Etudiant*> admis;
    copy_if(liste.begin(), liste.end(), back_inserter(admis),
        [](const Etudiant* etudiant) { return etudiant->admis(); }
    );
    stats.admis = static_cast<int>(admis.size());
    stats.nonAdmis = stats.effectif - stats.admis;
    stats.tauxReussite = stats.effectif == 0
        ? 0.0
        : arrondir2(100.0 * static_cast<double>(stats.admis) /
            static_cast<double>(stats.effectif));
    stats.moyenneGenerale = moyenneDe(liste);
    stats.moyenneAdmis = moyenneDe(admis);

    map<string, int> comptesMentions;
    map<string, vector<const Etudiant*>> groupes;
    map<string, int> occurrences;
    for (const Etudiant* etudiant : liste) {
        comptesMentions[etudiant->mention()] += 1;
        groupes[etudiant->filiere()].push_back(etudiant);
        for (const string& competence : etudiant->competences()) {
            occurrences[competence] += 1;
        }
    }

    const vector<string> ordreMentions{"Bien", "Assez bien", "Insuffisant"};
    for (const string& libelle : ordreMentions) {
        stats.mentions.push_back({libelle, comptesMentions[libelle]});
    }

    for (const auto& entree : groupes) {
        stats.parFiliere.push_back({
            entree.first,
            static_cast<int>(entree.second.size()),
            moyenneDe(entree.second)
        });
    }

    vector<StatCompetence> competences;
    for (const auto& entree : occurrences) {
        competences.push_back({entree.first, entree.second});
    }
    sort(competences.begin(), competences.end(),
        [](const StatCompetence& a, const StatCompetence& b) {
            if (a.occurrences != b.occurrences) {
                return a.occurrences > b.occurrences;
            }
            return a.competence < b.competence;
        }
    );
    stats.competences = move(competences);
    return stats;
}

vector<int> attribuerRangs(const vector<double>& moyennes) {
    vector<int> rangs;
    int rang = 0;
    double precedente = 0.0;
    for (size_t i = 0; i < moyennes.size(); ++i) {
        if (i == 0 || fabs(moyennes[i] - precedente) > 1e-9) {
            rang = static_cast<int>(i) + 1;
            precedente = moyennes[i];
        }
        rangs.push_back(rang);
    }
    return rangs;
}

string trouverEmail(const map<string, string>& emails, const string& nom) {
    auto it = emails.find(nom);
    if (it == emails.end()) {
        throw ErreurEtudiant("Email introuvable pour " + nom);
    }
    return it->second;
}

vector<LigneClassement> construireClassement(
    const vector<const Etudiant*>& tries,
    const map<string, string>& emails
) {
    vector<double> moyennes;
    for (const Etudiant* etudiant : tries) {
        moyennes.push_back(etudiant->moyenne());
    }
    vector<int> rangs = attribuerRangs(moyennes);
    vector<LigneClassement> resultat;
    for (size_t i = 0; i < tries.size(); ++i) {
        const Etudiant* etudiant = tries[i];
        resultat.push_back({
            rangs[i],
            etudiant->id(),
            etudiant->nom(),
            etudiant->moyenne(),
            etudiant->mention(),
            trouverEmail(emails, etudiant->nom()),
            etudiant->filiere()
        });
    }
    return resultat;
}

string echapperJson(const string& texte) {
    ostringstream flux;
    for (char caractere : texte) {
        switch (caractere) {
            case '"':
                flux << "\\\"";
                break;
            case '\\':
                flux << "\\\\";
                break;
            case '\n':
                flux << "\\n";
                break;
            case '\r':
                flux << "\\r";
                break;
            case '\t':
                flux << "\\t";
                break;
            default:
                flux << caractere;
                break;
        }
    }
    return flux.str();
}

string nombreJson(double valeur) {
    ostringstream flux;
    flux << fixed << setprecision(2) << arrondir2(valeur);
    string texte = flux.str();
    while (texte.size() > 1 && texte.back() == '0') {
        texte.pop_back();
    }
    if (!texte.empty() && texte.back() == '.') {
        texte.pop_back();
    }
    return texte;
}

string genererRapportJson(
    const Statistiques& stats,
    const vector<LigneClassement>& classement
) {
    ostringstream flux;
    flux << "{\n";
    flux << "  \"promotion\": \"Promotion 2027\",\n";
    flux << "  \"effectif\": " << stats.effectif << ",\n";
    flux << "  \"admis\": " << stats.admis << ",\n";
    flux << "  \"non_admis\": " << stats.nonAdmis << ",\n";
    flux << "  \"taux_reussite\": " << nombreJson(stats.tauxReussite) << ",\n";
    flux << "  \"moyenne_generale\": " << nombreJson(stats.moyenneGenerale) << ",\n";
    flux << "  \"moyenne_admis\": " << nombreJson(stats.moyenneAdmis) << ",\n";

    flux << "  \"mentions\": {\n";
    for (size_t i = 0; i < stats.mentions.size(); ++i) {
        flux << "    \"" << echapperJson(stats.mentions[i].mention) << "\": "
             << stats.mentions[i].nombre;
        flux << (i + 1 < stats.mentions.size() ? "," : "") << "\n";
    }
    flux << "  },\n";

    if (stats.parFiliere.empty()) {
        flux << "  \"par_filiere\": [],\n";
    } else {
        flux << "  \"par_filiere\": [\n";
        for (size_t i = 0; i < stats.parFiliere.size(); ++i) {
            const StatFiliere& filiere = stats.parFiliere[i];
            flux << "    {\"filiere\": \"" << echapperJson(filiere.filiere)
                 << "\", \"effectif\": " << filiere.effectif
                 << ", \"moyenne\": " << nombreJson(filiere.moyenne) << "}";
            flux << (i + 1 < stats.parFiliere.size() ? "," : "") << "\n";
        }
        flux << "  ],\n";
    }

    if (stats.competences.empty()) {
        flux << "  \"competences\": [],\n";
    } else {
        flux << "  \"competences\": [\n";
        for (size_t i = 0; i < stats.competences.size(); ++i) {
            const StatCompetence& competence = stats.competences[i];
            flux << "    {\"competence\": \"" << echapperJson(competence.competence)
                 << "\", \"occurrences\": " << competence.occurrences << "}";
            flux << (i + 1 < stats.competences.size() ? "," : "") << "\n";
        }
        flux << "  ],\n";
    }

    if (classement.empty()) {
        flux << "  \"classement\": []\n";
    } else {
        flux << "  \"classement\": [\n";
        for (size_t i = 0; i < classement.size(); ++i) {
            const LigneClassement& ligne = classement[i];
            flux << "    {\"rang\": " << ligne.rang
                 << ", \"id\": " << ligne.id
                 << ", \"nom\": \"" << echapperJson(ligne.nom)
                 << "\", \"moyenne\": " << nombreJson(ligne.moyenne)
                 << ", \"mention\": \"" << echapperJson(ligne.mention)
                 << "\", \"email\": \"" << echapperJson(ligne.email)
                 << "\", \"filiere\": \"" << echapperJson(ligne.filiere) << "\"}";
            flux << (i + 1 < classement.size() ? "," : "") << "\n";
        }
        flux << "  ]\n";
    }
    flux << "}\n";
    return flux.str();
}

void exporterCsv(const vector<LigneClassement>& lignes, const fs::path& chemin) {
    ofstream fichier(chemin, ios::binary);
    if (!fichier) {
        throw ErreurFichier("Impossible de creer le fichier CSV");
    }
    fichier << "rang,id,nom,moyenne,mention,email,filiere\n";
    for (const LigneClassement& ligne : lignes) {
        fichier << ligne.rang << ','
                << ligne.id << ','
                << ligne.nom << ','
                << nombreJson(ligne.moyenne) << ','
                << ligne.mention << ','
                << ligne.email << ','
                << ligne.filiere << '\n';
    }
    if (!fichier) {
        throw ErreurFichier("Erreur d'ecriture du fichier CSV");
    }
}

vector<LigneClassement> importerCsv(const fs::path& chemin) {
    ifstream fichier(chemin, ios::binary);
    if (!fichier) {
        throw ErreurFichier("Impossible d'ouvrir le fichier CSV");
    }

    string ligne;
    if (!getline(fichier, ligne)) {
        throw ErreurFormat("Fichier CSV vide");
    }
    ligne = sansRetourLigne(ligne);
    if (ligne != "rang,id,nom,moyenne,mention,email,filiere") {
        throw ErreurFormat("En-tete CSV invalide");
    }

    vector<LigneClassement> resultat;
    while (getline(fichier, ligne)) {
        ligne = sansRetourLigne(ligne);
        if (ligne.empty()) {
            continue;
        }
        vector<string> champs = decouper(ligne, ',');
        if (champs.size() != 7) {
            throw ErreurFormat("Nombre de colonnes CSV invalide");
        }
        try {
            LigneClassement entree;
            entree.rang = stoi(champs[0]);
            entree.id = stoi(champs[1]);
            entree.nom = champs[2];
            entree.moyenne = stod(champs[3]);
            entree.mention = champs[4];
            entree.email = champs[5];
            entree.filiere = champs[6];
            resultat.push_back(entree);
        } catch (const invalid_argument&) {
            throw ErreurFormat("Valeur numerique CSV invalide");
        } catch (const out_of_range&) {
            throw ErreurFormat("Valeur numerique CSV hors limites");
        }
    }
    return resultat;
}

void testerSection7() {
afficherSection("7. FICHIERS, E/S JSON/CSV ET MINI-PROJET");

map<string, string> emailsPromotion{
    {"Amina", "amina.benali@univ.ma"},
    {"Youssef", "youssef.bs@example.com"},
    {"Sofia", "sofia@ecole.org"},
    {"Amine", "amine@univ.ma"}
};

bool emailsValidesPromotion = emailsPromotion.size() == 4;
for (const auto& entree : emailsPromotion) {
    if (!emailValide(entree.second)) {
        emailsValidesPromotion = false;
    }
}
verifier(emailsValidesPromotion,
    "mini-projet : les 4 adresses e-mail sont valides");

vector<const Etudiant*> triesPromotion = trierParMoyenne(pointeursPromotion());
vector<LigneClassement> classement =
    construireClassement(triesPromotion, emailsPromotion);

vector<string> nomsClassement;
for (const LigneClassement& ligne : classement) {
    nomsClassement.push_back(ligne.nom);
}
verifier(joindre(nomsClassement, " > ") == "Sofia > Amina > Youssef > Amine",
    "classement : 4 etudiants par moyenne decroissante");
verifier(classement.size() == 4 && classement[0].rang == 1 &&
    classement[1].rang == 2 && classement[2].rang == 3 &&
    classement[3].rang == 4,
    "classement : rangs 1 a 4");
verifier(classement[0].nom == "Sofia" && classement[0].id == 3 &&
    proche(classement[0].moyenne, 16.2) &&
    classement[0].mention == "Bien" &&
    classement[0].email == "sofia@ecole.org" &&
    classement[0].filiere == "Informatique",
    "classement : premiere ligne complete");
verifier(classement[3].nom == "Amine" && classement[3].id == 4 &&
    proche(classement[3].moyenne, 11.4) &&
    classement[3].mention == "Insuffisant" &&
    classement[3].email == "amine@univ.ma" &&
    classement[3].filiere == "Data",
    "classement : derniere ligne complete");
vector<string> mentionsClassement;
for (const LigneClassement& ligne : classement) {
    mentionsClassement.push_back(ligne.mention);
}
verifier(joindre(mentionsClassement, ",") ==
    "Bien,Bien,Assez bien,Insuffisant",
    "classement : mentions dans l'ordre");
verifier(joindre(attribuerRangs(vector<double>{15.0, 15.0, 14.0}), ",")
    == "1,1,3" && attribuerRangs(vector<double>{}).empty(),
    "classement : rangs ex aequo et liste vide");
map<string, string> emailsIncomplets{{"Sofia", "sofia@ecole.org"}};
verifier(leve<ErreurEtudiant>([&] {
    construireClassement(triesPromotion, emailsIncomplets);
}),
    "classement : e-mail manquant refuse");

Statistiques stats = calculerStatistiques(pointeursPromotion());
verifier(stats.effectif == 4 && stats.admis == 3 && stats.nonAdmis == 1,
    "statistiques : effectif, admis et non admis");
verifier(proche(stats.tauxReussite, 75.0) &&
    proche(stats.moyenneGenerale, 14.23) &&
    proche(stats.moyenneAdmis, 15.17),
    "statistiques : taux de reussite et moyennes");
verifier(stats.mentions.size() == 3 &&
    stats.mentions[0].mention == "Bien" && stats.mentions[0].nombre == 2 &&
    stats.mentions[1].mention == "Assez bien" && stats.mentions[1].nombre == 1 &&
    stats.mentions[2].mention == "Insuffisant" && stats.mentions[2].nombre == 1,
    "statistiques : repartition des mentions");
verifier(stats.parFiliere.size() == 2 &&
    stats.parFiliere[0].filiere == "Data" &&
    stats.parFiliere[0].effectif == 2 &&
    proche(stats.parFiliere[0].moyenne, 12.6) &&
    stats.parFiliere[1].filiere == "Informatique" &&
    stats.parFiliere[1].effectif == 2 &&
    proche(stats.parFiliere[1].moyenne, 15.85),
    "statistiques : effectifs et moyennes par filiere");
vector<string> libellesCompetences;
vector<int> nombresCompetences;
for (const StatCompetence& competence : stats.competences) {
    libellesCompetences.push_back(competence.competence);
    nombresCompetences.push_back(competence.occurrences);
}
verifier(joindre(libellesCompetences, ",") == "SQL,Excel,Git,Python,C++",
    "statistiques : competences triees par occurrences puis nom");
verifier(joindre(nombresCompetences, ",") == "3,2,2,2,1",
    "statistiques : occurrences des competences");

Statistiques statsVides = calculerStatistiques(vector<const Etudiant*>{});
verifier(statsVides.effectif == 0 && statsVides.admis == 0 &&
    statsVides.nonAdmis == 0 && proche(statsVides.tauxReussite, 0.0) &&
    proche(statsVides.moyenneGenerale, 0.0) &&
    proche(statsVides.moyenneAdmis, 0.0),
    "statistiques : indicateurs a zero sur liste vide");
verifier(statsVides.mentions.size() == 3 &&
    statsVides.mentions[0].nombre == 0 &&
    statsVides.mentions[1].nombre == 0 &&
    statsVides.mentions[2].nombre == 0 &&
    statsVides.parFiliere.empty() && statsVides.competences.empty(),
    "statistiques : mentions a zero et collections vides");

verifier(echapperJson("A\"B\\C\n") == "A\\\"B\\\\C\\n",
    "JSON : echappement des guillemets, antislashs et sauts de ligne");
verifier(nombreJson(75.0) == "75" && nombreJson(14.23) == "14.23" &&
    nombreJson(12.6) == "12.6" && nombreJson(0.0) == "0",
    "JSON : nombres sans zeros inutiles");

string rapportJson = genererRapportJson(stats, classement);
cout << "Rapport JSON de la promotion :\n" << rapportJson;
verifier(rapportJson.rfind("{\n  \"promotion\": \"Promotion 2027\",\n", 0) == 0 &&
    rapportJson.find("  \"effectif\": 4,\n") != string::npos &&
    rapportJson.find("  \"admis\": 3,\n") != string::npos &&
    rapportJson.find("  \"non_admis\": 1,\n") != string::npos &&
    rapportJson.find("  \"taux_reussite\": 75,\n") != string::npos &&
    rapportJson.find("  \"moyenne_generale\": 14.23,\n") != string::npos &&
    rapportJson.find("  \"moyenne_admis\": 15.17,\n") != string::npos,
    "rapport JSON : en-tete et indicateurs");
verifier(rapportJson.find("    \"Bien\": 2,\n") != string::npos &&
    rapportJson.find("    \"Assez bien\": 1,\n") != string::npos &&
    rapportJson.find("    \"Insuffisant\": 1\n") != string::npos &&
    rapportJson.find("    {\"filiere\": \"Data\", \"effectif\": 2, \"moyenne\": 12.6}") != string::npos &&
    rapportJson.find("    {\"filiere\": \"Informatique\", \"effectif\": 2, \"moyenne\": 15.85}") != string::npos,
    "rapport JSON : mentions et filieres");
verifier(rapportJson.find("    {\"competence\": \"SQL\", \"occurrences\": 3}") != string::npos &&
    rapportJson.find("    {\"competence\": \"Excel\", \"occurrences\": 2}") != string::npos &&
    rapportJson.find("    {\"competence\": \"Git\", \"occurrences\": 2}") != string::npos &&
    rapportJson.find("    {\"competence\": \"Python\", \"occurrences\": 2}") != string::npos &&
    rapportJson.find("    {\"competence\": \"C++\", \"occurrences\": 1}") != string::npos,
    "rapport JSON : competences triees");
const string premiereLigneJson =
    "    {\"rang\": 1, \"id\": 3, \"nom\": \"Sofia\", \"moyenne\": 16.2, "
    "\"mention\": \"Bien\", \"email\": \"sofia@ecole.org\", \"filiere\": \"Informatique\"}";
const string derniereLigneJson =
    "    {\"rang\": 4, \"id\": 4, \"nom\": \"Amine\", \"moyenne\": 11.4, "
    "\"mention\": \"Insuffisant\", \"email\": \"amine@univ.ma\", \"filiere\": \"Data\"}";
verifier(rapportJson.find(premiereLigneJson) != string::npos &&
    rapportJson.find(derniereLigneJson) != string::npos &&
    rapportJson.size() >= 4 &&
    rapportJson.substr(rapportJson.size() - 4) == "]\n}\n",
    "rapport JSON : classement complet et cloture");

string rapportVideJson =
    genererRapportJson(statsVides, vector<LigneClassement>{});
verifier(rapportVideJson.find("  \"par_filiere\": [],\n") != string::npos &&
    rapportVideJson.find("  \"competences\": [],\n") != string::npos &&
    rapportVideJson.find("  \"classement\": []\n}\n") != string::npos,
    "rapport JSON : tableaux vides serialises");

const fs::path depot = fs::current_path();
fs::path dossierSupprime;
string contenuCsv;
{
    DossierTemporaire dossier;
    dossierSupprime = dossier.chemin();
    verifier(fs::exists(dossier.chemin()) && fs::is_directory(dossier.chemin()),
        "dossier temporaire : creation");
    verifier(estHorsDe(dossier.chemin(), depot),
        "dossier temporaire : situe hors du depot");

    fs::path cheminJson = dossier.chemin() / "rapport.json";
    fs::path cheminCsv = dossier.chemin() / "classement.csv";
    ecrireTexte(cheminJson, rapportJson);
    exporterCsv(classement, cheminCsv);
    verifier(fs::exists(cheminJson) && fs::exists(cheminCsv),
        "E/S : fichiers JSON et CSV crees");
    verifier(lireTexte(cheminJson) == rapportJson,
        "E/S JSON : aller-retour fidele");
    verifier(lireTexte(cheminJson).find(dossier.chemin().string()) == string::npos,
        "E/S JSON : aucun chemin temporaire dans le contenu");

    contenuCsv = lireTexte(cheminCsv);
    cout << "\nClassement au format CSV :\n" << contenuCsv;
    vector<string> lignesCsv;
    string ligne;
    istringstream fluxCsv(contenuCsv);
    while (getline(fluxCsv, ligne)) {
        lignesCsv.push_back(ligne);
    }
    verifier(lignesCsv.size() == 5 &&
        lignesCsv[0] == "rang,id,nom,moyenne,mention,email,filiere",
        "CSV : en-tete et 4 lignes");
    verifier(lignesCsv[1] ==
        "1,3,Sofia,16.2,Bien,sofia@ecole.org,Informatique" &&
        lignesCsv[4] ==
        "4,4,Amine,11.4,Insuffisant,amine@univ.ma,Data",
        "CSV : premiere et derniere lignes conformes");

    vector<LigneClassement> relu = importerCsv(cheminCsv);
    bool identiques = relu.size() == classement.size();
    if (identiques) {
        for (size_t i = 0; i < relu.size(); ++i) {
            identiques = identiques &&
                relu[i].rang == classement[i].rang &&
                relu[i].id == classement[i].id &&
                relu[i].nom == classement[i].nom &&
                proche(relu[i].moyenne, classement[i].moyenne) &&
                relu[i].mention == classement[i].mention &&
                relu[i].email == classement[i].email &&
                relu[i].filiere == classement[i].filiere;
        }
    }
    verifier(identiques, "CSV : import fidele du classement");
    verifier(relu.size() == 4 && relu.front().rang == 1 &&
        relu.back().rang == 4 &&
        proche(relu.front().moyenne, 16.2) &&
        proche(relu.back().moyenne, 11.4),
        "CSV : types numeriques restaures");

    fs::path cheminEnteteInvalide = dossier.chemin() / "invalide.csv";
    ecrireTexte(cheminEnteteInvalide, "mauvais,entete\n1,2\n");
    verifier(leve<ErreurFormat>([&] { importerCsv(cheminEnteteInvalide); }),
        "CSV : en-tete invalide leve ErreurFormat");

    fs::path cheminVide = dossier.chemin() / "vide.csv";
    ecrireTexte(cheminVide, "");
    verifier(leve<ErreurFormat>([&] { importerCsv(cheminVide); }),
        "CSV : fichier vide leve ErreurFormat");

    fs::path cheminNombreInvalide = dossier.chemin() / "nombre_invalide.csv";
    ecrireTexte(cheminNombreInvalide,
        "rang,id,nom,moyenne,mention,email,filiere\n"
        "1,3,Sofia,abc,Bien,sofia@ecole.org,Informatique\n");
    verifier(leve<ErreurFormat>([&] { importerCsv(cheminNombreInvalide); }),
        "CSV : moyenne non numerique rejetee");

    verifier(leve<ErreurFichier>([&] {
        lireTexte(dossier.chemin() / "absent.txt");
    }),
        "E/S : fichier absent leve ErreurFichier");
}

verifier(!dossierSupprime.empty() && !fs::exists(dossierSupprime),
    "nettoyage : dossier temporaire et fichiers supprimes");

fs::path dossierException;
try {
    DossierTemporaire dossier;
    dossierException = dossier.chemin();
    throw runtime_error("simulation d'erreur");
} catch (const runtime_error&) {
}
verifier(!dossierException.empty() && !fs::exists(dossierException),
    "RAII : dossier nettoye meme apres une exception");
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);

    try {
        cout << "============================================================\n";
        cout << "DAY 7 - C++ MODERNE : RAII, SMART POINTERS, TEMPLATES, STL, REGEX ET FICHIERS\n";
        cout << "============================================================\n";

        testerSection1();
        testerSection2();
        testerSection3();
        testerSection4();
        testerSection5();
        testerSection6();
        testerSection7();

        afficherSection("RESUME");
        cout << "Tests reussis : " << testsReussis << " / " << testsTotal << "\n";
        if (testsReussis != testsTotal) {
            throw runtime_error("Tous les tests doivent reussir.");
        }

        cout << "\n============================================================\n";
        cout << "EXERCICE DAY 7 TERMINE AVEC SUCCES !\n";
        cout << "============================================================\n";
        return 0;
    } catch (const exception& erreur) {
        cerr << "ERREUR : " << erreur.what() << "\n";
        return 1;
    }
}
