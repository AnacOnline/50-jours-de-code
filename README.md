# Exercices de programmation — C++

## Présentation

Cette branche est consacrée à la pratique et à l'apprentissage du langage C++, dans le cadre du défi des 50 jours de programmation.

Elle regroupe des exercices quotidiens, des défis algorithmiques et des projets pratiques permettant de développer progressivement ses compétences dans ce langage.

## Contenu

- Exercices de programmation (`day1_ex1.cpp` → `day6_ex.cpp`).
- Structures et données partagées (`data.h`, `data.cpp`).
- Sauvegarde de données en CSV et JSON (`sauvegarde/`).
- Problèmes et défis algorithmiques.
- Manipulation des structures de données.
- Applications des concepts fondamentaux.
- Petits projets pratiques.
- Expérimentations et apprentissage de nouvelles fonctionnalités.

## Objectifs

- Maîtriser progressivement les bases de C++.
- Améliorer la logique et la résolution de problèmes.
- Pratiquer à travers des exercices réguliers.
- Découvrir les fonctionnalités et les bonnes pratiques du langage.
- Développer des solutions propres, lisibles et structurées.

## Organisation

Les exercices et les projets sont organisés progressivement afin de faciliter le suivi de l'apprentissage et de la progression.

Chaque fichier ou dossier correspond à un exercice, un défi ou un projet spécifique :

- `day1_ex1.cpp` → `day6_ex.cpp` : exercices quotidiens.
- `data.h` / `data.cpp` : structures et données partagées entre les exercices.
- `sauvegarde/` : fichiers CSV et JSON générés par les exercices.

## Compilation

Les exécutables ne sont pas versionnés : compilez-les localement. Exemple :

```bash
g++ day1_ex1.cpp -o day1_ex1
./day1_ex1
```

Si l'exercice utilise les données partagées, ajoutez `data.cpp` à la compilation :

```bash
g++ day5_ex.cpp data.cpp -o day5_ex
./day5_ex
```

## Progression

Ce travail s'inscrit dans un défi personnel de 50 jours de programmation. Le contenu de cette branche est régulièrement enrichi par de nouveaux exercices et projets.

## Remarque

> Cette branche est dédiée exclusivement au langage C++. Pour découvrir les exercices réalisés dans d'autres langages, consultez les autres branches du dépôt principal.

## Licence

Ce projet est distribué sous licence MIT. Voir le fichier [LICENSE](LICENSE).

---

Dépôt principal : [AnacOnline/50-jours-de-code](https://github.com/AnacOnline/50-jours-de-code)
