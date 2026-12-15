# API RPG

Projet de synthèse du cours Architecture de logiciel (420-310-MV).

Cette API permet de créer un compte, de se connecter, de créer des héros, de créer ou rejoindre un lobby et de lancer une partie.

## Prérequis

- Java 21
- Maven
- Extension REST Client sur VS Code

## Lancer le projet

Ouvrir le terminal dans le dossier du projet et exécuter :

```bash
mvn compile exec:java
```

Le serveur est accessible sur http://localhost:8080

## Tests

Pour lancer tous les tests :

```bash
mvn clean verify
```

Pour tester les requêtes manuellement, ouvrir le fichier `requests.http` et exécuter les requêtes dans l'ordre de 01 à 21 avec REST Client.

## Stockage

Les données sont stockées en mémoire et sont supprimées à l'arrêt du serveur.
## Arrêter le serveur

Appuyer sur Entrée dans le terminal pour arrêter le serveur.
