# Mon Atelier

Carnet d'atelier numérique pour couturiers : clients, mesures, commandes et paiements, sans connexion internet.

**Pile :** Kotlin, Jetpack Compose, Material 3, Room, Hilt, DataStore, Navigation Compose.

## Lancer le projet

1. Ouvrir le dossier dans Android Studio (JDK 17).
2. Laisser la synchronisation Gradle télécharger les dépendances.
3. Lancer la configuration `app` sur un téléphone ou un émulateur (Android 7 ou plus).

En ligne de commande : `./gradlew testDebugUnitTest assembleDebug`

## Organisation

```
domain/   règles métier en Kotlin pur, testées
data/     Room, DataStore, images
di/       modules Hilt
ui/       un dossier par fonctionnalité
```

## État

| Élément | État |
|---|---|
| Schéma Room de la V1, règles métier | Fait |
| Démarrage en deux écrans | Fait |
| Clients : liste, recherche, création, fiche, appel et WhatsApp | Fait |
| Modification d'un client et de son modèle de mesures | À faire |
| Fiches de mesures datées | À faire |
| Commandes, paiements, grille tarifaire | À faire |
| Accueil et Pilotage | Affichage fait, se remplira avec les commandes |
| Vocal, catalogue, tâches, sauvegarde, rappels | À faire |

## Avant la publication

- Exécuter l'application une première fois pour générer `app/schemas/`, puis versionner ce dossier.
- Ajouter les tests Room (instrumentés) et les tests de migration.
# Atelier-couture
