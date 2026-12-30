# Journal des versions

[English](CHANGELOG.en.md) · **Français**

Toutes les évolutions notables de Sentier. Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/)
et les versions suivent le [versionnage sémantique](https://semver.org/lang/fr/).

## [0.47.0] - 2026-12-27

Sauvegarde chiffrée.

### Ajouté
- **Copie chiffrée chaque nuit** dans `Documents/Défi du Jour`, avec un mot de passe choisi une fois. Les trois dernières sont gardées, même après une désinstallation. Une notification prévient en cas d'échec.
- **Envoyer vers Proton Drive** : l'appli prépare une copie chiffrée, tu confirmes l'envoi. Un rappel arrive chaque dimanche.
- La sauvegarde contient aussi les routines, le nom du compagnon, le Top 3 et le mode petite énergie.

### Modifié
- **L'export et la copie hebdomadaire en clair disparaissent.** Si la copie automatique était allumée, choisis un mot de passe pour qu'elle reprenne. Tes anciens fichiers restent restaurables.
- La restauration remplace vraiment tout, et reprend au lancement suivant si elle a été coupée.
- L'appli est exclue de la sauvegarde Google dans le cloud.

### Conservé
- Aucune migration de base de données, aucune nouvelle permission.

## [0.46.0] - 2026-12-24

Confort et fiabilité.

### Ajouté
- **Corriger un jour passé** : touche un jour du calendrier d'une habitude. Une correction de plus de 7 jours ne rapporte ni XP ni or.
- **Pause par habitude** (1 à 30 jours, ou un jour passé depuis le calendrier) : la série et le score ne bougent pas.
- **Rappels** : deux boutons de test et, si Android économise la batterie sur l'appli, un raccourci vers le réglage.
- **Blocs d'« Aujourd'hui »** : choisis dans les Paramètres ce qui s'affiche.
- **Saisie rapide** : « sport demain 18h » fixe la date et le rappel.
- **Widget d'une habitude** avec bouton +1 ; toucher le nom change d'habitude.

### Conservé
- Aucune migration de base de données, aucune nouvelle permission.

## [0.45.0] - 2026-12-24

Plus de motivation, surtout les jours difficiles.

### Ajouté
- **Petite énergie** : l'icône batterie en haut d'« Aujourd'hui » réduit l'écran à l'essentiel (ton Top 3 ou tes 3 premières tâches, et une habitude). « Tout voir » revient à l'écran complet, qui revient aussi tout seul le lendemain.
- **Habitudes à éviter** (tabac, sucre, écrans…) : tu coches « J'ai tenu », un compteur affiche les jours sans écart, et « J'ai craqué » le remet à zéro sans pénalité.
- **Accessoires du compagnon** achetés avec l'or : nœud papillon, fleur, lunettes, écharpe et casquette.

### Corrigé
- Le compagnon n'est plus écrasé par le message d'encouragement sur les petits écrans.

### Conservé
- Aucune migration de base de données, aucune nouvelle permission. Les pénalités facultatives, si tu les as activées, s'appliquent aussi les jours de petite énergie.

## [0.44.0] - 2026-12-23

Les paramètres à portée de main.

### Changé
- Un engrenage en haut de la page « Aujourd'hui » ouvre un nouvel écran « Paramètres » : rappels, thème, langue, icône et nom de l'appli, sauvegarde, crédits.
- Ces réglages ne sont plus en bas de l'onglet Progrès. La cloche des rappels reste en place.

### Conservé
- Aucune migration de base de données, aucune nouvelle permission.

## [0.43.0] - 2026-12-23

Un widget pour voir ses tâches d'un coup d'œil.

### Ajouté
- Petit widget « Tâches » pour l'écran d'accueil, en capsule sombre : le nombre de tâches à faire aujourd'hui, le nombre de tâches en retard et un anneau montrant la part déjà faite. Un appui ouvre l'appli sur la page « Aujourd'hui ».

### Conservé
- Aucune migration de base de données, aucune nouvelle permission.

## [0.42.0] - 2026-12-21

Le coffre surprise s'ouvre en grand.

### Changé
- Ouvrir le coffre affiche un popup animé au centre de l'écran (le coffre tremble, s'ouvre, le gain jaillit) à la place de la bande du bas. Il a sa propre couleur pour l'or, l'XP, le gros coffre et le gel de série, et montre ton solde, ton niveau ou tes gels.
- Si le coffre te fait monter de niveau ou gagner un trésor, l'annonce vient après.
- Animations coupées dans le téléphone : le résultat s'affiche directement.

### Conservé
- Les gains et leurs chances sont inchangés. Aucune migration de base de données, aucune nouvelle permission.

## [0.41.0] - 2026-12-17

Les pénalités facultatives et l'alerte du soir.

### Ajouté
- **Alerte du soir** (22 h par défaut) : s'il y a moins de 5 tâches faites, une notification dit combien il en reste. Elle se tait quand l'objectif est atteint, un jour de repos ou en mode pause. L'objectif et l'heure se règlent dans Rappels.
- **Pénalités** (nouvel écran, accessible depuis Rappels), **éteintes par défaut** : sous un minimum de 3 ou 5 tâches par jour, tu perds de l'XP et de l'or. La perte par tâche manquante (0 à 20 XP, 0 à 5 or) et le plafond par jour se règlent. Par défaut : 10 XP et 2 or par tâche manquante, au plus 30 XP et 6 or par jour.
- Jours de repos au choix (dimanche par défaut) et mode pause : ni pénalité ni alerte.

### Règles
- Allumées, les pénalités ne valent qu'à partir d'aujourd'hui, jamais avant. Elles sont examinées chaque matin pour la veille (au plus une semaine en arrière).
- On ne perd jamais de niveau ni d'or que l'on n'a pas. S'il y avait moins de tâches de prévues que le minimum, c'est ce nombre-là qui compte.
- Un jour sauvé par un jour de repos de la série ou par un gel est pardonné. Une pénalité ne compte pas comme une action pour la série.
- Les réglages sont inclus dans les sauvegardes.
## [0.40.0] - 2026-12-17

Un compagnon qui grandit avec toi.

### Ajouté
- Sur l'écran Aujourd'hui, un petit compagnon (Pépin par défaut) dans la carte de progression. Il naît œuf, puis devient bébé (niveau 3), jeune (8), adulte (15) et légendaire (25). Son visage suit ta journée : endormi, content, puis radieux quand tout est fait.
- Appuie sur lui pour l'entendre, voir sa prochaine étape et le renommer.

### Conservé
- Aucune migration de base de données : le nom est dans les réglages, tes données ne sont pas touchées.

## [0.39.0] - 2026-12-17

Les routines du matin et du soir.

### Ajouté
- Deux boutons en bas de l'écran Aujourd'hui : « Routine du matin » et « Routine du soir ». Tu choisis les habitudes (oui/non) de chaque routine, puis tu les enchaînes sur un écran guidé, avec une barre d'avancement et la prochaine étape mise en avant.
- Finir toutes les habitudes d'une routine rapporte un bonus de 15 XP (une fois par routine et par jour).

### Conservé
- Aucune migration de base de données : les routines sont dans les réglages, tes données ne sont pas touchées.

## [0.38.0] - 2026-12-17

Humeur et habitudes : ce qui va avec tes bonnes journées.

### Ajouté
- Dans Statistiques, sous le graphique de l'humeur : les tâches faites par jour les bonnes journées (humeur 4 ou 5) comparées aux autres, et jusqu'à trois habitudes les plus liées aux bonnes journées (« faite 80 % des bons jours contre 40 % des autres »). Tout est calculé sur le téléphone, et rien ne s'affiche tant qu'il n'y a pas au moins 3 jours de chaque côté.

### Conservé
- Aucune migration de base de données : tes données ne sont pas touchées par la mise à jour.

## [0.37.0] - 2026-12-16

La séance de concentration.

### Ajouté
- Un bouton « Séance de concentration » en bas de l'écran Aujourd'hui : minuteur de 15, 25 ou 45 minutes, avec une tâche du jour au choix. Une séance menée jusqu'au bout rapporte de l'XP et de l'or (environ 4 XP pour 5 minutes).
- Le minuteur suit l'heure de fin : tu peux fermer l'appli, une notification t'avertit à la fin de la séance.

### Conservé
- Aucune migration de base de données : tes données ne sont pas touchées par la mise à jour.

## [0.36.0] - 2026-12-16

Le coffre surprise.

### Ajouté
- Sur l'écran Aujourd'hui, un coffre surprise par jour : il se débloque après 3 tâches ou habitudes faites. Une fois ouvert, il donne au hasard de l'or, de l'XP, un gros lot, et rarement un gel de série offert.
- Le contenu est fixé pour la journée : relancer l'appli ne le change pas.

### Corrigé
- Le bonus du Top 3 ne compte pas comme une journée d'activité pour la série.

### Conservé
- Aucune migration de base de données : tes données ne sont pas touchées par la mise à jour.

## [0.35.0] - 2026-12-16

Le Top 3 du jour.

### Ajouté
- Sur l'écran Aujourd'hui, une carte « Mon Top 3 » : tu choisis les 3 tâches qui comptent le plus aujourd'hui et tu les valides depuis la carte. Les finir toutes les trois rapporte un bonus de 20 XP (une fois par jour).

### Conservé
- Aucune migration de base de données : tes données ne sont pas touchées par la mise à jour.
## [0.34.0] - 2026-12-15

Nouveau nom et nouvelle icône : « Défi du Jour », avec quatre autres logos, des paliers et des saisons.

### Ajouté
- Nouvelle icône et nouveau nom par défaut : « Défi du Jour » (trophée).
- Dans Réglages, « Icône et nom de l'appli » : Défi du Jour, Pas à Pas, Objectif Jour, Boost ou MotivaJour. Le choix change seulement l'icône et le nom sur l'écran d'accueil.
- Paliers d'icône débloqués par le niveau : Bronze (niveau 3), Argent (8), Or (15), Platine (25) et Diamant (40), pour chacun des cinq logos.
- Habillages de saison ouverts à tous, sur une période étendue : Noël (du 1er décembre au 6 janvier), Halloween (du 15 octobre au 3 novembre) et Saint-Valentin (du 1er au 21 février). Quand la saison se termine, l'icône revient à la version classique du même logo.

### Modifié
- Les textes de l'appli, les widgets et les notifications parlent de « Défi du Jour » au lieu de « Sentier ».

### Conservé

- L'identifiant technique de l'appli ne change pas : tes données et les mises à jour sont conservées. Sur certains lanceurs, il faudra peut-être remettre l'icône sur l'écran d'accueil après la mise à jour.
## [0.33.0] - 2026-12-15

Répétitions plus complètes pour les tâches.

### Ajouté
- Nouvelles répétitions : chaque année, toutes les N semaines, tous les N mois (N au choix), et « le 2e mardi du mois » / « le dernier vendredi du mois ».
- Date de fin facultative : après la dernière occurrence, la tâche se termine pour de bon.
- Un bouton « répéter » dans la saisie rapide (Aujourd'hui et Tâches) pour créer une tâche récurrente dès l'ajout.

### Conservé
- Aucune migration de base de données : les règles existantes sont lues telles quelles, tes tâches répétées ne changent pas.

## [0.32.0] - 2026-12-15

Sélection multiple de tâches et rappel des tâches en retard.

### Ajouté
- Dans l'onglet Tâches, un appui long sur une tâche lance la sélection multiple. Une barre d'actions permet alors de valider, décaler à une autre date (aujourd'hui, demain, lundi prochain, dans une semaine ou une date au choix), dupliquer, déplacer vers une autre liste ou supprimer toutes les tâches choisies, avec « Tout sélectionner » et un bouton « Annuler » après chaque action.
- Rappel quotidien des tâches en retard (10:00 par défaut, réglable dans Rappels, muet s'il n'y a aucun retard) : la liste des tâches avec leur nombre de jours de retard et un bouton « Replanifier à aujourd'hui ».
- Bandeau « N tâches en retard » en haut des écrans Tâches (« Replanifier » sélectionne les tâches en retard) et Aujourd'hui (« Tout à aujourd'hui »), et fond rouge clair sur les lignes en retard.

### Conservé
- Aucune migration de base de données : tes données ne sont pas touchées par la mise à jour.

## [0.31.0] - 2026-12-12

Analyses dans le temps : tes jours forts et faibles, et les tendances.

### Ajouté
- Dans Statistiques, « Tes jours forts et faibles » : activité moyenne par jour de la semaine sur les 12 dernières semaines (tout, habitudes seules ou tâches seules), avec ton pic et ton creux (« Ton pic : le mercredi… »). Le verdict n'apparaît qu'après deux semaines d'historique.
- « Semaine après semaine » : le nombre d'actions de chacune des 12 dernières semaines, et une phrase qui compare les 4 dernières semaines aux 4 précédentes.
- Pour chaque habitude, comparaison du taux de réussite des 30 derniers jours avec les 30 d'avant, et une phrase quand une habitude progresse ou décroche.

### Conservé
- Aucun changement de schéma ni de données : tout vient du journal d'actions existant.

## [0.30.0] - 2026-12-12

Fréquence des habitudes et historique par habitude.

### Ajouté
- « X fois par semaine » et « X fois par mois » ont maintenant un effet visible : un compteur « 2/3 cette semaine » ou « 4/10 ce mois-ci » apparaît sur l'écran Aujourd'hui et dans la liste des habitudes, avec une coche quand l'objectif est atteint.
- Historique dans la fiche de chaque habitude : série en cours (en jours, semaines ou mois selon la fréquence), meilleure série, taux de réussite sur 30 jours, total, et un calendrier mensuel avec les jours faits, manqués et hors programme.

### Conservé
- Aucun changement de schéma ni de données : tout est calculé à partir de l'historique existant.

## [0.29.0] - 2026-12-09

Récompenses de l'appli, achetées avec l'or.

### Ajouté
- Section « Récompenses de l'appli » dans Progrès : 4 thèmes de couleurs, 5 icônes de profil (montrées à côté du
  niveau) et 3 effets de confettis. On les achète avec l'or, une seule fois, puis on les équipe quand on veut ;
  le choix d'origine reste toujours disponible, gratuitement.

### Modifié
- Aucun changement de schéma : l'achat est une ligne du journal du jeu, donc déjà dans la sauvegarde JSON, et le
  choix équipé est dans les réglages sauvegardés. Un achat ne compte ni dans la série ni dans les badges de la
  boutique de récompenses réelles. Rien n'est perdu à la mise à jour.

### Conservé
- Toutes les données sont gardées à la mise à jour, même signature et même identifiant.

## [0.28.0] - 2026-12-09

Quêtes de la semaine.

### Ajouté
- Chaque lundi, trois quêtes sont tirées au sort parmi huit défis (le même tirage toute la semaine). Le défi de sport n'est proposé que si une habitude de sport existe, et deux défis proches ne sortent jamais ensemble.
- Un gros bonus de 150 XP (et son or) quand les trois quêtes sont accomplies, avec confettis et message de félicitations.
- Deux nouveaux défis : « Petit tour » (40 000 pas) et « Le grand ménage » (15 tâches).
- Aucun changement de schéma : la base reste en version 8, les données existantes et la sauvegarde JSON sont conservées (le bonus est un nouveau type d'événement du journal du jeu).

## [0.27.0] - 2026-12-09

Humeur du jour.

### Ajouté
- Humeur du jour : dans Aujourd'hui, une carte avec cinq emojis (de « Très dur » à « Super ») pour noter sa
  journée le soir. Un seul choix par jour, modifiable ; toucher à nouveau l'emoji choisi l'efface.
- Dans Statistiques, une section « Humeur » : humeur moyenne, graphique sur 7 jours, 30 jours ou 12 mois, et
  comparaison des jours « bien » ou « super » avec les autres (pas et heures de sommeil, à partir de trois jours
  de chaque côté). Le sommeil vient de l'habitude de sommeil chiffrée, saisie à la main ou lue dans Health Connect.

### Modifié
- Base de données en version 8 (migration 7→8 : nouvelle table « humeur », rien n'est perdu). La sauvegarde
  JSON inclut l'humeur ; les anciennes sauvegardes restent lisibles.

## [0.25.0] - 2026-12-09

Historique des récompenses réelles et choix de l'icône.

### Ajouté
- « Ce que tu t'es offert » dans Progrès : toutes les récompenses prises, avec la date et le prix payé
  (les 5 dernières, puis « Tout voir »). L'historique garde le nom et le prix d'origine, même si la
  récompense est ensuite renommée, modifiée ou supprimée.
- Choix de l'icône quand on crée ou modifie une récompense de la boutique.

### Modifié
- Base de données en version 7 (migration 6→7 : nouvelle table d'historique, reconstituée depuis tes
  achats passés, rien n'est perdu). La sauvegarde JSON inclut l'historique ; les anciennes sauvegardes
  restent lisibles et l'historique est alors reconstitué.

### Conservé
- Toutes les données sont gardées à la mise à jour, même signature et même identifiant.

## [0.24.0] - 2026-12-08

Le gel de série te prévient quand il te sauve.

### Ajouté
- Notification « Un gel a protégé ta série » : dès qu'un gel est utilisé pour un jour manqué, avec la série
  qui continue et le nombre de gels restants. Vérifié à l'ouverture de l'appli et une fois par jour en arrière-plan.
  Au premier lancement de cette version, rien n'est annoncé pour les gels déjà utilisés.
- Carte de la série plus claire : flocons pleins ou vides pour les gels en réserve (2 au plus), explication
  de l'usage automatique, et nombre de gels déjà utilisés.

### Modifié
- Pas de changement de schéma de la base (toujours version 6, aucune migration nécessaire). Le nombre de gels
  déjà annoncés est un réglage, inclus dans la sauvegarde JSON ; les anciennes sauvegardes restent lisibles.

### Conservé
- Toutes les données sont gardées à la mise à jour, même signature et même identifiant.

## [0.23.0] - 2026-12-08

Ordre des tâches, jours précis pour les habitudes, rappels de tâches et félicitations.

### Ajouté
- Aujourd'hui suit « Mon ordre » : même ordre que dans l'onglet Tâches, avec la poignée pour glisser les tâches
  et changer les priorités du jour. Réordonner une sélection ne déplace pas les autres tâches.
- Habitudes à jours précis : en semaine, le week-end, tous les lundis ou les jours de ton choix. Les jours
  hors programme ne baissent pas le score, ne déclenchent pas de rappel et masquent l'habitude dans Aujourd'hui.
- Rappel d'une tâche à l'heure choisie, avec notification et bouton « Fait » : le jour de l'échéance, puis
  chaque jour tant qu'elle est en retard et pas faite.
- Bonus de la journée productive : à partir de la 6e tâche validée dans la journée, +25 XP (une fois par jour,
  retiré si on annule jusqu'à 5 tâches).
- Pop-up de félicitations à chaque tâche ou habitude validée : messages variés, points gagnés, encouragement
  au palier du bonus, confettis pour le bonus. Légère : disparaît seule, remplacée à chaque nouvelle validation.

### Modifié
- Base de données en version 6 (migration 5→6 : jours des habitudes et heure de rappel des tâches ajoutés,
  rien n'est perdu). La sauvegarde JSON inclut ces nouveaux champs ; les anciennes sauvegardes restent lisibles.

### Conservé
- Toutes les données sont gardées à la mise à jour, même signature et même identifiant.

## [0.22.1] - 2026-12-08

Mises à jour sans perte de données, vérifiées.

### Ajouté
- La sauvegarde garde aussi la langue choisie et la lecture automatique du sommeil et du sport (Health Connect).
  Après une restauration, la langue s'applique à la prochaine ouverture de l'appli.
- Garde-fous dans les tests : chaque version de la base a sa migration et son schéma exporté, et la sauvegarde
  contient toutes les tables de la base.
- README : comment mettre à jour sans rien perdre (sauvegarde avant d'installer, ne jamais désinstaller).

### Conservé
- Toutes les données sont gardées à la mise à jour ; la base de données ne change pas.

## [0.22.0] - 2026-11-28

Corrections de l'audit de sécurité.

### Ajouté
- Rappels cachés sur l'écran verrouillé : les tâches et habitudes n'apparaissent qu'une fois le téléphone
  déverrouillé (réglage dans Rappels, actif par défaut).
- README : avertissement sur les sauvegardes, qui ne sont pas chiffrées (à ne pas mettre dans le cloud),
  et liste des bibliothèques utilisées avec leur version et leur licence.

### Corrigé
- Deux appuis très rapides dans la boutique ne peuvent plus dépenser deux fois le même or.
- Après minuit, les écrans passent au nouveau jour, même si l'appli est restée ouverte.

### Modifié
- Bibliothèques mises à jour (Kotlin 2.4, Compose, Room, WorkManager, Health Connect en version stable, Glance…).

### Conservé
- Toutes les données sont gardées à la mise à jour ; la base de données ne change pas.

## [0.21.0] - 2026-11-28

Deux nouveaux voyages à thème, en France.

### Ajouté
- Route des vins : Épernay, Hautvillers, Riquewihr, le Clos de Vougeot, Beaune, Châteauneuf-du-Pape, Limoux,
  Saint-Émilion, Bordeaux et Cognac (10 escales, 150 km).
- Châteaux de la Loire : Orléans, Chambord, Cheverny, Blois, Chaumont-sur-Loire, Amboise, le Clos Lucé, Chenonceau,
  Villandry, Azay-le-Rideau, Fontevraud et Saumur (12 escales, 104 km).
- 4 nouvelles illustrations : cave à vin, toits vernissés de Bourgogne, château sur l'eau, jardins à la française.
- Tout est traduit en anglais.

### Conservé
- Toutes les données sont gardées à la mise à jour ; la base de données ne change pas.

## [0.20.0] - 2026-11-28

Les premiers voyages à thème.

### Ajouté
- Chemin de Compostelle : du Puy-en-Velay au cap Finisterre, par Conques, Moissac, Saint-Jean-Pied-de-Port, Roncevaux,
  Pampelune, Puente la Reina, Burgos, León, O Cebreiro et Saint-Jacques-de-Compostelle (12 escales, 128 km).
- Capitales d'Europe : Paris, Londres, Bruxelles, Luxembourg, Berlin, Vienne, Bratislava, Budapest, Ljubljana,
  la Cité du Vatican, Madrid et Lisbonne (12 escales, 160 km).
- Route de la soie : Venise, Murano, Istanbul, le caravansérail de Sultanhanı, Tabriz, Boukhara, Samarcande, Kachgar,
  Dunhuang, Jiayuguan et Xi'an (11 escales, 156 km), avec sa propre carte de l'Asie en pointillés.
- 12 nouvelles illustrations : cloître, pont roman, maisons rondes de Galice, pyramide du Louvre, Tower Bridge,
  tour de télévision de Berlin, grande roue du Prater, pont des Chaînes, caravansérail, bazar, caravane de chameaux,
  armée de terre cuite.
- Les voyages à thème ont leur propre rubrique dans « Mes voyages » et se choisissent, comme les pays, une fois le tour de France bouclé.
- Tout est traduit en anglais.

### Conservé
- Toutes les données sont gardées à la mise à jour ; la base de données ne change pas.

## [0.19.0] - 2026-11-28

Les voyages en anglais : l'appli est maintenant entièrement bilingue.

### Ajouté
- En anglais, les voyages sont traduits en entier : villes, pays, architecture, culture, anecdotes et souvenirs
  des 207 escales (tour du monde, tour de France et dix-huit pays d'Europe), titres et présentations des voyages,
  et descriptions des illustrations pour les lecteurs d'écran.

### Conservé
- Les tampons du passeport, les souvenirs gagnés et la progression ne changent pas ; la base de données non plus.

## [0.18.0] - 2026-11-27

Huit nouveaux pays, au nord et à l'est de l'Europe.

### Ajouté
- Irlande : Dublin, Glendalough, Kilkenny, le rocher de Cashel, Blarney, Killarney, les falaises de Moher, Galway et les îles d'Aran.
- Norvège : Oslo, Bygdøy, l'église en bois debout de Heddal, Preikestolen, Bergen, Flåm, Geiranger, Trondheim, les Lofoten et le cap Nord.
- Suède : Stockholm, le musée Vasa, Uppsala, Mora, Göteborg, Malmö, Ales stenar, Visby et l'hôtel de glace de Jukkasjärvi.
- Danemark : Copenhague, la Petite Sirène, Helsingør, Roskilde, Møns Klint, Odense, Billund, Aarhus et Skagen.
- Pologne : Varsovie, la maison natale de Chopin, Toruń, Malbork, Gdańsk, Poznań, Wrocław, la mine de sel de Wieliczka et Cracovie.
- Tchéquie : l'horloge et le pont Charles de Prague, le château de Prague, Karlštejn, Kutná Hora, Telč, Český Krumlov, Plzeň et Karlovy Vary.
- Hongrie : le Parlement, les bains Széchenyi et le bastion des Pêcheurs à Budapest, Szentendre, Esztergom, le lac Balaton, Pécs, la puszta et Eger.
- Croatie : Zagreb, Plitvice, Pula, Zadar, Split, Hvar, Ston et Dubrovnik.
- 17 nouvelles illustrations : tour ronde irlandaise, falaises, église en bois debout, fjord, aurores boréales, drakkar,
  Petite Sirène, maisons de quai colorées, remparts, Parlement de Budapest, bains thermaux, cascades, chapelle de sel,
  briques de jeu, puits à balancier, cabanes des Lofoten, tour torsadée.
- Ces pays se choisissent, comme les autres, une fois le tour de France bouclé.

### Conservé
- Toutes les données sont gardées à la mise à jour ; la base de données ne change pas.

## [0.17.0] - 2026-11-27

Sentier parle anglais : choix de la langue dans les réglages.

### Ajouté
- Réglage « Langue » (onglet Progrès) : Comme le téléphone, Français ou English. L'appli redémarre pour appliquer le choix.
- Toute l'interface en anglais : écrans, notifications, rappels, widgets, bilan de la semaine, défis, badges, trésors,
  défis saisonniers et modèles d'habitudes. Dates, heures et nombres suivent la langue choisie.

### À venir
- Les textes des escales des voyages (villes, architecture, culture, anecdotes) restent en français pour l'instant ;
  leur traduction arrive dans une prochaine version.

### Conservé
- Le français reste la langue par défaut. Toutes les données sont gardées ; la base de données ne change pas.

## [0.16.0] - 2026-11-27

Cinq nouveaux pays d'Europe.

### Ajouté
- Pays-Bas : Amsterdam, les moulins de la Zaanse Schans et de Kinderdijk, les tulipes du Keukenhof, Delft, Rotterdam,
  Utrecht, la Hoge Veluwe et Giethoorn.
- Belgique : Bruxelles et l'Atomium, Anvers, Gand, Bruges, Ypres, Waterloo, Dinant, Liège et Spa.
- Suisse : Genève, Lavaux, Montreux, Zermatt, la Jungfraujoch, Berne, Lucerne, Zurich et Appenzell.
- Autriche : Vienne, Melk, Linz, Hallstatt, Salzbourg, Innsbruck, le Grossglockner, Graz et le lac de Neusiedl.
- Grèce : Athènes, Corinthe, Mycènes, Olympie, Delphes, les Météores, le mont Olympe, Thessalonique et Santorin.
- 17 nouvelles illustrations : moulins, champs de tulipes, maisons cubes, Atomium, jet d'eau, train de montagne,
  Hallstatt, tremplin de saut, canal de Corinthe, porte des Lionnes, Acropole, Météores, Santorin…
- Ces pays se choisissent, comme les cinq premiers, une fois le tour de France bouclé.

## [0.15.0] - 2026-11-27

Passeport de voyage, défis saisonniers, sommeil et sport automatiques.

### Ajouté
- Passeport de voyage (onglet Voyage, « Mon passeport ») : un tampon pour chaque escale atteinte, tous voyages confondus,
  daté du jour où l'escale a été atteinte et à l'encre du pays. Une page par voyage, les escales à venir en pointillé,
  et sur la couverture le nombre de tampons, de pays et de voyages bouclés. Les escales déjà atteintes ont leur tampon dès la mise à jour.
- Défis saisonniers (onglet Progrès) : dix défis qui reviennent chaque année, du Nouvel An à la trêve des confiseurs,
  en passant par la Saint-Valentin, le printemps, l'été, la rentrée, Halloween, novembre et le calendrier de l'Avent.
  Chacun rapporte un bonus d'XP et d'or et un badge rare ; quand aucun n'est en cours, le prochain est annoncé.
- Badges rares : un par défi saisonnier, avec le nombre de fois où il a été gagné. Ils s'ajoutent aux 14 badges
  sans changer les trésors déjà gagnés.
- Sommeil et sport automatiques (onglet Habitudes, avec Health Connect) : les nuits remplissent l'habitude de sommeil
  (heures dormies) et les séances de sport cochent l'habitude de sport, sur les 7 derniers jours. Réglage facultatif ;
  une valeur saisie à la main n'est jamais baissée.

### Modifié
- L'appli reste entièrement en français même sur un téléphone réglé dans une autre langue : le calendrier du choix de date,
  l'horloge du choix d'heure et les nombres suivent maintenant le français.

### Conservé
- Toutes les données (tâches, habitudes, XP, voyages) sont gardées à la mise à jour ; la base de données ne change pas.

## [0.14.0] - 2026-11-27

Voyages par pays : le tour de France, puis cinq premiers pays d'Europe.

### Ajouté
- Tour de France, débloqué une fois le tour du monde bouclé : 14 escales de Notre-Dame à l'arc de triomphe,
  par Reims, Strasbourg, Chamonix, Lyon, Avignon, Marseille, Carcassonne, Biarritz, Bordeaux, Chambord, Carnac,
  le Mont-Saint-Michel et Lille (environ 210 km de marche).
- Après la France, on choisit le pays suivant : Italie, Espagne, Portugal, Royaume-Uni ou Allemagne,
  de 8 à 9 escales chacun, avec architecture, culture, anecdote et souvenir à chaque étape.
- Les pas faits après la fin d'un voyage comptent déjà pour le suivant.
- Une carte détaillée du pays pour les voyages en Europe, toujours dessinée par l'appli à partir de Natural Earth.
- 36 nouvelles illustrations de monuments (cathédrales, châteaux, phare, trulli, Colisée, tour penchée, aqueduc…).
- « Mes voyages » : la liste de tous les voyages ; ceux qui sont finis se rouvrent avec leurs escales et leurs souvenirs.
- Le voyage en cours et les voyages finis sont compris dans les sauvegardes (les anciennes restent lisibles).

### Conservé
- La progression du tour du monde, ses escales déjà récompensées et ses souvenirs ne changent pas à la mise à jour.

## [0.13.0] - 2026-11-27

Bilan de la semaine, calendrier de l'année et journal des habitudes.

### Ajouté
- Bilan de la semaine : chaque dimanche à 18 h (heure réglable, ou désactivable dans Rappels), une notification
  résume la semaine. Elle ouvre un écran avec les jours actifs, les habitudes et les tâches comparés à la semaine d'avant,
  les moments forts (meilleure journée, habitude phare, record sur 3 mois, record de pas) et un objectif un peu plus haut
  pour la semaine suivante, suivi au fil des jours. Le bilan est aussi dans l'onglet Progrès.
- Calendrier de chaleur dans les statistiques : toute l'année d'un coup d'œil, une case par jour, plus foncée
  quand la journée a été remplie. Toucher une case affiche son détail.
- Note du jour pour chaque habitude, comme un petit journal : un bouton sur l'écran Aujourd'hui pour l'écrire,
  la note s'affiche sous l'habitude, et toutes les notes se retrouvent dans la fiche de l'habitude.
  Les notes sont comprises dans les sauvegardes (les anciennes sauvegardes restent lisibles).

## [0.12.0] - 2026-11-27

Tablettes, illustrations et finitions.

### Ajouté
- Mise en page pour tablette, pliable ouvert et mode paysage : la navigation passe dans un rail sur le côté
  et le contenu reste centré au lieu de s'étirer.
- Une illustration pour chaque escale du tour du monde (tour Eiffel, Parthénon, Taj Mahal, pagode de Kyoto,
  opéra de Sydney, aurore boréale de Reykjavik…), dessinée par l'appli, sans image téléchargée.
- Petite vibration de confirmation quand on coche une tâche ou une habitude (elle suit le réglage du téléphone).
- Aperçus des widgets dans le sélecteur, en thème clair ou sombre (Android 12 et plus).

## [0.11.0] - 2026-11-27

Sauvegarde automatique et gel de série.

### Ajouté
- Sauvegarde automatique chaque semaine dans un dossier choisi (sur le téléphone, une carte SD ou un dossier synchronisé),
  avec une première sauvegarde tout de suite ; les quatre dernières sont gardées.
- Gels de série : quand il ne reste plus de jour de repos, un gel protège la série pour un jour manqué.
  Un gel est offert au départ puis chaque trimestre, et la boutique en vend pour 40 pièces d'or (deux en réserve au plus).
  Un gel ne protège que les jours qui suivent son arrivée.

## [0.10.0] - 2026-11-27

Recherche, ordre à la main et calendrier des tâches.

### Ajouté
- Recherche dans les tâches (titres et notes), sans tenir compte des majuscules ni des accents.
- Trois présentations de l'onglet Tâches, mémorisées : par date, « Mon ordre » et calendrier.
- « Mon ordre » : on range les tâches en faisant glisser leur poignée ; avec un lecteur d'écran,
  les actions « Monter » et « Descendre » font de même.
- Calendrier du mois : un point par tâche prévue chaque jour, la liste du jour choisi en dessous,
  et la saisie rapide ajoute la tâche à ce jour-là.

## [0.9.0] - 2026-11-27

Accueil et rappels par habitude.

### Ajouté
- Accueil au premier lancement, en quatre écrans : bienvenue, choix des premières habitudes parmi les modèles,
  objectif de pas (fixe ou adaptatif) et rappels du matin et du soir. Il peut être passé d'un geste
  et ne s'affiche pas après une mise à jour.
- Rappel par habitude, à l'heure choisie dans sa fiche : seulement si elle n'est pas encore faite
  et si son quota de la période n'est pas atteint, avec un bouton « Fait » pour les habitudes oui/non.
- Les rappels des habitudes font partie de la sauvegarde ; les sauvegardes des versions précédentes restent lisibles.

## [0.8.0] - 2026-11-27

Statistiques, objectif adaptatif, thème et animations.

### Ajouté
- Écran « Statistiques » (onglet Progrès) sur 7 jours, 30 jours ou 12 mois : graphiques des pas (avec la ligne d'objectif),
  des habitudes réussies et de l'XP gagnée, jours actifs, record, moyenne, et taux de réussite de chaque habitude.
- Objectif de pas adaptatif, au choix : chaque jour, il suit tes pas des deux dernières semaines (la médiane, plus 10 %),
  sans bouger de plus de 1 000 pas d'un jour à l'autre, entre 3 000 et 20 000 pas.
- Choix du thème : comme le téléphone, toujours clair ou toujours sombre (onglet Progrès > Thème).
- Fêtes à l'écran avec des confettis : nouveau niveau, badge obtenu, défi relevé et nouveau trésor.
  Les animations sont coupées si elles le sont dans les réglages d'accessibilité du téléphone.

## [0.7.0] - 2026-11-27

Widgets et sauvegarde.

### Ajouté
- Widget « Aujourd'hui » pour l'écran d'accueil : la série, les pas du jour et les choses à faire,
  à cocher d'un geste sans ouvrir l'appli (XP et or compris).
- Petit widget « Pas et série » : les pas du jour avec leur objectif, la série et le niveau.
- Les widgets se mettent à jour dès qu'une tâche, une habitude ou les pas changent, et au moins toutes les 30 minutes.
- Sauvegarde (onglet Progrès) : exporter toutes les données (tâches, habitudes, pas, jeu, voyage, réglages)
  dans un fichier JSON rangé où l'on veut, et les restaurer sur ce téléphone ou un nouveau.
- La restauration demande confirmation, vérifie le fichier et se fait en tout ou rien : un fichier abîmé ne change rien.

## [0.6.0] - 2026-11-26

Défis et trésors.

### Ajouté
- Défis de la semaine, du lundi au dimanche, dans l'onglet Progrès : 70 000 pas (« La route de la soie »),
  sport 7 jours d'affilée (« Esprit olympique »), actif 5 jours (« Kaizen »), 10 tâches, 3 tâches difficiles
  (« Les travaux d'Hercule ») et 15 habitudes (« Le rituel du maté »).
- Chaque défi relevé rapporte un bonus de 30 à 80 XP, avec l'or qui va avec, versé aussitôt.
- 17 trésors rares venus des cultures du monde (boussole portugaise, bol raku, verre de Murano, œuf de Fabergé, moaï…),
  gagnés avec les niveaux, les séries, les badges et les défis. Rares, épiques ou légendaires, chacun a son histoire
  et son anecdote « Le savais-tu ? ».
- Le carnet de voyage, dans l'onglet Voyage, réunit les souvenirs des escales et les trésors.
- Un nouveau trésor est annoncé dès qu'il est gagné, où que l'on soit dans l'appli.
- 2 nouveaux badges : « Défi relevé » (1 défi) et « Aventurier » (10 défis).

## [0.5.0] - 2026-11-26

Le tour du monde.

### Ajouté
- Onglet « Voyage » : tes pas te font faire le tour du monde vers l'est, de Paris à Paris,
  en 25 escales (environ 700 km de marche ; les premières escales sont proches).
- Pour chaque escale : son architecture, sa culture et une anecdote « Le savais-tu ? ».
- Un souvenir typique à rapporter de chaque pays (daruma, babouches, tapis persan, pandeiro…), réunis dans une collection.
- Carte du monde en pointillés dessinée par l'appli, sans service en ligne : trajets en arcs, chemin parcouru, position, prochaine escale.
- Chaque escale atteinte rapporte 15 XP et 3 pièces d'or.
- 2 nouveaux badges : « En route » (5 escales) et « Tour du monde » (les 25 escales).

### Corrigé
- La cloche des rappels est alignée à droite de l'écran Aujourd'hui.

## [0.4.0] - 2026-11-26

Étape 4 : les rappels.

### Ajouté
- Rappel du matin : le programme de la journée (tâches, retards, habitudes, série en cours).
- Rappel du soir : ce qui reste à faire, seulement s'il reste quelque chose, avec une alerte quand la série est en jeu.
- Bouton « Fait » dans le rappel du soir pour valider une tâche ou une habitude sans ouvrir l'appli, XP et or compris.
- Écran « Rappels » (cloche en haut de l'écran Aujourd'hui) : activer chaque rappel, choisir son heure, recevoir un essai.
- Les habitudes à fréquence souple (3 fois par semaine…) ne sont rappelées que si leur quota n'est pas atteint.
- Les rappels sont désactivés par défaut ; l'autorisation des notifications n'est demandée qu'en les activant.

## [0.3.0] - 2026-11-26

Étape 3 : le jeu.

### Ajouté
- Expérience et or à chaque tâche validée, habitude réussie et objectif de pas atteint, selon la difficulté.
- Niveaux, avec la progression visible en haut de l'écran Aujourd'hui.
- Boutique de récompenses personnelle : ajouter, modifier, prendre une récompense avec son or.
- Série de jours avec jours de repos : un jour raté ne casse pas la série (1 jour de repos au départ, 1 de plus tous les 7 jours actifs, 2 au plus).
- 10 badges à débloquer.
- Choix de la difficulté des tâches et des habitudes.

### Modifié
- Base de données en version 3, avec migration qui conserve tout.
- Annuler une validation retire aussi l'XP et l'or gagnés.
- APK bien plus léger (4 Mo au lieu de 48) : le code et les ressources inutilisés sont retirés à la construction (R8).

### Projet
- Chaque APK est installé sur un émulateur et parcouru automatiquement avant d'être publié.
- Mises à jour des dépendances regroupées une fois par mois.
- README en anglais.

## [0.2.0] - 2026-11-25

Étape 2 : habitudes et pas.

### Ajouté
- Habitudes à la manière de Loop Habit Tracker : oui/non ou chiffrées, fréquence souple
  (chaque jour, X fois par semaine ou par mois), cases des 5 derniers jours, 6 modèles prêts.
- Score de force de chaque habitude, calculé avec la formule de Loop.
- Pas lus dans Health Connect, avec le capteur du téléphone en secours : objectif réglable,
  kilomètres du jour, 7 derniers jours, distance totale.
- Pas et habitudes du jour sur l'écran Aujourd'hui.

### Modifié
- Base de données en version 2, avec migration qui conserve les tâches.

### Projet
- README de présentation avec captures d'écran générées automatiquement.
- Versions numérotées par étape, notes de version tirées de ce journal.
- APK d'aperçu des pull requests supprimés automatiquement à leur fermeture.
- Clé de signature fournie par les secrets du dépôt.

## [0.1.0] - 2026-11-25

Étape 1 : les tâches.

### Ajouté
- Écran Aujourd'hui avec progression du jour et saisie rapide.
- Tâches avec priorité en couleur, échéance, sous-tâches et listes, à la manière de Tasks.org.
- Répétition : chaque jour, tous les N jours, certains jours de la semaine, chaque mois, à partir de la fin.
- Stockage local (Room), page Crédits et licence GPL-3.0.
- Construction et publication automatiques de l'APK avec GitHub Actions.

[0.5.0]: https://github.com/rliu-labs/motivation-app/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/rliu-labs/motivation-app/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/rliu-labs/motivation-app/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/rliu-labs/motivation-app/releases/tag/v0.2.0
