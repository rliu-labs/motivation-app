/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Les voyages à thème : le chemin de Compostelle, les capitales d'Europe et la route de la soie. */
object ThemeTours {

    val compostelle = Journey(
        id = "compostelle",
        title = "Chemin de Compostelle",
        kind = JourneyKind.THEME,
        tagline = "Du Puy-en-Velay au cap Finisterre, sur les pas des pèlerins, par les Pyrénées et la Meseta.",
        keyBase = 21_000L,
        area = MapArea(latTop = 46.0, latBottom = 41.8, lonLeft = -9.8, lonRight = 4.6),
        requires = "france",
        stops = listOf(
            Stop(
                "Le Puy-en-Velay", "France", 0.0, 45.04, 3.88,
                "La cathédrale romane et sa Vierge noire dominent la ville ; une chapelle se dresse au sommet d'une aiguille de lave.",
                "Les pèlerins partent d'ici chaque matin après une bénédiction, la coquille accrochée au sac.",
                "En 951, l'évêque Godescalc partit du Puy : c'est le premier pèlerin de Compostelle dont on connaît le nom.",
                Souvenir("Lentilles vertes du Puy", "Les petites lentilles qui poussent sur les sols volcaniques du Velay.", "food"),
            ),
            Stop(
                "Conques", "France", 8.0, 44.60, 2.40,
                "L'abbatiale Sainte-Foy et son tympan du Jugement dernier, avec plus d'une centaine de personnages sculptés.",
                "Le village de pierre et d'ardoise n'a presque pas changé depuis le Moyen Âge.",
                "Ses vitraux modernes, en verre blanc translucide, ont été créés par le peintre Pierre Soulages.",
                Souvenir("Statuette de sainte Foy", "La réplique de la statue d'or du trésor de Conques.", "art"),
            ),
            Stop(
                "Moissac", "France", 22.0, 44.10, 1.08,
                "Le cloître de l'abbaye, l'un des plus beaux du monde roman, aligne 76 chapiteaux sculptés.",
                "Le chasselas de Moissac, un raisin doré, fut le premier fruit à recevoir une appellation d'origine.",
                "Les chapiteaux racontent la Bible en images, pour les pèlerins qui ne savaient pas lire.",
                Souvenir("Grappe de chasselas", "Le raisin doré des coteaux du Quercy.", "food"),
            ),
            Stop(
                "Saint-Jean-Pied-de-Port", "France", 36.0, 43.16, -1.24,
                "Une ville fortifiée aux maisons de grès rose, au bord de la Nive, avec sa porte Saint-Jacques.",
                "Les pèlerins y font tamponner leur crédenciale, le carnet qui prouve leur passage.",
                "C'est la dernière étape avant les Pyrénées : la montée vers l'Espagne fait 1 200 mètres de dénivelé.",
                Souvenir("Crédenciale", "Le carnet du pèlerin, rempli de tampons d'étape.", "passport"),
            ),
            Stop(
                "Roncevaux", "Espagne", 42.0, 43.01, -1.32,
                "Une collégiale gothique et un vieil hospice accueillent les marcheurs au col des Pyrénées.",
                "La « Chanson de Roland » raconte la bataille qui s'y déroula en 778.",
                "La légende dit que Roland, blessé, souffla dans son cor si fort qu'il se rompit les tempes.",
                Souvenir("Cor de Roland", "Un petit cor de corne, comme celui du chevalier.", "music"),
            ),
            Stop(
                "Pampelune", "Espagne", 52.0, 42.82, -1.64,
                "L'hôtel de ville baroque, sur une place d'où part chaque été la fête de San Fermín.",
                "Pendant les fêtes, tout le monde s'habille en blanc avec un foulard rouge autour du cou.",
                "L'écrivain Ernest Hemingway a rendu ces fêtes célèbres dans son roman « Le soleil se lève aussi ».",
                Souvenir("Foulard rouge", "Le foulard des fêtes de San Fermín.", "textile"),
            ),
            Stop(
                "Puente la Reina", "Espagne", 58.0, 42.67, -1.81,
                "Un pont roman en dos d'âne aux six arches, construit au XIe siècle pour les pèlerins.",
                "Les chemins venus de France s'y rejoignent pour ne plus former qu'une seule route.",
                "Le pont aurait été offert par une reine de Navarre, d'où le nom de la ville : « le pont de la Reine ».",
                Souvenir("Pierre du chemin", "Un caillou que les pèlerins portent pour le déposer plus loin.", "jewel"),
            ),
            Stop(
                "Burgos", "Espagne", 74.0, 42.34, -3.70,
                "La cathédrale gothique et ses flèches de dentelle de pierre, inscrite à l'UNESCO.",
                "Le Cid, héros de la reconquête chrétienne, est enterré dans la cathédrale.",
                "Une horloge y abrite le Papamoscas, un personnage qui ouvre la bouche à chaque heure.",
                Souvenir("Fromage de Burgos", "Un fromage frais et blanc de brebis.", "food"),
            ),
            Stop(
                "León", "Espagne", 92.0, 42.60, -5.57,
                "La cathédrale est surnommée la « maison de lumière » : près de 1 800 m² de vitraux médiévaux.",
                "Après la Meseta, plateau immense et sans arbres, les pèlerins y font souvent une pause.",
                "Antoni Gaudí y a construit un bâtiment, la Casa Botines, l'une de ses rares œuvres hors de Catalogne.",
                Souvenir("Éclat de vitrail", "Un morceau de verre bleu et rouge.", "light"),
            ),
            Stop(
                "O Cebreiro", "Espagne", 108.0, 42.71, -7.04,
                "Des pallozas, maisons rondes de pierre aux toits de chaume coniques, au sommet d'un col.",
                "On entre en Galice, terre de brume, de cornemuses et de légendes celtes.",
                "Le village est réputé pour un fromage en forme de toque de chef.",
                Souvenir("Cornemuse galicienne", "La gaita, la cornemuse de Galice.", "music"),
            ),
            Stop(
                "Saint-Jacques-de-Compostelle", "Espagne", 120.0, 42.88, -8.54,
                "La cathédrale baroque où arrivent les pèlerins, sur la place de l'Obradoiro.",
                "Ceux qui ont marché au moins 100 kilomètres reçoivent un certificat en latin : la Compostela.",
                "Le botafumeiro, un encensoir de 53 kilos, y vole d'un bout à l'autre de l'église, tiré par huit hommes.",
                Souvenir("Coquille Saint-Jacques", "Le symbole des pèlerins, cousu sur le sac.", "jewel"),
            ),
            Stop(
                "Finisterre", "Espagne", 128.0, 42.89, -9.25,
                "Un phare au bout d'un cap, face à l'océan, et une borne qui indique le « kilomètre 0 ».",
                "Pour les Romains, c'était la fin de la terre connue : le « Finis Terrae ».",
                "Beaucoup de pèlerins y regardent le soleil se coucher sur l'Atlantique pour clore leur chemin.",
                Souvenir("Bâton de pèlerin", "Le trophée de ceux qui ont marché jusqu'au bout du monde.", "shoe"),
            ),
        ),
    )

    val capitales = Journey(
        id = "capitales",
        title = "Capitales d'Europe",
        kind = JourneyKind.THEME,
        tagline = "De Paris à Lisbonne, douze capitales, de la pyramide du Louvre à la tour de Belém.",
        keyBase = 22_000L,
        area = MapArea(latTop = 53.6, latBottom = 37.8, lonLeft = -10.2, lonRight = 20.0),
        requires = "france",
        stops = listOf(
            Stop(
                "Paris", "France", 0.0, 48.861, 2.336,
                "La pyramide de verre du Louvre, dessinée par Ieoh Ming Pei et inaugurée en 1989, au milieu d'un ancien palais royal.",
                "Le Louvre est le musée le plus visité du monde ; la Joconde y est protégée derrière une vitre.",
                "Une rumeur dit qu'elle compte 666 losanges de verre ; en réalité, il y en a 673.",
                Souvenir("Carte postale de la Joconde", "Le sourire le plus célèbre du monde.", "art"),
            ),
            Stop(
                "Londres", "Royaume-Uni", 10.0, 51.506, -0.075,
                "Le Tower Bridge, pont basculant de 1894 aux deux tours gothiques, enjambe la Tamise.",
                "Les bus rouges à impériale et le thé de l'après-midi font partie de la vie londonienne.",
                "En 1952, un bus a dû sauter d'une moitié du pont à l'autre, qui commençait à se lever.",
                Souvenir("Bus rouge miniature", "Un bus londonien à deux étages.", "car"),
            ),
            Stop(
                "Bruxelles", "Belgique", 22.0, 50.847, 4.352,
                "La Grand-Place et ses maisons des corporations aux façades dorées, autour de l'hôtel de ville gothique.",
                "La ville accueille la Commission européenne et une partie du Parlement européen.",
                "Le Manneken-Pis, une statue de 61 centimètres, possède plus de mille costumes.",
                Souvenir("Drapeau européen", "Douze étoiles d'or sur fond bleu.", "flag"),
            ),
            Stop(
                "Luxembourg", "Luxembourg", 30.0, 49.611, 6.131,
                "Une forteresse perchée sur des falaises, percée de 17 kilomètres de galeries souterraines, les casemates.",
                "On y parle trois langues : le luxembourgeois, le français et l'allemand.",
                "La Cour de justice de l'Union européenne siège dans cette ville d'à peine 130 000 habitants.",
                Souvenir("Timbre du Grand-Duché", "Un timbre à l'effigie du grand-duc.", "flag"),
            ),
            Stop(
                "Berlin", "Allemagne", 52.0, 52.521, 13.409,
                "La tour de télévision de l'Alexanderplatz, haute de 368 mètres, avec sa boule d'acier.",
                "L'East Side Gallery, le plus long morceau du Mur encore debout, est couverte de fresques sur 1,3 kilomètre.",
                "Le Mur, qui coupait la ville en deux depuis 1961, est tombé le 9 novembre 1989.",
                Souvenir("Morceau du Mur", "Un éclat de béton peint.", "art"),
            ),
            Stop(
                "Vienne", "Autriche", 64.0, 48.217, 16.396,
                "La grande roue du Prater, haute de 65 mètres, tourne depuis 1897.",
                "Les cafés viennois, inscrits au patrimoine immatériel, servent le café avec un verre d'eau.",
                "La Sachertorte, un gâteau au chocolat et à l'abricot, a été inventée en 1832 par un apprenti de 16 ans.",
                Souvenir("Sachertorte", "Le célèbre gâteau au chocolat de Vienne.", "food"),
            ),
            Stop(
                "Bratislava", "Slovaquie", 68.0, 48.142, 17.100,
                "Un château blanc carré aux quatre tours d'angle, surnommé la « table renversée », domine le Danube.",
                "C'est la seule capitale qui touche deux autres pays, l'Autriche et la Hongrie.",
                "Dans la vieille ville, Čumil, un ouvrier de bronze, sort la tête d'une bouche d'égout.",
                Souvenir("Statuette de Čumil", "L'ouvrier de bronze qui sort d'une bouche d'égout.", "toy"),
            ),
            Stop(
                "Budapest", "Hongrie", 80.0, 47.499, 19.044,
                "Le pont des Chaînes, inauguré en 1849, fut le premier pont permanent sur le Danube à Budapest.",
                "Le soir, les ponts et le château de Buda s'illuminent au-dessus du fleuve.",
                "Selon la légende, le sculpteur des lions du pont aurait oublié de leur mettre une langue.",
                Souvenir("Lion du pont", "Une petite statuette de lion de pierre.", "toy"),
            ),
            Stop(
                "Ljubljana", "Slovénie", 96.0, 46.051, 14.506,
                "Le Triple Pont, trois passerelles côte à côte dessinées par l'architecte Jože Plečnik.",
                "Le dragon, emblème de la ville, garde le pont qui porte son nom.",
                "La légende dit que Jason et les Argonautes ont terrassé un dragon dans les marais de Ljubljana.",
                Souvenir("Dragon de Ljubljana", "Un petit dragon vert, emblème de la ville.", "toy"),
            ),
            Stop(
                "Cité du Vatican", "Vatican", 114.0, 41.902, 12.454,
                "La basilique Saint-Pierre et sa coupole dessinée par Michel-Ange, la plus haute de Rome.",
                "C'est le plus petit État du monde : moins d'un demi-kilomètre carré.",
                "Sa garde est assurée depuis 1506 par des soldats suisses en uniforme rayé jaune, bleu et rouge.",
                Souvenir("Figurine de garde suisse", "Un garde en uniforme rayé, hallebarde à la main.", "toy"),
            ),
            Stop(
                "Madrid", "Espagne", 144.0, 40.420, -3.689,
                "La Puerta de Alcalá, porte de granit du XVIIIe siècle, au bord du parc du Retiro.",
                "Le soir du Nouvel An, on avale douze grains de raisin aux douze coups de minuit de la Puerta del Sol.",
                "Une plaque sur la Puerta del Sol marque le « kilomètre zéro » des routes d'Espagne.",
                Souvenir("Éventail", "Un éventail peint, pour les chaudes journées d'été.", "art"),
            ),
            Stop(
                "Lisbonne", "Portugal", 160.0, 38.692, -9.216,
                "La tour de Belém, petite forteresse de pierre blanche au bord du Tage, d'où partaient les navigateurs.",
                "Les pastéis de Belém, tartelettes à la crème, sont faits selon une recette gardée secrète depuis 1837.",
                "Vasco de Gama partit tout près, en 1497, pour ouvrir la route maritime des Indes.",
                Souvenir("Pastel de nata", "Le trophée de ceux qui ont parcouru les capitales : une tartelette dorée.", "food"),
            ),
        ),
    )

    val soie = Journey(
        id = "soie",
        title = "Route de la soie",
        kind = JourneyKind.THEME,
        tagline = "De Venise à Xi'an, sur les pas des caravanes, par les bazars, les déserts et les oasis.",
        keyBase = 23_000L,
        area = MapArea(latTop = 48.0, latBottom = 32.0, lonLeft = 10.0, lonRight = 112.0),
        requires = "france",
        stops = listOf(
            Stop(
                "Venise", "Italie", 0.0, 45.44, 12.34,
                "Les palais des marchands bordent le Grand Canal, enrichis par le commerce avec l'Orient.",
                "Au marché du Rialto, on vendait autrefois le poivre, la cannelle et la soie venus d'Asie.",
                "Marco Polo en partit en 1271 et raconta son voyage en Chine dans « Le Livre des merveilles ».",
                Souvenir("Carnet de Marco Polo", "Un carnet de voyage relié de cuir.", "book"),
            ),
            Stop(
                "Murano", "Italie", 4.0, 45.46, 12.35,
                "Des ateliers de verriers bordent les canaux de l'île depuis la fin du XIIIe siècle.",
                "Les perles de verre de Venise s'échangeaient jusqu'en Asie et en Afrique contre des épices.",
                "Les maîtres verriers n'avaient pas le droit de quitter la République, pour garder leurs secrets.",
                Souvenir("Perle de Murano", "Une perle de verre aux mille couleurs.", "jewel"),
            ),
            Stop(
                "Istanbul", "Turquie", 16.0, 41.01, 28.97,
                "Le Grand Bazar, l'un des plus anciens marchés couverts du monde, compte environ 4 000 boutiques.",
                "Le thé se boit à toute heure, dans de petits verres en forme de tulipe.",
                "Vers 552, des moines auraient rapporté de Chine des œufs de vers à soie cachés dans des cannes creuses.",
                Souvenir("Foulard de soie", "Un foulard aux motifs de tulipes.", "textile"),
            ),
            Stop(
                "Sultanhanı", "Turquie", 30.0, 38.25, 33.55,
                "Un caravansérail seldjoukide de 1229, aux murs de pierre et au grand portail sculpté.",
                "Les caravansérails jalonnaient la route environ tous les 30 kilomètres, une journée de marche de chameau.",
                "Les voyageurs y étaient logés et nourris gratuitement pendant trois jours.",
                Souvenir("Clochette de chameau", "La clochette de bronze qui annonçait les caravanes.", "music"),
            ),
            Stop(
                "Tabriz", "Iran", 48.0, 38.08, 46.29,
                "Son bazar couvert, sous des centaines de coupoles de brique, est l'un des plus grands du monde.",
                "Les tapis de Tabriz, noués à la main, sont réputés depuis des siècles.",
                "Marco Polo y passa et la décrivit comme une grande ville de marchands et d'artisans de la soie.",
                Souvenir("Safran", "L'épice la plus chère du monde, cueillie fleur par fleur.", "spice"),
            ),
            Stop(
                "Boukhara", "Ouzbékistan", 72.0, 39.77, 64.42,
                "Le minaret Kalon, haut de 47 mètres, se dresse depuis 1127 au-dessus de la vieille ville.",
                "Le plov, riz cuit avec de la viande, des carottes et des épices, se prépare dans un grand chaudron.",
                "Selon la légende, Gengis Khan aurait épargné le minaret après s'être incliné pour ramasser son chapeau.",
                Souvenir("Calotte brodée", "Le petit chapeau carré brodé des Ouzbeks.", "textile"),
            ),
            Stop(
                "Samarcande", "Ouzbékistan", 80.0, 39.65, 66.98,
                "La place du Registan et ses trois médersas couvertes de faïences bleues et dorées.",
                "Les artisans y fabriquent encore du papier à partir de l'écorce du mûrier.",
                "C'est par Samarcande que la fabrication du papier, venue de Chine, aurait gagné l'Occident.",
                Souvenir("Papier de Samarcande", "Une feuille de papier de mûrier.", "book"),
            ),
            Stop(
                "Kachgar", "Chine", 100.0, 39.47, 75.99,
                "La mosquée Id Kah, la plus grande de Chine, et les maisons de terre de la vieille ville.",
                "Son marché du dimanche attire les éleveurs de moutons, de chevaux et de chameaux.",
                "Depuis plus de deux mille ans, l'oasis est le carrefour des routes qui contournent le désert.",
                Souvenir("Pain nan", "Le pain rond cuit contre les parois d'un four en terre.", "food"),
            ),
            Stop(
                "Dunhuang", "Chine", 124.0, 40.14, 94.66,
                "Les grottes de Mogao, près de 500 sanctuaires bouddhiques creusés dans une falaise et peints de fresques.",
                "Au pied des dunes de sable chantant, un petit lac en forme de croissant ne s'est jamais asséché.",
                "On y a trouvé le plus ancien livre imprimé daté, un sûtra de l'an 868.",
                Souvenir("Peinture de grotte", "La reproduction d'une fresque de Mogao.", "art"),
            ),
            Stop(
                "Jiayuguan", "Chine", 132.0, 39.80, 98.29,
                "Une forteresse de 1372 aux pavillons de bois, à l'extrémité ouest de la Grande Muraille.",
                "On l'appelle « la première passe sous le ciel ».",
                "La légende dit qu'il ne resta qu'une seule brique à la fin du chantier ; elle est toujours posée sur une porte.",
                Souvenir("Lanterne rouge", "Une lanterne de papier rouge.", "light"),
            ),
            Stop(
                "Xi'an", "Chine", 156.0, 34.34, 108.94,
                "L'armée de terre cuite : environ 8 000 soldats grandeur nature gardent le tombeau du premier empereur.",
                "Ancienne capitale de la Chine, c'est le point de départ de la route de la soie.",
                "L'armée a été découverte en 1974 par des paysans qui creusaient un puits.",
                Souvenir("Guerrier de terre cuite", "Le trophée de ceux qui ont suivi toute la route de la soie.", "art"),
            ),
        ),
    )

    val all: List<Journey> = listOf(compostelle, capitales, soie)
}
