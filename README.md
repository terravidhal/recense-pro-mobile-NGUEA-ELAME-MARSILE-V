# Recense Pro — App Android (TP2)

Application Android native (Java) qui consomme l'API REST du TP1 (`recense-pro`) pour
permettre à un agent de recensement de créer, consulter, modifier et supprimer des
personnes recensées, directement depuis un téléphone.

> Comme pour le TP1, ce README explique aussi bien **comment lancer le projet** que
> **comment il est construit**, en vulgarisant les notions Android (nouvelles pour
> quelqu'un qui vient du web).

## Sommaire

- [Stack et différences avec l'énoncé du TP](#stack-et-différences-avec-lénoncé-du-tp)
- [Prérequis](#prérequis)
- [Installation et lancement](#installation-et-lancement)
- [Structure du projet](#structure-du-projet)
- [Concepts Android expliqués](#concepts-android-expliqués)
- [Écrans de l'application](#écrans-de-lapplication)
- [Scénarios de test manuels](#scénarios-de-test-manuels)
- [Vidéo de démonstration](#vidéo-de-démonstration)
- [Note de recherche : et avec MVVM ?](#note-de-recherche--et-avec-mvvm-)
- [Dépannage](#dépannage)

## Stack et différences avec l'énoncé du TP

| Choix du TP (énoncé) | Choix réel de ce dépôt | Pourquoi |
|---|---|---|
| Création via l'assistant Android Studio | **Fichiers Gradle écrits à la main** (`build.gradle.kts`, `settings.gradle.kts`...) | Même logique que pour `pom.xml` côté TP1 : écrire les fichiers directement est plus rapide, plus reproductible, et évite de dépendre d'un assistant graphique. |
| `gradlew` / `gradlew.bat` (wrapper Gradle) | **Absents pour l'instant** — on utilise directement l'installation Gradle 8.14.3 déjà présente sur la machine (`~/.gradle/wrapper/dists/...`) | La génération du wrapper (`gradle wrapper`) s'est bloquée sur cette machine (mémoire très limitée pendant la session, cf. plus bas). Ouvrir le projet dans Android Studio régénère automatiquement un wrapper fonctionnel ; sinon, lancer `gradle wrapper --gradle-version 8.14.3` quand la machine a plus de RAM disponible. |
| 4 écrans minimum | **5 écrans** (le 5e, Statistiques, fait partie du travail personnel) | Cf. barème : travail personnel noté en plus de la base. |

## Prérequis

- **Android Studio** avec le SDK configuré (API 34/35/36 installées), et un **AVD**
  fonctionnel (ce dépôt a été testé avec l'AVD `Medium_Phone`, image Android 15 / API 35).
- **L'API du TP1 (`recense-pro`) et MySQL démarrés** (`docker compose up -d` puis
  `./mvnw.cmd spring-boot:run` dans le dossier `recense-pro`), sur le port **8009**.

## Installation et lancement

1. Démarrer l'API du TP1 (voir son propre README) — vérifier qu'elle répond bien sur
   `http://localhost:8009/api/v1/persons`.
2. Démarrer l'émulateur (Android Studio → Device Manager → lancer `Medium_Phone`), ou
   brancher un téléphone physique en mode débogage USB.
3. Compiler et installer l'app :

```bash
# Depuis ce dossier, avec l'installation Gradle locale (adapter le chemin a la machine) :
"C:\Users\<toi>\.gradle\wrapper\dists\gradle-8.14.3-bin\<hash>\gradle-8.14.3\bin\gradle.bat" installDebug

# Ou, plus simple : ouvrir ce dossier dans Android Studio et cliquer sur ▶ Run.
```

- **Émulateur** : l'app contacte l'API via `http://10.0.2.2:8009/` — adresse spéciale qui
  redirige vers le `localhost` de la machine hôte (ton PC). Rien à configurer.
- **Téléphone physique** : remplacer `10.0.2.2` par l'adresse IP locale du PC (ex.
  `192.168.1.42`) dans `RetrofitClient.java`, et s'assurer que le téléphone et le PC sont
  sur le même réseau Wi-Fi (le pare-feu Windows doit aussi autoriser le port 8009).

## Structure du projet

```
recense-pro-mobile/
├── build.gradle.kts / settings.gradle.kts / gradle.properties   # Config Gradle (equivalent package.json), en Kotlin DSL
├── local.properties           # Chemin du SDK Android sur CETTE machine (non versionne)
└── app/
    ├── build.gradle.kts        # Dependances du module app (Retrofit, Gson, RecyclerView...)
    └── src/main/
        ├── AndroidManifest.xml # Declare les ecrans (Activity) et permissions (ex. INTERNET)
        ├── res/                # Layouts XML (vues), strings, couleurs, themes, icone
        └── java/com/recensepro/mobile/
            ├── model/      # POJO Gson, miroirs des DTO de l'API (Person, Localisation...)
            ├── network/    # ApiService (interface Retrofit), RetrofitClient (singleton), ApiErrorUtils
            ├── adapter/    # Adapters RecyclerView (listes personnes / localisations)
            └── ui/         # Les 5 ecrans (Activity) + leur logique
```

### Rôle de chaque couche (pour quelqu'un qui vient du web)

| Couche Android | Équivalent dans ton monde habituel |
|---|---|
| `model` (POJO Gson) | Un type TypeScript généré depuis un schéma, ou un objet validé par Zod côté client |
| `network/ApiService` | Un client généré depuis une spec OpenAPI (exactement celle exposée par Swagger côté TP1), plutôt qu'un `fetch()`/`axios` écrit main |
| `network/RetrofitClient` | Une instance axios configurée une seule fois (baseURL, intercepteurs) et importée partout |
| `adapter` | Un `.map()` qui rend une liste de composants — en plus économe en mémoire car les vues sont recyclées |
| `ui` (Activity) | Une page/route, avec son propre cycle de vie (`onCreate` ~ montage, `onResume` ~ chaque retour sur la page) |

## Concepts Android expliqués

- **Activity** : un écran plein écran avec son propre cycle de vie. `onCreate()` ne
  s'exécute qu'une fois (création de l'écran) ; `onResume()` s'exécute à chaque fois que
  l'écran redevient visible — c'est là qu'on recharge les données qui ont pu changer
  ailleurs (ex. liste des personnes après un ajout).
- **Intent** : le mécanisme pour démarrer un autre écran, avec éventuellement des données
  attachées (`putExtra`/`getXxxExtra`). Comparable à `router.push('/detail?id=...')`, mais
  les données transitent en mémoire (typées), pas dans une URL à parser.
- **Thread UI (thread principal)** : en Android, **le thread qui dessine l'écran est
  aussi celui qui exécute votre code** — si un appel réseau bloquait ce thread, l'app
  gèlerait (et planterait après quelques secondes : `ANR`). C'est pourquoi tous les appels
  Retrofit ici utilisent `.enqueue(...)` (asynchrone, avec callbacks `onResponse`/
  `onFailure`) et jamais `.execute()` (synchrone/bloquant). Le parallèle le plus proche
  côté web : ne jamais faire un appel réseau "bloquant" dans le thread qui gère le rendu —
  sauf qu'en JS l'event loop rend ça naturel, alors qu'en Android il faut explicitement
  choisir la version asynchrone.
- **RecyclerView + Adapter** : affiche une liste en ne gardant en mémoire que les vues
  réellement visibles à l'écran, qu'il "recycle" au scroll au lieu d'en recréer sans
  cesse — un peu comme la virtualisation de liste (`react-window`), mais intégrée nativement.
- **Retrofit + Gson** : Retrofit transforme une interface Java annotée
  (`network/ApiService`) en vrai client HTTP ; Gson convertit automatiquement le JSON
  reçu/envoyé en objets Java (`model/*`), sans code de parsing manuel.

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
| 7 | Modifier une personne existante (bouton "Modifier" depuis `DetailActivity`) | Formulaire pré-rempli avec les valeurs actuelles, titre "Modifier la personne" ; après enregistrement, retour sur `DetailActivity` qui **recharge automatiquement** les données à jour depuis l'API (`onResume`) |
| 8 | Supprimer une personne (bouton "Supprimer" + confirmation) | Boîte de dialogue de confirmation avant toute suppression ; une fois confirmée, suppression effective et retour sur la liste |
| 9 | Supprimer une localisation **habitée** (des personnes y sont recensées) | L'API refuse (400), message *"Impossible de supprimer : des personnes sont recensées dans cette localisation"* remonté tel quel via un Toast, la localisation reste dans la liste |
| 10 | Ajouter puis supprimer une localisation **non habitée** | Ajout confirmé (apparaît en tête de liste), suppression confirmée par dialogue puis effective (disparaît de la liste) |
| 11 *(bonus)* | Ouvrir l'écran Statistiques | Les 10 régions du Cameroun s'affichent, triées par nombre décroissant de personnes recensées, chaque compteur venant d'un appel `GET /persons/region/{region}/count` séparé |

Un bug a été détecté puis corrigé pendant cette session de test : après modification d'une
personne (scénario 7), `DetailActivity` n'actualisait pas l'affichage car le chargement des
données ne se faisait qu'au `onCreate()` de l'écran, jamais rappelé au retour depuis le
formulaire. Correction : déplacement de l'appel réseau dans `onResume()`, qui s'exécute à
chaque fois que l'écran redevient visible (cf. [cycle de vie d'une Activity](#concepts-android-expliqués)).

## Vidéo de démonstration

`docs/demo-recensement.mp4` (2 min 14, sous la limite de 3 minutes), enregistrée sur
l'émulateur `Medium_Phone` avec `adb shell screenrecord`, contre l'API réelle (MySQL via
Docker) : montre un recensement complet de bout en bout (formulaire rempli, personne
créée et visible dans la liste), une tentative de recensement avec un **CNI déjà utilisé**
(erreur 409 affichée telle que renvoyée par l'API), puis la **suppression** de cette
personne avec confirmation.

## Note de recherche : et avec MVVM ?

Ce projet suit une architecture simple où chaque `Activity` fait à la fois l'affichage
**et** la logique (appels réseau, validation). C'est lisible pour un petit projet comme
celui-ci, mais ça pose un problème bien connu côté web aussi : la classe grossit vite et
mélange deux responsabilités différentes.

**MVVM** (Model-View-ViewModel) sépare ça en trois couches :
- **Model** : les données et l'accès réseau (ici, `model/` + `network/` — déjà séparés).
- **View** : l'`Activity`/`Fragment`, qui ne fait QUE afficher ce qu'on lui donne et
  transmettre les clics — plus aucun appel réseau dedans.
- **ViewModel** : fait le travail entre les deux (appelle le réseau, applique la logique),
  et **survit** aux rotations d'écran/changements de configuration (contrairement à
  l'Activity, détruite et recréée à chaque rotation) grâce à la classe
  `androidx.lifecycle.ViewModel`. La View observe le ViewModel via `LiveData` ou
  `StateFlow` : dès que la donnée change, la vue se met à jour automatiquement.

Le parallèle le plus direct côté web : c'est l'idée derrière un hook React personnalisé
(`useFetchPersons()`) qui encapsule l'état et l'appel réseau, pendant que le composant
React reste un simple composant d'affichage — le ViewModel joue le rôle de ce hook, mais
avec un cycle de vie propre à Android.

Pour ce projet, MVVM apporterait surtout : des `Activity` plus courtes et plus faciles à
tester (le ViewModel se teste sans UI, comme un service), et la préservation de l'état
lors d'une rotation d'écran (ici, une rotation refait l'appel réseau depuis zéro — pas
grave pour un TP, mais à éviter en production). Le compromis : plus de classes, une
courbe d'apprentissage (LiveData/StateFlow), ce qui n'était pas justifié pour la taille de
ce TP.

## Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| `Failed to connect to /10.0.2.2:8009` | L'API du TP1 n'est pas démarrée, ou tourne sur un autre port | Vérifier `docker ps` + relancer `mvnw spring-boot:run` dans `recense-pro` |
| Écran noir au lancement de l'émulateur | L'écran est juste en veille, pas un bug | `adb shell input keyevent KEYCODE_WAKEUP`, ou cliquer dans la fenêtre de l'émulateur |
| `INSTALL_FAILED_INSUFFICIENT_STORAGE` ou build très lent | Mémoire système insuffisante (plusieurs IDE/émulateurs ouverts) | Fermer les applications inutiles avant de lancer un build Gradle |
