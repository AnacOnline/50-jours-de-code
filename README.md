# Exercices de programmation — Java

## Présentation

Cette branche est consacrée à la pratique et à l'apprentissage du langage Java, dans le cadre du défi des 50 jours de programmation.

Elle regroupe des exercices quotidiens, des défis algorithmiques et des projets pratiques permettant de développer progressivement ses compétences dans ce langage.

## Contenu

- Exercices de programmation (`day1_ex1.java` → `day3_ex.java`).
- Sauvegarde de données en JSON et CSV (`Sauvegarde.java`).
- Problèmes et défis algorithmiques.
- Manipulation des structures de données.
- Applications des concepts fondamentaux.
- Petits projets pratiques.
- Expérimentations et apprentissage de nouvelles fonctionnalités.

## Objectifs

- Maîtriser progressivement les bases de Java.
- Améliorer la logique et la résolution de problèmes.
- Pratiquer à travers des exercices réguliers.
- Découvrir les fonctionnalités et les bonnes pratiques du langage.
- Développer des solutions propres, lisibles et structurées.

## Organisation

Les exercices et les projets sont organisés progressivement afin de faciliter le suivi de l'apprentissage et de la progression.

Chaque fichier ou dossier correspond à un exercice, un défi ou un projet spécifique :

- `day1_ex1.java` → `day3_ex.java` : exercices quotidiens.
- `Sauvegarde.java` : utilitaire de sauvegarde JSON / CSV.
- `sauvegarde/` : fichiers générés par les exercices.

## Dépendance Gson

`Sauvegarde.java` utilise la bibliothèque [Gson](https://github.com/google/gson) pour écrire du JSON. Le fichier `gson-2.15.0.jar` n'est pas versionné : téléchargez-le depuis Maven Central et placez-le à la racine de la branche avant de compiler :

```bash
javac -cp gson-2.15.0.jar Sauvegarde.java
java -cp ".;gson-2.15.0.jar" Sauvegarde
```

Sur Linux ou macOS, remplacer `;` par `:` dans le classpath.

## Progression

Ce travail s'inscrit dans un défi personnel de 50 jours de programmation. Le contenu de cette branche est régulièrement enrichi par de nouveaux exercices et projets.

## Remarque

> Cette branche est dédiée exclusivement au langage Java. Pour découvrir les exercices réalisés dans d'autres langages, consultez les autres branches du dépôt principal.

## Licence

Ce projet est distribué sous licence MIT. Voir le fichier [LICENSE](LICENSE).

---

Dépôt principal : [AnacOnline/50-jours-de-code](https://github.com/AnacOnline/50-jours-de-code)
