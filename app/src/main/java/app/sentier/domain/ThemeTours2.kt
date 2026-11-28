/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Deuxième lot de voyages à thème : la route des vins et les châteaux de la Loire. */
object ThemeTours2 {

    val vins = Journey(
        id = "vins",
        title = "Route des vins",
        kind = JourneyKind.THEME,
        tagline = "Des caves de Champagne aux chais de Cognac, par l'Alsace, la Bourgogne, le Rhône et le Bordelais.",
        keyBase = 24_000L,
        area = MapArea(latTop = 49.6, latBottom = 42.8, lonLeft = -1.6, lonRight = 7.9),
        requires = "france",
        stops = listOf(
            Stop(
                "Épernay", "France", 0.0, 49.04, 3.96,
                "Les maisons de champagne bordent l'avenue de Champagne ; sous leurs pieds, 110 kilomètres de caves creusées dans la craie.",
                "Dans la craie, il fait 12 degrés toute l'année : la température idéale pour laisser vieillir les bouteilles.",
                "Les collectionneurs de capsules de bouchons de champagne ont un nom : les placomusophiles.",
                Souvenir("Capsule de champagne", "La petite plaque ronde qui coiffe le bouchon, à collectionner.", "wine"),
            ),
            Stop(
                "Hautvillers", "France", 4.0, 49.08, 3.94,
                "Un village perché au milieu des vignes, aux enseignes de fer forgé, autour d'une ancienne abbaye.",
                "Dom Pérignon, moine de l'abbaye, y améliora l'art d'assembler les raisins de plusieurs coteaux.",
                "On dit qu'il a inventé le champagne ; en réalité, il cherchait plutôt à éviter les bulles, qui faisaient éclater les bouteilles.",
                Souvenir("Enseigne en fer forgé", "Une petite enseigne de vigneron.", "art"),
            ),
            Stop(
                "Riquewihr", "France", 30.0, 48.17, 7.30,
                "Des maisons à colombages aux couleurs vives, entourées de remparts et de vignes, sur la route des vins d'Alsace.",
                "La route des vins d'Alsace serpente sur 170 kilomètres au pied des Vosges.",
                "Les cigognes, symboles de l'Alsace, reviennent chaque printemps nicher sur les toits et les clochers.",
                Souvenir("Cigogne en peluche", "L'oiseau porte-bonheur de l'Alsace.", "toy"),
            ),
            Stop(
                "Clos de Vougeot", "France", 46.0, 47.17, 4.96,
                "Un château au milieu d'un vignoble entouré de murs, avec d'immenses pressoirs de bois du Moyen Âge.",
                "Les moines cisterciens y ont planté les vignes au XIIe siècle et étudié chaque parcelle de terre.",
                "La confrérie des Chevaliers du Tastevin y tient ses banquets depuis les années 1940.",
                Souvenir("Tastevin", "La petite coupe d'argent qui sert à goûter le vin.", "wine"),
            ),
            Stop(
                "Beaune", "France", 52.0, 47.02, 4.84,
                "Les Hospices de Beaune, ancien hôpital de 1443, et leurs toits de tuiles vernissées aux motifs colorés.",
                "La Bourgogne est découpée en « climats », de petites parcelles de vigne inscrites à l'UNESCO.",
                "Chaque novembre, les Hospices vendent leur vin aux enchères pour une œuvre de charité, depuis 1859.",
                Souvenir("Tuile vernissée", "Une tuile aux couleurs des toits de Bourgogne.", "art"),
            ),
            Stop(
                "Châteauneuf-du-Pape", "France", 80.0, 44.06, 4.83,
                "Les ruines du château d'été des papes d'Avignon dominent les vignes.",
                "Les vignes poussent entre de gros galets ronds qui gardent la chaleur du soleil pour la nuit.",
                "En 1954, le maire a interdit par arrêté aux soucoupes volantes d'atterrir sur la commune.",
                Souvenir("Galet roulé", "Un galet des vignes de Châteauneuf, encore tiède de soleil.", "jewel"),
            ),
            Stop(
                "Limoux", "France", 98.0, 43.05, 2.22,
                "Une petite ville au bord de l'Aude, avec son pont de pierre et sa place à arcades.",
                "Son carnaval est l'un des plus longs du monde : il dure de janvier à mars.",
                "Des moines y auraient produit dès 1531 un vin à bulles, la blanquette, bien avant le champagne.",
                Souvenir("Masque du carnaval", "Un masque des fêtes de Limoux.", "mask"),
            ),
            Stop(
                "Saint-Émilion", "France", 124.0, 44.89, -0.16,
                "Une église monolithe creusée dans la roche au XIIe siècle, sous un clocher qui domine le village.",
                "Ses vignes ont été le premier paysage viticole inscrit à l'UNESCO, en 1999.",
                "Les macarons de Saint-Émilion y sont fabriqués selon une recette de religieuses du XVIIe siècle.",
                Souvenir("Macarons de Saint-Émilion", "De petits gâteaux aux amandes, sur leur papier.", "food"),
            ),
            Stop(
                "Bordeaux", "France", 130.0, 44.86, -0.55,
                "La Cité du Vin, ouverte en 2016, a une forme qui évoque le vin qui tourne dans un verre.",
                "Les vignobles du Bordelais comptent plusieurs milliers de châteaux viticoles.",
                "Les vins de Bordeaux partent par la Garonne vers l'Angleterre depuis le Moyen Âge.",
                Souvenir("Carafe", "Une carafe de verre pour laisser respirer le vin.", "wine"),
            ),
            Stop(
                "Cognac", "France", 150.0, 45.69, -0.33,
                "Des chais de pierre au bord de la Charente, où l'eau-de-vie vieillit dans des fûts de chêne.",
                "Chaque année, environ 2 % de l'eau-de-vie s'évapore des fûts : on l'appelle « la part des anges ».",
                "Cette évaporation nourrit un petit champignon qui noircit les murs et les toits de la ville.",
                Souvenir("Fût miniature", "Le trophée de ceux qui ont suivi la route des vins : un petit tonneau de chêne.", "wine"),
            ),
        ),
    )

    val loire = Journey(
        id = "loire",
        title = "Châteaux de la Loire",
        kind = JourneyKind.THEME,
        tagline = "D'Orléans à Saumur, de château en château, par Chambord, Chenonceau et les jardins de Villandry.",
        keyBase = 25_000L,
        area = MapArea(latTop = 48.1, latBottom = 46.9, lonLeft = -0.4, lonRight = 2.2),
        requires = "france",
        stops = listOf(
            Stop(
                "Orléans", "France", 0.0, 47.90, 1.91,
                "La cathédrale Sainte-Croix et ses tours gothiques dominent les quais de la Loire.",
                "Chaque printemps, les fêtes johanniques célèbrent Jeanne d'Arc, depuis le XVe siècle.",
                "En 1429, Jeanne d'Arc délivra la ville assiégée : on l'appelle depuis « la Pucelle d'Orléans ».",
                Souvenir("Statuette de Jeanne d'Arc", "La libératrice d'Orléans, à cheval.", "art"),
            ),
            Stop(
                "Chambord", "France", 8.0, 47.62, 1.52,
                "Le plus grand des châteaux de la Loire : 426 pièces, 282 cheminées et 77 escaliers.",
                "Son parc, peuplé de cerfs et de sangliers, est le plus grand parc forestier clos d'Europe.",
                "Le mur qui l'entoure mesure 32 kilomètres, le plus long de France.",
                Souvenir("Cerf de bronze", "Le roi de la forêt de Chambord.", "art"),
            ),
            Stop(
                "Cheverny", "France", 14.0, 47.50, 1.46,
                "Un château classique en pierre blanche, toujours habité par la même famille depuis plus de cinq siècles.",
                "Sa meute d'une centaine de chiens de chasse reçoit son repas chaque jour devant les visiteurs.",
                "Hergé s'en est inspiré pour dessiner Moulinsart, le château du capitaine Haddock.",
                Souvenir("Bande dessinée", "Un album d'aventures au château.", "book"),
            ),
            Stop(
                "Blois", "France", 20.0, 47.59, 1.33,
                "Le château royal et son escalier de François Ier, une spirale de pierre ouverte sur la cour.",
                "Sept rois et dix reines de France y ont vécu.",
                "En face, la Maison de la magie fait régulièrement sortir des dragons de ses fenêtres.",
                Souvenir("Baguette de magicien", "Pour faire apparaître des dragons.", "toy"),
            ),
            Stop(
                "Chaumont-sur-Loire", "France", 28.0, 47.48, 1.18,
                "Un château aux tours rondes perché au-dessus de la Loire, entouré d'un grand parc.",
                "Chaque année depuis 1992, un festival international des jardins y présente des jardins inventés par des artistes.",
                "Catherine de Médicis l'échangea contre Chenonceau avec Diane de Poitiers.",
                Souvenir("Bouquet de fleurs séchées", "Un bouquet des jardins de Chaumont.", "spice"),
            ),
            Stop(
                "Amboise", "France", 38.0, 47.41, 0.98,
                "Le château royal domine la Loire ; la chapelle Saint-Hubert abrite la tombe de Léonard de Vinci.",
                "Les rois de France y ont fait venir des artistes italiens et y ont introduit la Renaissance.",
                "En 1498, le roi Charles VIII y mourut après s'être cogné la tête contre le linteau d'une porte.",
                Souvenir("Blason royal", "Un écu bleu semé de fleurs de lys dorées.", "flag"),
            ),
            Stop(
                "Clos Lucé", "France", 40.0, 47.41, 0.99,
                "Le manoir de brique rose où Léonard de Vinci vécut ses trois dernières années, de 1516 à 1519.",
                "Dans le parc, des maquettes géantes font revivre ses inventions : pont tournant, char, machine volante.",
                "Léonard avait apporté avec lui la Joconde, qui n'a plus jamais quitté la France.",
                Souvenir("Maquette de machine volante", "Une maquette de bois d'après les dessins de Léonard.", "toy"),
            ),
            Stop(
                "Chenonceau", "France", 48.0, 47.32, 1.07,
                "Le « château des Dames », dont la galerie enjambe le Cher sur une suite d'arches.",
                "Diane de Poitiers puis Catherine de Médicis l'ont embelli de jardins et de salles de bal.",
                "Pendant la Seconde Guerre mondiale, la ligne de démarcation suivait le Cher : la galerie permettait de passer.",
                Souvenir("Rose de Chenonceau", "Une rose des jardins de Diane.", "spice"),
            ),
            Stop(
                "Villandry", "France", 64.0, 47.34, 0.51,
                "Des jardins Renaissance dessinés en carrés de buis, de fleurs et de légumes, au pied du château.",
                "Le potager décoratif mêle choux, salades et fleurs en motifs géométriques.",
                "Le potager compte neuf grands carrés, replantés deux fois par an.",
                Souvenir("Panier de légumes", "Des légumes du potager de Villandry.", "food"),
            ),
            Stop(
                "Azay-le-Rideau", "France", 70.0, 47.26, 0.47,
                "Un château Renaissance posé sur une île de l'Indre, qui se reflète dans un miroir d'eau.",
                "Ses façades de tuffeau blanc sont ornées de salamandres et d'hermines.",
                "Balzac l'a décrit comme « un diamant taillé à facettes, serti par l'Indre ».",
                Souvenir("Petit miroir", "Un miroir de poche, comme l'eau qui entoure le château.", "jewel"),
            ),
            Stop(
                "Fontevraud", "France", 96.0, 47.18, 0.05,
                "La plus grande cité monastique d'Europe, avec son cloître, son église et ses cuisines romanes.",
                "Pendant des siècles, l'abbaye fut dirigée par des abbesses, qui commandaient aussi aux moines.",
                "Richard Cœur de Lion, sa mère Aliénor d'Aquitaine et son père Henri II y reposent.",
                Souvenir("Gisant miniature", "Une petite statue couchée, comme celles des rois de l'abbaye.", "art"),
            ),
            Stop(
                "Saumur", "France", 104.0, 47.26, -0.08,
                "Le château blanc aux tours pointues, peint dans « Les Très Riches Heures du duc de Berry ».",
                "L'École nationale d'équitation et son Cadre noir présentent des figures de dressage célèbres.",
                "Dans les caves creusées dans le tuffeau, on cultive des champignons et l'on fait vieillir le vin.",
                Souvenir("Fer à cheval", "Le trophée de ceux qui ont parcouru les châteaux de la Loire.", "jewel"),
            ),
        ),
    )

    val all: List<Journey> = listOf(vins, loire)
}
