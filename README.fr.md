<div align="center">

[English](README.md) · **Français**

<img src="docs/icon.svg" width="96" alt="Icône de Défi du Jour" />

# Défi du Jour

**Une appli Android pour avancer un peu chaque jour : tâches, habitudes, pas, et une touche de jeu.**

[![Build](https://github.com/rliu-labs/motivation-app/actions/workflows/apk.yml/badge.svg?branch=main)](https://github.com/rliu-labs/motivation-app/actions/workflows/apk.yml)
[![Dernière version](https://img.shields.io/github/v/release/rliu-labs/motivation-app?label=version)](https://github.com/rliu-labs/motivation-app/releases/latest)
[![Licence : GPL-3.0](https://img.shields.io/badge/licence-GPL--3.0-blue)](LICENSE)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

</div>

Défi du Jour rassemble sur un seul écran ce qui compte dans une journée : les tâches à faire, les habitudes à tenir
et les pas à marcher. Chaque petite victoire se voit tout de suite, et un jour manqué n'efface jamais des semaines d'efforts :
les jours de repos et les gels de série protègent ta série, et rien de ce que tu gagnes n'est repris, sauf si tu actives les pénalités facultatives.

Chaque dimanche, un bilan de la semaine résume tes moments forts et fixe un objectif un peu plus haut pour la semaine suivante ; un calendrier de l'année
et une note quotidienne par habitude t'aident à voir le chemin parcouru.

L'appli fonctionne sur téléphone, tablette et pliable, en portrait comme en paysage, et t'emmène faire un tour du monde illustré.

Pas de compte, pas de publicité, pas de pistage : tes données restent sur ton téléphone. L'appli est en français ou en anglais : choisis la langue dans les paramètres (engrenage de la page Aujourd'hui), ou laisse-la suivre le téléphone.

## Captures d'écran

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/aujourdhui.png" width="200" alt="Écran Aujourd'hui" /><br /><sub>Aujourd'hui</sub></td>
    <td align="center"><img src="docs/screenshots/taches.png" width="200" alt="Liste des tâches" /><br /><sub>Tâches</sub></td>
    <td align="center"><img src="docs/screenshots/detail-tache.png" width="200" alt="Détail d'une tâche" /><br /><sub>Détail d'une tâche</sub></td>
    <td align="center"><img src="docs/screenshots/habitudes.png" width="200" alt="Habitudes et pas" /><br /><sub>Habitudes et pas</sub></td>
    <td align="center"><img src="docs/screenshots/voyage.png" width="200" alt="Tour du monde qui avance avec les pas" /><br /><sub>Tour du monde</sub></td>
    <td align="center"><img src="docs/screenshots/carnet.png" width="200" alt="Carnet de voyage : souvenirs et trésors rares" /><br /><sub>Carnet de voyage</sub></td>
    <td align="center"><img src="docs/screenshots/passeport.png" width="200" alt="Passeport de voyage avec un tampon par escale" /><br /><sub>Passeport</sub></td>
    <td align="center"><img src="docs/screenshots/progres.png" width="200" alt="Progrès : niveau, série, boutique de récompenses et badges" /><br /><sub>Progrès</sub></td>
    <td align="center"><img src="docs/screenshots/defis.png" width="200" alt="Défis de la semaine" /><br /><sub>Défis de la semaine</sub></td>
    <td align="center"><img src="docs/screenshots/statistiques.png" width="200" alt="Statistiques : calendrier de l'année, graphiques des pas, des habitudes et de l'XP" /><br /><sub>Statistiques</sub></td>
    <td align="center"><img src="docs/screenshots/bilan.png" width="200" alt="Bilan de la semaine : moments forts et objectif de la semaine suivante" /><br /><sub>Bilan de la semaine</sub></td>
    <td align="center"><img src="docs/screenshots/rappels.png" width="200" alt="Réglages des rappels du matin et du soir" /><br /><sub>Rappels</sub></td>
    <td align="center"><img src="docs/screenshots/aujourdhui-nuit.png" width="200" alt="Thème sombre" /><br /><sub>Thème sombre</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="docs/screenshots/tablette.png" width="420" alt="Tablette en paysage : rail de navigation et contenu centré" /><br /><sub>Tablette, paysage</sub></td>
    <td align="center" colspan="2"><img src="docs/screenshots/tablette-voyage.png" width="420" alt="Tour du monde sur tablette, avec l'illustration de l'escale" /><br /><sub>Tour du monde sur tablette</sub></td>
  </tr>
</table>

<sub>Les captures d'écran sont générées par les tests et mises à jour automatiquement à chaque version.</sub>

## Fonctionnalités

**Premier lancement**
- Un court accueil : choisis tes premières habitudes parmi les modèles, fixe un objectif de pas et active les rappels, ou passe cette étape.

**Aujourd'hui**
- Un seul écran pour la journée : les tâches du jour ou en retard, les habitudes à cocher, les pas.
- Anneau de progression et messages d'encouragement.
- Journée « petite énergie » : l'icône batterie n'affiche que l'essentiel.
- Un compagnon qui grandit avec ton niveau, avec des accessoires à acheter avec ton or.
- Ajout rapide en une ligne, et un bouton « Annuler » après chaque validation.
- Les tâches suivent **ton propre ordre** (le même que « Mon ordre » dans l'onglet Tâches) : fais glisser la poignée pour changer tes priorités.
- Un petit pop-up de félicitations (messages variés, points gagnés) à chaque tâche ou habitude cochée ; il ne bloque jamais, tu peux continuer à cocher.
- **Bonus de la journée productive** : plus de 5 tâches faites dans la journée rapportent de l'XP en plus (une fois par jour).

**Tâches**
- Listes en couleur (Personnel, Maison, Travail, et les tiennes).
- Priorité en couleur, échéance, notes et sous-tâches.
- Un **rappel à l'heure choisie**, facultatif, pour chaque tâche, avec une notification (bouton Fait) le jour de l'échéance.
- Recherche dans les titres et les notes, tri par date ou dans ton propre ordre (glisser-déposer), ou organisation sur un calendrier du mois.
- Répétition souple : chaque jour, tous les N jours, certains jours de la semaine, chaque mois,
  à partir de l'échéance ou du jour où la tâche a été faite.

**Habitudes**
- Habitudes oui/non ou chiffrées (8 verres d'eau, 10 pages…) avec une fréquence souple (3 fois par semaine…),
  ou des **jours précis** : en semaine seulement, le week-end seulement, tous les lundis, les jours de ton choix. Les jours hors programme ne pénalisent jamais le score et l'habitude est masquée dans Aujourd'hui.
- Habitudes **à éviter** avec un compteur de jours sans écart.
- Correction de n'importe quel jour passé, et pause sans perdre sa série.
- Saisie rapide (« sport demain 18h »), blocs d'« Aujourd'hui » au choix, widget d'une habitude avec +1.
- Les 5 derniers jours d'un coup d'œil, une couleur et une icône par habitude, 6 modèles prêts à l'emploi.
- Un rappel facultatif par habitude, à l'heure choisie, seulement quand elle reste à faire.
- Une **note du jour** pour chaque habitude, comme un petit journal : écris-la depuis l'écran Aujourd'hui, relis-la dans le journal de l'habitude.
- Score de **force de l'habitude** : il monte quand l'habitude est faite et redescend doucement quand elle est manquée.

**Jeu**
- Chaque tâche et chaque habitude rapportent de l'expérience et de l'or, selon leur difficulté.
- Des niveaux, et une boutique de récompenses que tu remplis toi-même (« Un dessert », « Une soirée jeu vidéo »…).
- Séries de jours avec **jours de repos** : un jour manqué ne casse pas la série. Quand il n'en reste plus, un **gel de série**
  la sauve : un gel offert tous les trois mois, d'autres dans la boutique.
- 14 badges à débloquer.
- **Pénalités facultatives**, désactivées par défaut : sous un minimum de 3 ou 5 tâches par jour, tu perds un peu d'XP et d'or, dans la limite d'un plafond quotidien.
  Tu ne perds jamais de niveau, et les jours de repos comme le mode pause sont épargnés.
- **Défis de la semaine**, du lundi au dimanche, chacun avec un bonus d'XP et d'or : marcher 70 000 pas (la route de la soie),
  faire du sport 7 jours d'affilée (l'esprit olympique), finir 3 tâches difficiles (les travaux d'Hercule)…
- **Trésors rares** venus des cultures du monde, gagnés avec les niveaux, les séries, les badges et les défis :
  une boussole portugaise, un bol à thé raku, un verre de Murano, un œuf de Fabergé, un moaï… Rares, épiques ou légendaires,
  chacun a son histoire et son anecdote « Le savais-tu ? », gardés dans le carnet de voyage à côté de tes souvenirs.
- **Défis saisonniers** qui reviennent chaque année : bonnes résolutions du Nouvel An, Saint-Valentin, printemps, été, août,
  automne, Halloween, novembre et calendrier de l'Avent, jusqu'à la trêve des confiseurs. Chacun rapporte un bonus et un **badge rare** ;
  quand aucun n'est en cours, le prochain est annoncé.

**Voyages**
- Tes pas te font faire le tour du monde, vers l'est au départ de Paris : Marrakech, Rome, Istanbul, Pétra, Lalibela, Ispahan,
  le Taj Mahal, Katmandou, Pékin, Kyoto, Angkor, Bali, Sydney, la Nouvelle-Zélande maorie, Cusco, Rio, La Havane, Mexico,
  New York, Reykjavik et retour (25 escales, environ 700 km de marche).
- Chaque escale a sa propre illustration dessinée par l'appli, te raconte l'architecture et la culture du pays, avec une anecdote « Le savais-tu ? »,
  et rapporte un souvenir typique pour ta collection : un daruma du Japon, des babouches du Maroc, un tapis persan…
- Une fois le tour du monde bouclé, le tour de France se débloque : 14 escales de Notre-Dame à l'arc de triomphe,
  par Strasbourg, Chamonix, Avignon, Carcassonne, Biarritz, Chambord, Carnac et le Mont-Saint-Michel (environ 210 km).
- Après la France, choisis toi-même le pays suivant parmi 18 : Italie, Espagne, Portugal, Royaume-Uni, Allemagne,
  Pays-Bas, Belgique, Suisse, Autriche, Grèce, Irlande, Norvège, Suède, Danemark, Pologne, Tchéquie,
  Hongrie ou Croatie (9 à 10 escales chacun, 70 à 130 km). Les pas faits après la fin d'un voyage comptent déjà pour le suivant.
- Ou choisis l'un des cinq **voyages à thème**, dans leur propre rubrique de « Mes voyages » : le chemin de Compostelle du Puy-en-Velay au cap Finisterre, les capitales d'Europe
  de Paris à Lisbonne, la route de la soie de Venise à Xi'an avec sa propre carte de l'Asie, la route des vins de la Champagne
  à Cognac, ou les châteaux de la Loire d'Orléans à Saumur (10 à 12 escales, 100 à 160 km).
- Un **passeport de voyage** : un tampon daté, à l'encre du pays, pour chaque escale atteinte, tous voyages confondus, une page par voyage.
- « Mes voyages » liste tous les voyages : ceux qui sont finis se rouvrent avec leurs escales et leurs souvenirs.
- Une carte en pointillés dessinée par l'appli montre les trajets parcourus et ta position, le monde entier, une carte détaillée du pays
  ou de la région du voyage à thème : aucun service de cartes, elle fonctionne hors ligne.

**Rappels**
- Une notification le matin avec le programme de la journée.
- Un rappel le soir de ce qui reste, seulement s'il reste quelque chose, avec une alerte quand la série est en jeu.
- Coche une tâche ou une habitude directement depuis la notification avec le bouton **Fait**, XP comprise.
- Un rappel par habitude à l'heure choisie, seulement si elle n'est pas encore faite.
- Un **bilan de la semaine** chaque dimanche soir : tes moments forts, la semaine comparée à la précédente, et un objectif pour la suivante.
- Aux heures de ton choix ; les rappels du matin et du soir sont désactivés tant que tu ne les actives pas.

**Statistiques et bilan de la semaine**
- Un **calendrier de chaleur** : toute l'année d'un coup d'œil, une case par jour, plus foncée quand la journée a été plus remplie ; touche une case pour voir son détail.
- Un écran de bilan de la semaine, aussi dans l'onglet Progrès : jours actifs, habitudes et tâches comparés à la semaine d'avant, moments forts
  (meilleure journée, habitude phare, record sur trois mois, record de pas) et un objectif un peu plus haut que la semaine passée, suivi jour après jour.
- Graphiques des pas (avec la ligne d'objectif), des habitudes faites et de l'XP gagnée sur 7 jours, 30 jours ou 12 mois.
- Jours actifs, meilleure journée, moyenne quotidienne et taux de réussite de chaque habitude.

**Widgets et sauvegarde**
- Un widget « Aujourd'hui » pour l'écran d'accueil : la série, les pas et ce qui reste pour la journée, à cocher d'un geste sans ouvrir l'appli.
- Un petit widget « Pas et série ».
- Un petit widget « Tâches » : combien restent à faire aujourd'hui et combien sont en retard.
- Exporte toutes tes données dans un fichier JSON rangé où tu veux, et restaure-les sur le même téléphone ou un nouveau.
  La restauration demande confirmation et se fait en tout ou rien : un fichier abîmé ne change rien.
- Sauvegarde automatique hebdomadaire, facultative, dans un dossier de ton choix, en gardant les quatre dernières.

**Pas**
- Nombre de pas lu dans Health Connect, avec le capteur de pas du téléphone en secours.
- Objectif quotidien réglable, distance, 7 derniers jours et distance totale parcourue.
- **Sommeil et sport automatiques** depuis Health Connect, en option : les nuits remplissent l'habitude de sommeil et les séances cochent l'habitude de sport
  (7 derniers jours, les saisies à la main ne sont jamais baissées).
- **Objectif adaptatif** en option : il suit ton rythme réel (médiane des deux dernières semaines, plus 10 %) et bouge doucement, pour rester à ta portée.

**Partout** : Material 3, couleurs dynamiques sur Android 12+, thème clair, sombre ou du système, rail de navigation sur le côté sur tablette
et en paysage, petite vibration quand tu coches quelque chose, confettis pour les niveaux, badges,
défis et trésors (coupés quand les animations du téléphone le sont), petit téléchargement (environ 4 Mo).

## Installation

Défi du Jour n'est pas sur le Play Store ; l'APK se télécharge depuis GitHub. Sur ton téléphone Android :

1. Ouvre la [dernière version](https://github.com/rliu-labs/motivation-app/releases/latest) et appuie sur le fichier **`Sentier-….apk`**.
2. Ouvre le fichier téléchargé. La première fois, Android te demande d'autoriser les installations depuis ton navigateur : accepte.
3. Appuie sur **Installer**. Si Play Protect affiche un avertissement, choisis **Installer quand même** : c'est normal pour une appli qui ne vient pas du Play Store.

Pour mettre à jour, installe le nouvel APK de la même façon : il remplace l'ancienne version et **garde toutes tes données**.

Les mises à jour gardent tes données parce que chaque version est signée avec la même clé, conserve le même identifiant (`app.sentier`)
avec un numéro de version plus élevé, et que la base de données n'évolue que par des migrations (jamais en l'effaçant).
Par précaution, avant d'installer une nouvelle version, ouvre **Paramètres → Sauvegarde → Exporter** et garde le fichier en lieu sûr :
en cas de problème, **Importer une sauvegarde** remet tout en place (tâches, habitudes, historique, points, badges et réglages).
Ne désinstalle jamais l'appli pour la mettre à jour : la désinstaller supprime ses données.

## Compatibilité

| | |
|---|---|
| Version d'Android | **Android 9 (API 28) ou plus récent**, jusqu'à Android 15 (API 35, la version ciblée) |
| Appareils | Tout téléphone Android ; ni compte Google ni Play Store nécessaires. Sur tablette, pliable et en paysage, la navigation passe dans un rail sur le côté et le contenu reste centré |
| Pas, sommeil, sport | **Health Connect** (intégré à Android 14+, appli gratuite sur Android 9 à 13) lit les pas de Google Fit, Samsung Health, Fitbit et d'autres applis. Sans lui, le **capteur de pas** du téléphone est utilisé, s'il en a un |
| Sans les pas | Tout le reste fonctionne : tâches, habitudes, jeu, défis, statistiques. Seuls le tour du monde et les objectifs de pas attendent une source de pas |
| Widgets | Tout écran d'accueil (lanceur) qui gère les widgets Android ; redimensionnables. Aperçus clairs et sombres dans le sélecteur de widgets sur Android 12+ |
| Notifications | Les rappels fonctionnent sur toutes les versions prises en charge ; Android 13+ demande l'autorisation quand tu les actives |
| Apparence | Couleurs Material 3 qui suivent ton fond d'écran sur Android 12+, le thème vert de Défi du Jour avant ; thème clair, sombre ou du système partout |
| Accessibilité | Descriptions pour les lecteurs d'écran sur les graphiques, cartes et boutons ; les animations suivent le réglage « supprimer les animations » du téléphone |
| Langue | Français ou anglais, au choix dans les réglages (ou selon la langue du téléphone), voyages compris |
| Hors ligne | Fonctionne entièrement hors ligne ; les données restent sur le téléphone |

## Feuille de route

| Étape | Contenu | État |
|---|---|---|
| 1. Tâches | Écran Aujourd'hui, priorités, sous-tâches, listes, répétition | ✅ v0.1 |
| 2. Habitudes et pas | Habitudes avec score de force, Health Connect, objectif de pas | ✅ v0.2 |
| 3. Jeu | Expérience, niveaux, or, boutique de récompenses, séries avec jours de repos, badges | ✅ v0.3 |
| 4. Rappels | Résumé du matin, rappel du soir, validation depuis la notification | ✅ v0.4 |
| 5. Tour du monde | 25 escales autour du monde au rythme de tes pas, culture, architecture et souvenirs | ✅ v0.5 |
| 6. Défis et trésors | Défis de la semaine avec bonus, trésors culturels rares dans le carnet de voyage | ✅ v0.6 |
| 7. Widgets et sauvegarde | Widgets d'accueil avec validation en un geste, export et import de toutes les données | ✅ v0.7 |
| 8. Statistiques et finitions | Statistiques, objectif de pas adaptatif, choix du thème, célébrations | ✅ v0.8 |
| 9. Accueil et rappels d'habitudes | Accueil au premier lancement, un rappel par habitude à l'heure choisie | ✅ v0.9 |
| 10. Vues des tâches | Recherche, ordre par glisser-déposer, calendrier du mois | ✅ v0.10 |
| 11. Filets de sécurité | Sauvegarde automatique hebdomadaire, gels de série | ✅ v0.11 |
| 12. Design | Mise en page tablette et paysage, illustrations du tour du monde, vibrations, aperçus de widgets sombres | ✅ v0.12 |
| 13. Regarder en arrière | Bilan de la semaine avec moments forts et objectif, calendrier de l'année, notes quotidiennes d'habitude | ✅ v0.13 |
| 14. Voyages par pays | Tour de France, puis Italie, Espagne, Portugal, Royaume-Uni et Allemagne, avec cartes des pays | ✅ v0.14 |
| 15. Passeport et saisons | Passeport de voyage, défis saisonniers avec badges rares, sommeil et sport automatiques | ✅ v0.15 |
| 16. Encore l'Europe | Pays-Bas, Belgique, Suisse, Autriche et Grèce | ✅ v0.16 |
| 17. Anglais | Réglage de langue (français, anglais ou celle du téléphone), interface en anglais | ✅ v0.17 |
| 18. Europe du Nord et de l'Est | Irlande, Norvège, Suède, Danemark, Pologne, Tchéquie, Hongrie et Croatie | ✅ v0.18 |
| 19. Voyages en anglais | Chaque escale, souvenir et illustration des voyages en anglais | ✅ v0.19 |
| 20. Voyages à thème | Chemin de Compostelle, capitales d'Europe, route de la soie | ✅ v0.20 |
| 21. Vins et châteaux | Route des vins, châteaux de la Loire | ✅ v0.21 |

Les notes de version sont dans le [journal des versions](CHANGELOG.md).

## Sous le capot

| Sujet | Choix |
|---|---|
| Langage et interface | Kotlin 2.4, Jetpack Compose, Material 3 |
| Architecture | MVVM : écrans Compose → ViewModels → dépôts de données → Room |
| Données | Room (SQLite) avec migrations testées, DataStore pour les réglages ; l'XP et l'or sont tenus comme un journal d'événements, pour que toute action puisse être annulée |
| Pas | Health Connect, capteur `TYPE_STEP_COUNTER` relevé par WorkManager |
| Rappels | Tâches WorkManager reprogrammées chaque jour (matin, soir, une par habitude, et le bilan du dimanche), actions des notifications traitées par un récepteur privé |
| Widgets | Jetpack Glance, rafraîchis quand les données changent |
| Sauvegarde | Simple fichier JSON via le sélecteur de fichiers du système (aucune permission de stockage), vérifié et restauré en une seule transaction ; copie automatique hebdomadaire dans un dossier choisi via le Storage Access Framework |
| Mise en page adaptative | Barre en bas sur téléphone, rail de navigation à partir de 600 dp (tablettes, pliables, paysage), largeur du contenu limitée pour la lisibilité |
| Illustrations | Scènes des voyages, cartes du monde et des pays et calendrier de chaleur dessinés avec Compose Canvas : aucune image, aucun service de cartes |
| Tests | JUnit, Robolectric, tests d'interface Compose, test de migration de la base, génération des captures d'écran |
| Version publiée | Réduction du code et des ressources par R8, APK signé |
| Intégration continue | GitHub Actions : tests, APK signé, test de l'APK réduit sur un émulateur Android, version d'aperçu par pull request, publication à chaque fusion |

```
app/src/main/java/app/sentier/
├── data/      Entités Room, DAO, dépôts (tâches, habitudes et notes, jeu, défis, voyage, statistiques, bilan de la semaine, sauvegarde, sauvegarde automatique), réglages
├── domain/    Règles métier pures : répétition (RRULE), force des habitudes, jeu (niveaux, séries, gels, badges), défis, trésors, voyages (tour du monde, tour de France, pays d'Europe, voyages à thème, masques des terres), objectif adaptatif, bilan de la semaine
├── notify/    Rappels : contenu, programmation (quotidienne, par habitude et hebdomadaire), notifications et bouton Fait
├── steps/     Sources des pas : Health Connect, capteur, relevé en arrière-plan
├── widget/    Widgets de l'écran d'accueil (Glance)
└── ui/        Écrans Compose et ViewModels (accueil, aujourd'hui, tâches et calendrier, édition, habitudes, voyage et illustrations, progrès, statistiques et calendrier de chaleur, bilan de la semaine, sauvegarde, rappels, thème)
```

### Construire l'appli

Prérequis : JDK 17 et le SDK Android (API 35).

```bash
./gradlew testDebugUnitTest   # tests unitaires, Robolectric et d'interface
./gradlew assembleRelease     # APK dans app/build/outputs/apk/release/
```

Sans clé de signature, l'APK est signé avec la clé de débogage locale. En intégration continue, la clé vient des secrets du dépôt
`SENTIER_KEYSTORE_BASE64` et `SENTIER_KEYSTORE_PASSWORD`.

## Confidentialité

Défi du Jour fonctionne entièrement hors ligne et ne demande aucun compte. Tâches, habitudes, notes et pas sont stockés sur le téléphone,
et l'appli elle-même ne les envoie jamais nulle part. Si la sauvegarde Android est activée, la sauvegarde du téléphone peut inclure
les données de Défi du Jour dans ton compte Google, comme celles des autres applis, pour qu'elles survivent à un changement de téléphone ; tu peux la désactiver
dans les réglages Android. L'accès aux pas, au sommeil et au sport (Health Connect ou capteur) et les notifications peuvent être retirés à tout moment dans les réglages Android.
Les rappels et le bilan de la semaine sont calculés sur le téléphone ; aucun service de notifications distant n'intervient. La sauvegarde automatique n'écrit que dans le dossier que tu choisis ; si ce dossier est synchronisé
(Google Drive, Nextcloud…), c'est l'appli de synchronisation, pas Défi du Jour, qui envoie le fichier.

> [!WARNING]
> **Les fichiers de sauvegarde ne sont pas chiffrés.** Une sauvegarde (export manuel ou sauvegarde automatique hebdomadaire) est un simple fichier JSON que
> toute personne qui l'obtient peut lire : tâches, habitudes, notes, pas, sommeil et sport. Garde-le sur le téléphone, une carte SD
> ou une clé USB, et **ne le mets pas dans un dossier cloud** (Google Drive, Dropbox, OneDrive, Nextcloud…) et ne l'envoie pas par
> e-mail ou messagerie. Quand tu choisis le dossier de la sauvegarde automatique, prends un dossier qui n'est pas synchronisé.

Les rappels sont cachés par défaut sur un téléphone verrouillé : les tâches et habitudes n'apparaissent qu'une fois le téléphone déverrouillé
(réglage dans *Rappels*).

## Bibliothèques utilisées

Défi du Jour ne contient que des bibliothèques libres de Google (Android Jetpack) et de JetBrains (Kotlin). Aucune
ne collecte de données, n'affiche de publicité ni ne se connecte à Internet : l'appli n'a même pas la permission Internet.
Les versions exactes sont définies dans [`gradle/libs.versions.toml`](gradle/libs.versions.toml) ; le tableau ci-dessous correspond
à cette version.

**Incluses dans l'appli**

| Bibliothèque | Version | Utilité | Licence |
|---|---|---|---|
| [Kotlin standard library](https://kotlinlang.org/) | 2.4.21 | Langage de programmation | Apache 2.0 |
| [AndroidX Core](https://developer.android.com/jetpack/androidx/releases/core) (`core-ktx`) | 1.17.0 | Fonctions Android de base, notifications | Apache 2.0 |
| [AndroidX Activity](https://developer.android.com/jetpack/androidx/releases/activity) (`activity-compose`) | 1.13.0 | Fenêtre de l'appli, demandes d'autorisation, sélecteur de fichiers | Apache 2.0 |
| [AndroidX Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle) (`lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`) | 2.10.0 | État des écrans | Apache 2.0 |
| [AndroidX Navigation](https://developer.android.com/jetpack/androidx/releases/navigation) (`navigation-compose`) | 2.9.5 | Navigation entre les écrans | Apache 2.0 |
| [Jetpack Compose](https://developer.android.com/jetpack/androidx/releases/compose) (BOM, avec `ui`, `material3`, `material-icons-extended`) | BOM 2025.12.00 | Interface et icônes | Apache 2.0 |
| [Room](https://developer.android.com/jetpack/androidx/releases/room) (`room-runtime`, `room-ktx`) | 2.8.5 | Base de données locale (SQLite) | Apache 2.0 |
| [DataStore](https://developer.android.com/jetpack/androidx/releases/datastore) (`datastore-preferences`) | 1.3.0 | Réglages | Apache 2.0 |
| [WorkManager](https://developer.android.com/jetpack/androidx/releases/work) (`work-runtime-ktx`) | 2.12.0 | Rappels, relevé des pas et sauvegarde automatique en arrière-plan | Apache 2.0 |
| [Health Connect client](https://developer.android.com/jetpack/androidx/releases/health-connect) (`connect-client`) | 1.1.0 | Lecture des pas, du sommeil et du sport (lecture seule) | Apache 2.0 (inclut Protocol Buffers, BSD-3-Clause) |
| [Glance](https://developer.android.com/jetpack/androidx/releases/glance) (`glance-appwidget`) | 1.2.0 | Widgets de l'écran d'accueil | Apache 2.0 |

**Utilisés seulement pour construire et tester l'appli** (absents de l'APK)

| Outil | Version | Licence |
|---|---|---|
| Android Gradle Plugin | 8.13.2 | Apache 2.0 |
| Gradle | 8.14.8 | Apache 2.0 |
| Compilateur Kotlin et plugin du compilateur Compose | 2.4.21 | Apache 2.0 |
| KSP (génération de code Room) | 2.3.14 | Apache 2.0 |
| JUnit | 4.13.2 | EPL 1.0 |
| Robolectric | 4.18.1 | MIT |
| AndroidX Test (`core`, `ext:junit`) | 1.6.1 / 1.2.1 | Apache 2.0 |

Les dernières versions de Compose, Core, Lifecycle et Navigation (fin 2026) demandent Android Gradle Plugin 9.1 et
compileSdk 37 ; Défi du Jour les adoptera avec cette mise à niveau des outils.

Dependabot propose chaque mois les mises à jour des bibliothèques, et les alertes de sécurité de GitHub signalent toute bibliothèque ayant une vulnérabilité connue.

## Licence et remerciements

Défi du Jour est un logiciel libre, publié sous la licence [GNU GPL v3.0](LICENSE) ou ultérieure.

Certaines idées viennent d'excellentes applis libres : le modèle de tâche et les options de répétition de
[Tasks.org](https://github.com/tasks/tasks), la boucle de récompense de [Habitica](https://github.com/HabitRPG/habitica-android),
et la liste d'habitudes et la formule du score de force de [Loop Habit Tracker](https://github.com/iSoron/uhabits)
(formule © Álinson Santos Xavier, GPL-3.0). Aucun code ni illustration n'a été copié de ces projets.
Les icônes sont les [Material Symbols](https://fonts.google.com/icons) (Apache 2.0). Le contour de la carte du monde est tiré de
[Natural Earth](https://www.naturalearthdata.com) (domaine public).
