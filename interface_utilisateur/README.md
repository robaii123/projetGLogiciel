# README.md - Interface Utilisateur

## Description

Ce projet représente une interface utilisateur pour la gestion d'itinéraires. Il est développé en Java avec JavaFX et Maven pour la gestion des dépendances et la compilation.

## Structure du Projet

src/main/java/com/nissrine/itineraire/ : Fichiers source Java
src/main/resources/icons/ : Icônes utilisées dans l'interface
bin/ : Fichiers compilés
target/ : Fichiers générés par Maven
pom.xml : Fichier de configuration Maven

## Prérequis

Java 17 ou plus
Maven installé sur votre machine
JavaFX configuré avec Maven

## Installation

1. Clonez le dépôt :

```bash
git clone https://moule.informatique.univ-paris-diderot.fr/projetglogiciel/projetglogiciel.git
```

2. Accédez au répertoire du projet :

```bash
cd interface_utilisateur
```

3. Installez les dépendances :

```bash
mvn clean install
```

4. Exécution de l'Application

Pour lancer l'interface utilisateur, utilisez la commande suivante :

```bash
mvn javafx:run
```

## Fonctionnalités

Chargement d'itinéraires
Visualisation sur une carte
Gestion des trajets et étapes
Interface graphique interactive avec JavaFX

## Configuration

Pour modifier les paramètres de l'application, éditez le fichier :
src/main/resources/application.properties

## Auteurs

Nissrine ELABJANI