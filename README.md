# Projet de GLA
Version 2025


# Lien de la vidéo
https://youtu.be/KqImFKuw-Ps?feature=shared


# Application de Calcul d'Itinéraire : IDFM Navigator

## Description
Ce projet est un logiciel de planification d'itinéraire urbain développé en Java dans le cadre du module de Génie Logiciel Avancé. Il permet de lire une carte des transports et, en fournissant les coordonnées GPS de départ et d'arrivée, calcule le trajet le plus court en termes de temps ou de distance.

## Fonctionnalités
- Lecture du réseau de transport depuis un fichier CSV.
- Affichage des lignes de transport avec embranchements.
- Consultation des horaires de passage pour une station donnée.
- Calcul de trajet optimisé (en temps et/ou distance) entre deux stations.
- Prise en compte des déplacements à pied lorsque nécessaire.
- Réaction en temps réel aux changements de données.

## Technologies Utilisées
- **Langage de programmation** : Java (version 17+)
- **Gestionnaire de dépendances et build** : Maven
- **Interface graphique** : JavaFX
- **Format de données** : CSV (pour les cartes et horaires)
- **Algorithme de calcul d'itinéraire** : Dijkstra / A* (pour le plus court chemin)


## Installation

### Prérequis
Avant de commencer, assurez-vous d'avoir installé :
- **Java Development Kit (JDK) 17+**
- **Maven** (https://maven.apache.org/install.html)
- **Git** 

### Commandes d'installation
1. Clonez le dépôt GitHub :
```bash
git clone https://github.com/votre-utilisateur/votre-projet.git
cd votre-projet
```
2. Nettoyez et compilez le projet :
```bash
mvn clean install
```
3. Lancez l'application :
```bash
mvn javafx:run
```
L'application se lance avec une interface graphique permettant de sélectionner les points de départ et d'arrivée. Vous pouvez également afficher les horaires et les lignes depuis le menu principal.

## Tests

Lancer les tests unitaires pour vérifier le bon fonctionnement de l'application :
```bash
mvn test
```
## Formats de Données

### Format des Fichiers CSV (Cartes)
Chaque ligne du fichier représente une section entre deux arrêts consécutifs :

ligne; direction; arrêt1; coordonnées1; arrêt2; coordonnées2; temps; distance;

#### Exemple :
```bash
B; 0; Jeanne d'Arc; 43.60887,1.44544; Jean Jaurès; 43.60573,1.44883; 1:42; 2.43;
```

## Format des Fichiers CSV (Horaires)
Chaque ligne contient le numéro de ligne, la séquence de bifurcation, le terminus et l'heure de départ :

ligne; [bifurcation1, bifurcation2, bifurcation3]; terminus; heure;

### Exemple :
```bash
B; [2,1,3]; Borderouge; 7:00;

video youtube
https://youtu.be/ttUVmz_N28M
```

## Auteurs
- Salma FERDOUS
- Rababe ZIDANI
- Nissrine ELABJANI
- Ahmed BENLAFQIH
- Oumaima BERKANI
- Imane HIBAOUI
- Ouassama ROBAII                   
