# CY-M01: F1-17_Exercice 1 : Protection d'un texte alphbétique
## La mémoire des lettres

**Équipe : Vilankulo**

**Réalisé par :**
- Hajar ELKAIDI
- Guimond Pierre Louis

## 1. Présentation générale

Dans le cadre de cet exercice, il nous est demandé de concevoir une méthode de protection d'un texte alphabétique, permettant de transformer un texte original en un texte protégé, puis de retrouver le texte initial grâce à une opération inverse.

Pour répondre à cet objectif, notre équipe a choisi de développer une méthode appelée **« La mémoire des lettres »**.

Cette méthode repose sur un mécanisme de décalage alphabétique évolutif, dont la valeur dépend de la position de chaque lettre dans le texte ainsi que de la somme des rangs alphabétiques des lettres originales précédemment traitées.

## 2. Objectifs de l'exercice

Les principaux objectifs sont :

- Comprendre le principe du chiffrement et du déchiffrement.
- Manipuler les caractères et les rangs alphabétiques.
- Utiliser les opérations mathématiques et le modulo 26.
- Concevoir un algorithme réversible.
- Gérer une mémoire qui évolue au fur et à mesure du traitement.
- Organiser le code en fonctions et en modules réutilisables.
- Vérifier le fonctionnement avec des tests unitaires.
- Travailler en équipe avec Git et GitHub.

## 3. Principe de la méthode

La méthode utilise l'alphabet suivant :

`ABCDEFGHIJKLMNOPQRSTUVWXYZ`

Chaque lettre possède un rang :

- A = 0
- B = 1
- C = 2
- ...
- Z = 25

Le décalage dépend de deux variables :

- `position` : position actuelle de la lettre dans le message, en commençant par 1.
- `somme` : somme des rangs alphabétiques des lettres originales déjà traitées.

La formule du décalage est :

`decalage = (position + somme) % 26`

La somme est mise à jour après chaque lettre en ajoutant le rang de la lettre originale.

## 4. Fonctionnement du chiffrement

Pour chaque lettre du texte original :

1. Déterminer son rang alphabétique.
2. Calculer le décalage à partir de la position et de la mémoire.
3. Ajouter le décalage au rang de la lettre.
4. Appliquer le modulo 26.
5. Convertir le nouveau rang en lettre.
6. Mettre à jour la somme avec le rang original.
7. Passer à la lettre suivante.

Formule :

`rang_chiffré = (rang_original + decalage) % 26`

## 5. Fonctionnement du déchiffrement

Le déchiffrement utilise le mécanisme inverse du chiffrement.

Pour chaque lettre chiffrée :

1. Déterminer son rang alphabétique.
2. Recalculer le même décalage à partir de la position et de la mémoire.
3. Soustraire le décalage du rang de la lettre chiffrée.
4. Appliquer le modulo 26.
5. Retrouver la lettre originale.
6. Mettre à jour la somme avec le rang de la lettre originale retrouvée.
7. Passer à la lettre suivante.

Formule :

`rang_original = (rang_chiffré - decalage) % 26`

La mise à jour de la mémoire avec le rang original est essentielle pour garantir la réversibilité de la méthode.

## 6. Organisation du projet

Les fichiers principaux de l'exercice sont organisés comme suit :

```text
exercice-1/
│
├── chiffrer.py
├── dechiffre.py
├── test_chiffrement.py
└── test_dechiffrement.py
```

**Rôle des fichiers :**

- `chiffrer.py` : implémentation de la fonction de chiffrement.
- `dechiffre.py` : implémentation de la fonction de déchiffrement.
- `test_chiffrement.py` : tests unitaires du chiffrement.
- `test_dechiffrement.py` : tests unitaires du déchiffrement.

## 7. Validation et gestion des erreurs

Le programme accepte uniquement les lettres majuscules de A à Z.

Les espaces, chiffres, signes de ponctuation et lettres accentuées ne sont pas acceptés.

Les textes invalides déclenchent une exception `ValueError`.

Le modulo 26 permet de gérer le retour au début de l'alphabet lorsque le calcul dépasse ses limites.

## 8. Tests

Les tests unitaires permettent de vérifier :

- Le traitement d'une seule lettre.
- Le traitement de plusieurs lettres.
- Les lettres répétées.
- Les mots complets.
- Le retour cyclique de l'alphabet grâce au modulo.
- Le traitement d'un texte vide.
- Le rejet des caractères invalides.

La validation globale du projet doit vérifier que le déchiffrement permet de retrouver exactement le texte original.

## 9. Méthodologie de travail

Le travail est organisé autour de plusieurs étapes :

1. Compréhension des consignes et du mécanisme de chiffrement.
2. Définition des règles et des formules mathématiques.
3. Implémentation du chiffrement.
4. Développement du déchiffrement.
5. Création et exécution des tests unitaires.
6. Vérification de la réversibilité.
7. Gestion des versions avec Git et GitHub.
8. Revue du code et intégration après validation.

## 10. Limites et améliorations possibles

La méthode est conçue dans un objectif pédagogique pour comprendre les mécanismes de chiffrement réversible.

Elle ne constitue pas un système de chiffrement sécurisé pour protéger des informations sensibles dans un environnement réel.

Parmi les améliorations possibles :

- Centraliser les règles communes dans un module partagé.
- Réduire la duplication du code.
- Ajouter une meilleure gestion des entrées utilisateur.
- Étendre les tests à d'autres cas particuliers.

## 11. Conclusion

Cet exercice permet de mettre en pratique les notions d'algorithmique, de programmation Python, de modularité, de tests unitaires et de collaboration avec Git et GitHub.

La méthode « La mémoire des lettres » repose sur un décalage évolutif dont le calcul dépend de la position et de la mémoire des lettres originales.

Le chiffrement et le déchiffrement doivent fonctionner ensemble afin de garantir la réversibilité du mécanisme.