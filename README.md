# Leboncoin – Test technique Android

Application Android qui affiche une liste d'albums
([`technical-test.json`](https://leboncoin.github.io/android-technical-test/technical-test.json)),
disponible hors-ligne, avec un écran de détail et des favoris persistés en local.

> Énoncé d'origine : [leboncoin/android-technical-test](https://github.com/leboncoin/android-technical-test)

## Sommaire

1. [Lancer le projet](#lancer-le-projet)
2. [Fonctionnalités](#fonctionnalités)
3. [Bugs et pièges corrigés](#bugs-et-pièges-corrigés)
4. [Architecture](#architecture)
5. [Choix des librairies](#choix-des-librairies)
6. [Patterns appliqués](#patterns-appliqués)
7. [Changements de configuration](#changements-de-configuration)
8. [Performances](#performances)
9. [Tests](#tests)
10. [Évolutions prévues (roadmap)](#évolutions-prévues-roadmap)

## Lancer le projet

- Dernière version stable d'Android Studio, `minSdk 24`, `compileSdk`/`targetSdk 36`.
- **JDK du Gradle daemon : 17 à 23** (Gradle 8.11.1 ne supporte pas Java 25, qui est le JDK embarqué
  par défaut dans les versions récentes d'Android Studio : *Settings › Build Tools › Gradle › Gradle JDK*).

```bash
./gradlew assembleDebug   # APK de debug
./gradlew test            # tous les tests unitaires (JVM, aucun appareil nécessaire)
```

## Fonctionnalités

| | |
|---|---|
| **Liste** | 5 000 albums, pull-to-refresh, états chargement / vide / erreur avec bouton « Réessayer » |
| **Hors-ligne** | Les albums sont en base locale : disponibles sans réseau et après redémarrage. En cas d'échec réseau avec des données en cache, la liste reste affichée et une snackbar propose de réessayer |
| **Favoris** | Bouton cœur sur la liste et le détail, persistés en local, conservés à chaque rafraîchissement |
| **Détail** | Grande image (la miniature déjà en mémoire sert de placeholder), titre, numéros, favori. Fonctionne hors-ligne |
| **Divers** | Thème clair / sombre, textes en anglais et en français, labels d'accessibilité |

## Bugs et pièges corrigés

Chaque correction fait l'objet d'un commit dédié, avant toute refonte, pour qu'elle reste lisible
dans l'historique.

| # | Problème | Conséquence | Correction |
|---|---|---|---|
| 1 | `compileSdk 35` alors que `core-ktx 1.17` / `activity 1.11` exigent 36 | **Le projet ne compilait pas** | `compileSdk 36` |
| 2 | URL `static.leboncoin.fr/...` (mise à jour dans le README d'origine, pas dans le code) | **Liste toujours vide**, erreur avalée en silence | Nouvelle URL, base URL dans `BuildConfig` |
| 3 | `AlbumsViewModelTest` ne compilait pas (mauvais constructeur, `.value` sur un `SharedFlow`) | **Aucun test exécutable** | Test réécrit, puis vraie suite de tests |
| 4 | `GlobalScope.launch` dans le ViewModel | Coroutines jamais annulées, fuites | `viewModelScope` |
| 5 | `MutableSharedFlow` sans replay + `LaunchedEffect(Unit) { loadAlbums() }` | **Re-téléchargement de 1,1 Mo à chaque rotation**, valeur perdue si émise avant l'abonnement | `StateFlow`, chargement dans `init` |
| 6 | `catch (_: Exception) { /* TODO */ }` | Erreurs invisibles, `CancellationException` avalée | Erreurs typées (`RefreshResult`), états d'UI dédiés, annulation relancée |
| 7 | Condition de log inversée `if (!BuildConfig.DEBUG)` | Corps HTTP loggés **en release** (fuite de données), rien en debug | Logs `BASIC` en debug uniquement |
| 8 | `DetailsActivity` `exported="true"` avec `MAIN/LAUNCHER` | **Deuxième icône** dans le launcher, écran lançable par n'importe quelle app | Activité supprimée au profit de la navigation Compose |
| 9 | `AnalyticsHelper` (singleton) garde le `Context` de l'Activity | **Fuite mémoire** à chaque rotation | `@ApplicationContext` injecté |
| 10 | `modifier = modifier` passé à l'image dans `AlbumItem` | Padding/taille de la carte appliqués deux fois à l'image | `Modifier` neuf |
| 11 | Le clic ne transmettait aucun identifiant à l'écran de détail | Détail impossible à implémenter | Route type-safe `AlbumDetailDestination(albumId)` |
| 12 | `dependencies {}` imbriqué dans `android {}`, `consumer-rules.pro` inexistant, plugin KSP inutilisé, dépendances « Useless » | Configuration Gradle trompeuse | Nettoyage |
| 13 | `collectAsStateWithLifecycle` utilisé sans déclarer `lifecycle-runtime-compose` | Compile uniquement grâce à une dépendance transitive de Spark | Dépendance explicite |
| 14 | `ImageRequest` + header recréés à chaque recomposition | Allocations inutiles en scroll | `ImageLoader` global, requête `remember` |
| 15 | `isMinifyEnabled = false` en release, textes en dur, `.gitignore` corrompu (1re ligne) | Pas « production-ready » | R8 + shrink, ressources traduites, `.gitignore` corrigé |

À noter aussi : `DefaultSparkExceptionHandler` de Spark **lève une exception** si une image Spark
n'a pas de taille définie. Les images utilisent donc Coil avec des contraintes explicites.

## Architecture

Clean Architecture en **3 modules**, un par couche :

```
┌──────────────────────── :app (présentation) ────────────────────────┐
│ Compose + Spark · ViewModels (StateFlow<UiState>) · Navigation · Hilt │
└──────────────────────────────┬──────────────────────────────────────┘
                               │ dépend de
┌──────────────────────── :domain (Kotlin pur) ───────────────────────┐
│ Album · RefreshResult/DataError · AlbumRepository (interface) · UseCases │
└──────────────────────────────▲──────────────────────────────────────┘
                               │ implémente
┌──────────────────────── :data ──────────────────────────────────────┐
│ OfflineFirstAlbumRepository · Room (albums + favoris) · Retrofit     │
└─────────────────────────────────────────────────────────────────────┘
```

- **`:domain` ne dépend d'aucune librairie Android** : il ne connaît ni Room, ni Retrofit, ni Compose.
  Les règles métier y sont testables sur la JVM.
- **Inversion de dépendance** : `:data` implémente `AlbumRepository` défini dans `:domain`. L'UI ne
  manipule jamais de DTO réseau ni d'entité Room (mappers dédiés).
- `:app` dépend de `:data` uniquement pour que Hilt assemble le graphe ; le code de l'UI n'en importe rien
  (les classes de `:data` sont `internal`).

### Flux de données (offline-first)

```
            observe (Flow)                 refresh()
UI ◄── ViewModel ◄── UseCase ◄── Repository ◄── Room ◄── replaceAll() ◄── Retrofit
                                     │                         (transaction)
                                     └── favoris : table séparée, jointure à la lecture
```

1. L'UI observe **uniquement Room** (*single source of truth*).
2. Le réseau ne sert qu'à rafraîchir la base, dans **une seule transaction** : pas d'état vide
   intermédiaire, et les albums supprimés côté serveur disparaissent.
3. Les **favoris sont dans leur propre table** (sans clé étrangère) et joints à la lecture : un
   rafraîchissement ne les efface jamais et la liste se met à jour dès qu'un favori change.
4. Le repository ne lève jamais d'exception (hors annulation) : `IOException` → `NETWORK`,
   HTTP / JSON invalide → `SERVER`, reste → `UNKNOWN` (loggé).

### Pourquoi 3 modules et pas davantage ?

Le découpage par couche montre la Clean Architecture sans complexité inutile pour une app de deux écrans.
Le passage à des modules par feature (`:feature:albums`, `:feature:detail`, `:core:ui`…) avec des
*convention plugins* Gradle est planifié dans la roadmap, quand la taille de l'app ou de l'équipe le justifiera.

## Choix des librairies

| Besoin | Choix | Pourquoi |
|---|---|---|
| UI | **Jetpack Compose + Spark** | Spark est le design system d'Adevinta, déjà présent : composants et tokens cohérents avec l'écosystème leboncoin |
| Injection | **Hilt** | Standard Android, graphe **vérifié à la compilation** (une dépendance manquante casse le build, pas l'app), intégration `ViewModel` / Navigation, *assisted injection* |
| Persistance | **Room** | Requêtes SQL vérifiées à la compilation, `Flow` réactifs, transactions, schéma exporté pour des migrations relisibles |
| Réseau | **Retrofit + OkHttp + kotlinx.serialization** | Déjà en place ; passage au convertisseur officiel de Retrofit (celui de JakeWharton est déprécié). Pas de réflexion pour la sérialisation |
| Images | **Coil 3** | Pensé pour Compose et les coroutines ; `ImageLoader` global branché sur le même `OkHttpClient` que l'API |
| Navigation | **Navigation Compose (routes type-safe)** | Une seule Activity, arguments typés via `@Serializable`, back stack restauré après la mort du process |
| Asynchrone | **Coroutines + Flow** | `StateFlow` pour l'état d'écran, `Flow` Room pour la réactivité |
| Tests | **JUnit4, coroutines-test, Turbine, Robolectric, MockWebServer** | Tests rapides sur JVM, y compris les vraies requêtes SQL (Robolectric) et la couche HTTP (MockWebServer) |

**Versions** : la chaîne d'outils fournie (AGP 8.10, Kotlin 2.2.10, Spark 1.4) a été conservée et les
nouvelles librairies choisies compatibles avec elle. La montée de version (AGP 9, Kotlin 2.5, Spark 5…)
change des API et fera l'objet d'une migration dédiée (voir roadmap) plutôt que d'être mélangée au reste.

## Patterns appliqués

- **Clean Architecture** (couches domain / data / présentation, règle de dépendance).
- **MVVM + flux de données unidirectionnel** : l'écran reçoit un `UiState` immuable et remonte des
  événements ; composables *stateful* (`AlbumsRoute`) / *stateless* (`AlbumsScreen`) pour la testabilité.
- **Repository offline-first** avec **single source of truth**.
- **UseCases** (`ObserveAlbums`, `ObserveAlbum`, `RefreshAlbums`, `SetFavorite`) : un point d'entrée
  métier par action, les ViewModels ne dépendent pas du repository.
- **États d'écran en `sealed interface`** (`Loading`, `Empty`, `Error`, `Content`) : tous les cas sont
  traités, vérifiés par le compilateur.
- **Résultat typé** (`RefreshResult` / `DataError`) plutôt que des exceptions qui traversent les couches.
- **Injection de dépendances** (Hilt), dont l'*assisted injection* pour passer l'id au ViewModel de détail.
- **Mapper** entre DTO, entité et modèle de domaine.

## Changements de configuration

| Situation | Comportement |
|---|---|
| Rotation, changement de thème/langue | Le `ViewModel` survit, l'état est dans un `StateFlow` : **aucun rechargement réseau**, position de scroll conservée par `LazyColumn` |
| Snackbar d'erreur pendant une rotation | L'erreur fait partie de l'état et n'est effacée qu'une fois affichée : elle n'est pas perdue |
| Mort du process | L'id de l'album est dans la route de navigation (restaurée avec le back stack), les données sont relues depuis Room |
| Redémarrage sans réseau | Les albums et favoris sont relus depuis Room |
| Analytics | Les écrans sont tracés depuis les ViewModels : une rotation ne compte pas comme une nouvelle vue |

## Performances

- `LazyColumn` avec `key` et `contentType` stables.
- Mapping des 5 000 éléments sur `Dispatchers.Default` (injecté), jamais sur le thread principal.
- Remplacement du cache en une transaction (une seule émission vers l'UI).
- Un seul `OkHttpClient` partagé par l'API et Coil (pool de connexions commun), créé à la première
  image et pas au démarrage (`dagger.Lazy`).
- La miniature de la liste est mise en cache mémoire sous une clé stable et réutilisée comme placeholder
  du détail : l'image s'affiche instantanément.
- Pas de rechargement réseau à la rotation, `stateIn(WhileSubscribed(5_000))` pour arrêter la collecte
  quand l'app est en arrière-plan.
- Release : R8 (minification) et suppression des ressources inutilisées : APK de 34,7 Mo en debug,
  **2,4 Mo en release**.

## Tests

`./gradlew test` lance toute la suite (**38 tests**), sur la JVM.

| Module | Classe | Ce qui est vérifié |
|---|---|---|
| `:app` | `AlbumsViewModelTest` | Chargement, succès, cache affiché pendant le refresh, erreur sans cache, erreur avec cache (snackbar), retry, état vide, **un seul chargement malgré les ré-abonnements (rotation)**, refresh concurrent ignoré, favoris, analytics |
| `:app` | `AlbumDetailViewModelTest` | Album lu en local, album introuvable, bascule favori, analytics |
| `:data` | `OfflineFirstAlbumRepositoryTest` | Stockage et mapping, favoris conservés au refresh, cache conservé en cas d'échec, mapping de chaque type d'erreur, propagation de l'annulation |
| `:data` | `AlbumDaoTest` (Robolectric) | Vraies requêtes SQL : tri, remplacement du cache, jointure des favoris |
| `:data` | `AlbumApiServiceTest` (MockWebServer) | Chemin de l'endpoint (aurait détecté le bug d'URL), parsing, champs inconnus ignorés |
| `:domain` | `*UseCaseTest` (4 classes) | Chaque UseCase délègue au repository : albums observés, album par id (et inconnu → `null`), résultat du refresh, changement de favori |

Les fakes (`FakeAlbumRepository`, `FakeLocalStore`…) sont préférés aux mocks : ils testent un
comportement plutôt que des appels, et restent lisibles.

Vérifié aussi manuellement sur émulateur (API 34), en debug **et en release minifiée par R8** :
liste, favori, détail, rotation, puis redémarrage en mode avion (albums et favoris présents,
snackbar « Pas de connexion » avec « Réessayer »).

## Évolutions prévues (roadmap)

Priorisées par rapport valeur / risque :

**Court terme (prochaines itérations)**
1. **CI GitHub Actions** : build, tests unitaires, Android Lint, ktlint/detekt à chaque PR.
2. **Tests d'UI Compose** et **tests de capture d'écran** (Roborazzi) pour les états des écrans.
3. **Filtre « Mes favoris »** et **recherche** sur le titre (requêtes Room, l'UI est déjà réactive).
4. **Migration de la chaîne d'outils** (AGP 9, Kotlin 2.5, Spark 5, BOM Compose) dans une PR isolée.

**Moyen terme**
5. **Synchronisation en arrière-plan** (WorkManager) et requêtes conditionnelles (`ETag`) pour ne
   pas re-télécharger 1,1 Mo inchangé.
6. **Paging 3** (Room + RemoteMediator) si le volume grandit au-delà de quelques milliers d'éléments
   ou si l'API devient paginée.
7. **Baseline Profiles + Macrobenchmark** pour le démarrage et le scroll.
8. **Layouts adaptatifs** (liste-détail côte à côte sur tablette et pliable).

**Long terme**
9. **Modularisation par feature** (`:feature:*`, `:core:*`) avec *convention plugins* Gradle, quand
   plusieurs équipes travailleront sur l'app.
10. **Analytics et crash reporting réels** derrière l'interface `AnalyticsHelper` existante (seule
    l'implémentation change).
11. Favoris synchronisés avec le compte utilisateur (nécessite une API) : le repository est déjà le
    seul point à modifier.
