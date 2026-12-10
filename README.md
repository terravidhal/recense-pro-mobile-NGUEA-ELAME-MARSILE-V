# Recense Pro — App Android (TP2)

Application Android native (Java) qui consomme l'API REST du TP1 (`recense-pro`) pour
permettre à un agent de recensement de créer, consulter, modifier et supprimer des
personnes recensées, directement depuis un téléphone.

## Sommaire

- [Notes de configuration](#notes-de-configuration)
- [Prérequis](#prérequis)
- [Installation et lancement](#installation-et-lancement)
- [Structure du projet](#structure-du-projet)
- [Écrans de l'application](#écrans-de-lapplication)
- [Scénarios de test manuels](#scénarios-de-test-manuels)
- [Vidéo de démonstration](#vidéo-de-démonstration)
- [Note de recherche : et avec MVVM ?](#note-de-recherche--et-avec-mvvm-)
- [Livrables](#livrables)
- [Dépannage](#dépannage)

## Notes de configuration

Quelques écarts volontaires par rapport à l'énoncé, sans impact sur le fonctionnement :

- **Build configuration en Kotlin DSL** (`build.gradle.kts`, `settings.gradle.kts`),
  conformément au paramètre demandé par le TP.
- **5 écrans** (4 exigés + `StatsActivity`, écran bonus du travail personnel).
- L'API du TP1 tourne sur le **port 8009**.

## Prérequis

- **Android Studio** avec le SDK configuré (API 34/35/36), et un **AVD** fonctionnel (testé
  avec l'AVD `Medium_Phone`, Android 15 / API 35).
- **L'API du TP1 (`recense-pro`) et MySQL démarrés** (`docker compose up -d` puis
  `./mvnw.cmd spring-boot:run` dans le dossier `recense-pro`), sur le port **8009**.

## Installation et lancement

1. Démarrer l'API du TP1 (voir son propre README) — vérifier qu'elle répond bien sur
   `http://localhost:8009/api/v1/persons`.
2. Démarrer l'émulateur (Android Studio → Device Manager → lancer `Medium_Phone`), ou
   brancher un téléphone physique en mode débogage USB.
3. Ouvrir ce dossier dans Android Studio et cliquer sur ▶ Run (ou `gradle installDebug`).

- **Émulateur** : l'app contacte l'API via `http://10.0.2.2:8009/` (adresse spéciale qui
  redirige vers le `localhost` de la machine hôte). Rien à configurer.
- **Téléphone physique** : remplacer `10.0.2.2` par l'adresse IP locale du PC dans
  `RetrofitClient.java`, et s'assurer que le téléphone et le PC sont sur le même réseau
  Wi-Fi (pare-feu Windows autorisant le port 8009).

## Structure du projet

```
recense-pro-mobile/
├── build.gradle.kts / settings.gradle.kts / gradle.properties
├── local.properties           # Chemin du SDK Android (non versionné)
├── docs/
│   ├── screenshots/            # Captures des 5 écrans
│   └── demo-recensement.mp4    # Vidéo de démonstration
└── app/
    ├── build.gradle.kts        # Dépendances (Retrofit, Gson, RecyclerView...)
    └── src/main/
        ├── AndroidManifest.xml # Écrans (Activity) et permissions
        ├── res/                # Layouts XML, strings, couleurs, thèmes
        └── java/com/recensepro/mobile/
            ├── model/      # POJO Gson, miroirs des DTO de l'API
            ├── network/    # ApiService (Retrofit), RetrofitClient, ApiErrorUtils
            ├── adapter/    # Adapters RecyclerView (listes personnes / localisations)
            └── ui/         # Les 5 écrans (Activity) + leur logique
```

## Écrans de l'application

| Écran (Activity) | Rôle |
|---|---|
| `MainActivity` | Liste des personnes recensées + recherche par nom, accès aux 2 autres écrans |
| `FormActivity` | Formulaire de recensement (création **et** modification) |
| `DetailActivity` | Détail d'une personne, boutons Modifier / Supprimer |
| `LocalisationActivity` | Liste des localisations + ajout + suppression (refusée si habitée, comme côté API) |
| `StatsActivity` *(travail personnel)* | Nombre de personnes recensées, par région |

### Captures d'écran

| `MainActivity` | `FormActivity` |
|---|---|
| ![Écran principal](docs/screenshots/01_main.png) | ![Formulaire](docs/screenshots/02_form.png) |

| `DetailActivity` | `LocalisationActivity` |
|---|---|
| ![Détail](docs/screenshots/03_detail.png) | ![Localisations](docs/screenshots/04_localisations.png) |

| `StatsActivity` *(bonus)* |
|---|
| ![Statistiques](docs/screenshots/05_stats.png) |

## Scénarios de test manuels

Tous les scénarios ci-dessous ont été rejoués à la main sur l'émulateur `Medium_Phone`
(API 35), app connectée à l'API réelle du TP1 (MySQL via Docker) — pas de mock.

| # | Scénario | Résultat observé |
|---|---|---|
| 1 | Créer une personne avec tous les champs valides (formulaire complet : identité, date de naissance via le `DatePickerDialog`, sexe, téléphone, situation matrimoniale, région/département/arrondissement/quartier) | Toast *"Personne recensée avec succès"*, retour automatique sur `MainActivity`, la personne apparaît immédiatement dans la liste |
| 2 | Ouvrir le détail d'une personne recensée | Tous les champs affichés correctement, y compris l'**âge calculé côté API** à partir de la date de naissance |
| 3 | Rechercher une personne par une partie de son nom (insensible à la casse) | La liste se filtre correctement sur `MainActivity` |
| 4 | Soumettre le formulaire avec des champs obligatoires vides (ex. arrondissement/quartier non remplis) | Aucun appel réseau déclenché : chaque champ fautif affiche son erreur **in-line** via `EditText.setError(...)` (icône rouge), conformément au travail personnel demandé |
| 5 | Créer une personne avec un **CNI déjà utilisé** | L'API renvoie 409, le message exact de l'API remonte dans un Toast : *"Cette personne est déjà recensée (CNI ...)"* ; le formulaire reste ouvert, aucune donnée perdue |
| 6 | Créer une personne avec un **téléphone mal formé** (ex. ne commençant pas par 6, ou n'ayant pas 9 chiffres) | Erreur affichée directement sur le champ Téléphone (`setError`), avant même l'appel réseau |
| 7 | Modifier une personne existante (bouton "Modifier" depuis `DetailActivity`) | Formulaire pré-rempli avec les valeurs actuelles, titre "Modifier la personne" ; après enregistrement, retour sur `DetailActivity` qui recharge automatiquement les données à jour depuis l'API |
| 8 | Supprimer une personne (bouton "Supprimer" + confirmation) | Boîte de dialogue de confirmation avant toute suppression ; une fois confirmée, suppression effective et retour sur la liste |
| 9 | Supprimer une localisation **habitée** (des personnes y sont recensées) | L'API refuse (400), message *"Impossible de supprimer : des personnes sont recensées dans cette localisation"* remonté tel quel via un Toast, la localisation reste dans la liste |
| 10 | Ajouter puis supprimer une localisation **non habitée** | Ajout confirmé (apparaît en tête de liste), suppression confirmée par dialogue puis effective (disparaît de la liste) |
| 11 *(bonus)* | Ouvrir l'écran Statistiques | Les 10 régions du Cameroun s'affichent, triées par nombre décroissant de personnes recensées, chaque compteur venant d'un appel `GET /persons/region/{region}/count` séparé |

## Vidéo de démonstration

`docs/demo-recensement.mp4` (2 min 14, sous la limite de 3 minutes), enregistrée sur
l'émulateur `Medium_Phone` avec `adb shell screenrecord`, contre l'API réelle (MySQL via
Docker) : montre un recensement complet de bout en bout (formulaire rempli, personne
créée et visible dans la liste), une tentative de recensement avec un **CNI déjà utilisé**
(erreur 409 affichée telle que renvoyée par l'API), puis la **suppression** de cette
personne avec confirmation.

## Note de recherche : et avec MVVM ?

Ce projet suit une architecture simple où chaque `Activity` fait à la fois l'affichage
**et** la logique (appels réseau, validation) — lisible pour un projet de cette taille,
mais la classe grossit vite et mélange deux responsabilités différentes.

**MVVM** (Model-View-ViewModel) sépare ça en trois couches :
- **Model** : les données et l'accès réseau (ici, `model/` + `network/` — déjà séparés).
- **View** : l'`Activity`/`Fragment`, qui ne fait QUE afficher ce qu'on lui donne et
  transmettre les clics — plus aucun appel réseau dedans.
- **ViewModel** : fait le travail entre les deux (appelle le réseau, applique la logique),
  et **survit** aux rotations d'écran/changements de configuration (contrairement à
  l'Activity, détruite et recréée à chaque rotation) grâce à la classe
  `androidx.lifecycle.ViewModel`. La View observe le ViewModel via `LiveData` ou
  `StateFlow` : dès que la donnée change, la vue se met à jour automatiquement.

Pour ce projet, MVVM apporterait surtout : des `Activity` plus courtes et plus faciles à
tester (le ViewModel se teste sans UI, comme un service), et la préservation de l'état
lors d'une rotation d'écran (ici, une rotation refait l'appel réseau depuis zéro — pas
grave pour un TP, mais à éviter en production). Le compromis : plus de classes et une
courbe d'apprentissage (LiveData/StateFlow), ce qui n'était pas justifié pour la taille de
ce TP.

## Livrables

- Code source complet (`app/src/`).
- Ce `README.md`, avec captures des 5 écrans et résultats des 11 scénarios de test.
- Vidéo de démonstration : `docs/demo-recensement.mp4`.

## Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| `Failed to connect to /10.0.2.2:8009` | L'API du TP1 n'est pas démarrée, ou tourne sur un autre port | Vérifier `docker ps` + relancer `mvnw spring-boot:run` dans `recense-pro` |
| Écran noir au lancement de l'émulateur | L'écran est juste en veille, pas un bug | `adb shell input keyevent KEYCODE_WAKEUP`, ou cliquer dans la fenêtre de l'émulateur |
| `INSTALL_FAILED_INSUFFICIENT_STORAGE` ou build très lent | Mémoire système insuffisante (plusieurs IDE/émulateurs ouverts) | Fermer les applications inutiles avant de lancer un build Gradle |
