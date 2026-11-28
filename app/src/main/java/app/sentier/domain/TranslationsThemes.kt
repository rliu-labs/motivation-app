/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Les voyages à thème en anglais (voir [ThemeTours]). */
object ThemeToursEn {
    val all: Map<String, JourneyEn> by lazy {
        mapOf("compostelle" to camino, "capitales" to capitals, "soie" to silkRoad)
    }

    private val camino = JourneyEn(
        "Way of St James",
        "From Le Puy-en-Velay to Cape Finisterre, in the footsteps of pilgrims, over the Pyrenees and across the Meseta.",
        listOf(
            StopEn(
                "Le Puy-en-Velay", "France",
                "The Romanesque cathedral and its Black Madonna tower over the town; a chapel stands on top of a needle of lava.",
                "Pilgrims set off from here every morning after a blessing, a scallop shell hanging from their pack.",
                "In 951, Bishop Godescalc left Le Puy: he is the first pilgrim to Santiago whose name we know.",
                "Green lentils of Le Puy", "The small lentils that grow on the volcanic soils of the Velay.",
            ),
            StopEn(
                "Conques", "France",
                "The abbey church of Sainte-Foy and its Last Judgement tympanum, with more than a hundred carved figures.",
                "The village of stone and slate has hardly changed since the Middle Ages.",
                "Its modern stained-glass windows, in translucent white glass, were created by the painter Pierre Soulages.",
                "Statuette of Saint Foy", "A replica of the golden statue from the treasury of Conques.",
            ),
            StopEn(
                "Moissac", "France",
                "The abbey cloister, one of the finest of the Romanesque world, lines up 76 carved capitals.",
                "Moissac's Chasselas, a golden grape, was the first fruit to receive a protected designation of origin.",
                "The capitals tell the Bible in pictures, for pilgrims who could not read.",
                "Bunch of Chasselas", "The golden grape of the Quercy hillsides.",
            ),
            StopEn(
                "Saint-Jean-Pied-de-Port", "France",
                "A fortified town of pink sandstone houses on the banks of the Nive, with its Saint-Jacques gate.",
                "Pilgrims have their credencial stamped there, the booklet that proves where they passed.",
                "It is the last stop before the Pyrenees: the climb into Spain gains 1,200 metres.",
                "Credencial", "The pilgrim's booklet, full of stage stamps.",
            ),
            StopEn(
                "Roncesvalles", "Spain",
                "A Gothic collegiate church and an old hospice welcome walkers at the Pyrenean pass.",
                "The “Song of Roland” tells of the battle that took place there in 778.",
                "Legend says that Roland, wounded, blew his horn so hard that his temples burst.",
                "Roland's horn", "A small horn, like the knight's.",
            ),
            StopEn(
                "Pamplona", "Spain",
                "The Baroque town hall, on a square where the San Fermín festival starts every summer.",
                "During the festival, everyone dresses in white with a red scarf around the neck.",
                "The writer Ernest Hemingway made the festival famous in his novel “The Sun Also Rises”.",
                "Red scarf", "The scarf of the San Fermín festival.",
            ),
            StopEn(
                "Puente la Reina", "Spain",
                "A humpbacked Romanesque bridge with six arches, built in the 11th century for pilgrims.",
                "The roads coming from France meet there and become a single route.",
                "The bridge is said to have been the gift of a queen of Navarre, hence the town's name: “the Queen's bridge”.",
                "Stone from the Way", "A pebble that pilgrims carry to leave further along.",
            ),
            StopEn(
                "Burgos", "Spain",
                "The Gothic cathedral and its spires of stone lace, a UNESCO World Heritage site.",
                "El Cid, hero of the Christian reconquest, is buried in the cathedral.",
                "One of its clocks holds the Papamoscas, a figure that opens its mouth every hour.",
                "Burgos cheese", "A fresh white ewe's milk cheese.",
            ),
            StopEn(
                "León", "Spain",
                "The cathedral is nicknamed the “house of light”: nearly 1,800 m² of medieval stained glass.",
                "After the Meseta, a vast treeless plateau, pilgrims often take a break there.",
                "Antoni Gaudí built a house there, Casa Botines, one of his few works outside Catalonia.",
                "Shard of stained glass", "A piece of blue and red glass.",
            ),
            StopEn(
                "O Cebreiro", "Spain",
                "Pallozas, round stone houses with conical thatched roofs, at the top of a mountain pass.",
                "Here the Way enters Galicia, a land of mist, bagpipes and Celtic legends.",
                "The village is famous for a cheese shaped like a chef's hat.",
                "Galician bagpipe", "The gaita, the bagpipe of Galicia.",
            ),
            StopEn(
                "Santiago de Compostela", "Spain",
                "The Baroque cathedral where pilgrims arrive, on the Praza do Obradoiro.",
                "Those who have walked at least 100 kilometres receive a certificate in Latin: the Compostela.",
                "The botafumeiro, a 53-kilo censer, swings from one end of the church to the other, pulled by eight men.",
                "Scallop shell", "The pilgrims' symbol, sewn on their pack.",
            ),
            StopEn(
                "Finisterre", "Spain",
                "A lighthouse at the end of a cape facing the ocean, and a marker showing “kilometre 0”.",
                "For the Romans, it was the end of the known earth: “Finis Terrae”.",
                "Many pilgrims watch the sun set over the Atlantic there to end their journey.",
                "Pilgrim's staff", "The trophy of those who walked to the end of the world.",
            ),
        ),
    )

    private val capitals = JourneyEn(
        "Capitals of Europe",
        "From Paris to Lisbon, twelve capitals, from the Louvre pyramid to the Belém Tower.",
        listOf(
            StopEn(
                "Paris", "France",
                "The Louvre's glass pyramid, designed by Ieoh Ming Pei and opened in 1989, in the middle of a former royal palace.",
                "The Louvre is the most visited museum in the world; the Mona Lisa is kept behind glass.",
                "A rumour says it has 666 glass panes; in fact there are 673.",
                "Mona Lisa postcard", "The most famous smile in the world.",
            ),
            StopEn(
                "London", "United Kingdom",
                "Tower Bridge, an 1894 bascule bridge with two Gothic towers, spans the Thames.",
                "Red double-decker buses and afternoon tea are part of London life.",
                "In 1952, a bus had to jump from one half of the bridge to the other as it began to rise.",
                "Red bus model", "A two-storey London bus.",
            ),
            StopEn(
                "Brussels", "Belgium",
                "The Grand-Place and its guild houses with gilded façades, around the Gothic town hall.",
                "The city is home to the European Commission and part of the European Parliament.",
                "The Manneken Pis, a 61-centimetre statue, owns more than a thousand costumes.",
                "European flag", "Twelve gold stars on a blue background.",
            ),
            StopEn(
                "Luxembourg", "Luxembourg",
                "A fortress perched on cliffs, pierced by 17 kilometres of underground galleries, the casemates.",
                "Three languages are spoken there: Luxembourgish, French and German.",
                "The Court of Justice of the European Union sits in this city of barely 130,000 people.",
                "Grand Duchy stamp", "A stamp bearing the Grand Duke's portrait.",
            ),
            StopEn(
                "Berlin", "Germany",
                "The television tower on Alexanderplatz, 368 metres tall, with its steel sphere.",
                "The East Side Gallery, the longest stretch of the Wall still standing, is covered in murals for 1.3 kilometres.",
                "The Wall, which had split the city in two since 1961, fell on 9 November 1989.",
                "Piece of the Wall", "A painted chip of concrete.",
            ),
            StopEn(
                "Vienna", "Austria",
                "The Prater giant Ferris wheel, 65 metres tall, has been turning since 1897.",
                "Viennese coffee houses, listed as intangible heritage, serve coffee with a glass of water.",
                "The Sachertorte, a chocolate and apricot cake, was invented in 1832 by a 16-year-old apprentice.",
                "Sachertorte", "Vienna's famous chocolate cake.",
            ),
            StopEn(
                "Bratislava", "Slovakia",
                "A square white castle with four corner towers, nicknamed the “upside-down table”, overlooks the Danube.",
                "It is the only capital that borders two other countries, Austria and Hungary.",
                "In the old town, Čumil, a bronze workman, pokes his head out of a manhole.",
                "Čumil statuette", "The bronze workman peeking out of a manhole.",
            ),
            StopEn(
                "Budapest", "Hungary",
                "The Chain Bridge, opened in 1849, was the first permanent bridge across the Danube in Budapest.",
                "In the evening, the bridges and Buda Castle light up above the river.",
                "Legend has it that the sculptor of the bridge's lions forgot to give them tongues.",
                "Bridge lion", "A small stone lion statuette.",
            ),
            StopEn(
                "Ljubljana", "Slovenia",
                "The Triple Bridge, three footbridges side by side designed by the architect Jože Plečnik.",
                "The dragon, the city's emblem, guards the bridge that bears its name.",
                "Legend says that Jason and the Argonauts slew a dragon in the marshes of Ljubljana.",
                "Ljubljana dragon", "A small green dragon, the city's emblem.",
            ),
            StopEn(
                "Vatican City", "Vatican",
                "St Peter's Basilica and its dome designed by Michelangelo, the tallest in Rome.",
                "It is the smallest state in the world: less than half a square kilometre.",
                "It has been guarded since 1506 by Swiss soldiers in yellow, blue and red striped uniforms.",
                "Swiss Guard figurine", "A guard in a striped uniform, halberd in hand.",
            ),
            StopEn(
                "Madrid", "Spain",
                "The Puerta de Alcalá, an 18th-century granite gate on the edge of Retiro Park.",
                "On New Year's Eve, people swallow twelve grapes on the twelve strokes of midnight from the Puerta del Sol.",
                "A plaque on the Puerta del Sol marks “kilometre zero” of Spain's roads.",
                "Fan", "A painted fan, for hot summer days.",
            ),
            StopEn(
                "Lisbon", "Portugal",
                "The Belém Tower, a small white stone fortress on the Tagus, from where the navigators set sail.",
                "Pastéis de Belém, custard tarts, are made to a recipe kept secret since 1837.",
                "Vasco da Gama set off nearby in 1497 to open the sea route to India.",
                "Pastel de nata", "The trophy of those who toured the capitals: a golden tart.",
            ),
        ),
    )

    private val silkRoad = JourneyEn(
        "Silk Road",
        "From Venice to Xi'an, in the footsteps of the caravans, through bazaars, deserts and oases.",
        listOf(
            StopEn(
                "Venice", "Italy",
                "The merchants' palaces line the Grand Canal, made rich by trade with the East.",
                "At the Rialto market, pepper, cinnamon and silk from Asia were once sold.",
                "Marco Polo left from here in 1271 and told of his journey to China in “The Travels of Marco Polo”.",
                "Marco Polo's notebook", "A leather-bound travel journal.",
            ),
            StopEn(
                "Murano", "Italy",
                "Glassmakers' workshops have lined the island's canals since the end of the 13th century.",
                "Venetian glass beads were traded as far as Asia and Africa in exchange for spices.",
                "Master glassmakers were not allowed to leave the Republic, so that their secrets were kept.",
                "Murano bead", "A glass bead of a thousand colours.",
            ),
            StopEn(
                "Istanbul", "Turkey",
                "The Grand Bazaar, one of the oldest covered markets in the world, has about 4,000 shops.",
                "Tea is drunk at any hour, in small tulip-shaped glasses.",
                "Around 552, monks are said to have brought silkworm eggs back from China hidden in hollow canes.",
                "Silk scarf", "A scarf with tulip patterns.",
            ),
            StopEn(
                "Sultanhanı", "Turkey",
                "A Seljuk caravanserai from 1229, with stone walls and a great carved gateway.",
                "Caravanserais lined the road about every 30 kilometres, a day's walk for a camel.",
                "Travellers were housed and fed there free of charge for three days.",
                "Camel bell", "The bronze bell that announced the caravans.",
            ),
            StopEn(
                "Tabriz", "Iran",
                "Its covered bazaar, under hundreds of brick domes, is one of the largest in the world.",
                "Tabriz carpets, knotted by hand, have been renowned for centuries.",
                "Marco Polo passed through and described it as a great city of merchants and silk craftsmen.",
                "Saffron", "The most expensive spice in the world, picked flower by flower.",
            ),
            StopEn(
                "Bukhara", "Uzbekistan",
                "The Kalon Minaret, 47 metres tall, has risen above the old town since 1127.",
                "Plov, rice cooked with meat, carrots and spices, is made in a large cauldron.",
                "Legend says Genghis Khan spared the minaret after bowing down to pick up his hat.",
                "Embroidered skullcap", "The small square embroidered hat of the Uzbeks.",
            ),
            StopEn(
                "Samarkand", "Uzbekistan",
                "Registan Square and its three madrasas covered in blue and gold tiles.",
                "Craftsmen there still make paper from the bark of the mulberry tree.",
                "It is through Samarkand that papermaking, which came from China, is said to have reached the West.",
                "Samarkand paper", "A sheet of mulberry paper.",
            ),
            StopEn(
                "Kashgar", "China",
                "The Id Kah Mosque, the largest in China, and the earthen houses of the old town.",
                "Its Sunday market draws herders of sheep, horses and camels.",
                "For more than two thousand years, the oasis has been the crossroads of the routes around the desert.",
                "Naan bread", "Round bread baked against the walls of a clay oven.",
            ),
            StopEn(
                "Dunhuang", "China",
                "The Mogao Caves, nearly 500 Buddhist shrines carved into a cliff and painted with frescoes.",
                "At the foot of the singing sand dunes, a small crescent-shaped lake has never dried up.",
                "The oldest dated printed book, a sutra from the year 868, was found there.",
                "Cave painting", "A reproduction of a Mogao fresco.",
            ),
            StopEn(
                "Jiayuguan", "China",
                "A fortress from 1372 with wooden pavilions, at the western end of the Great Wall.",
                "It is called “the first pass under heaven”.",
                "Legend says only one brick was left over when the work was finished; it still sits on a gate.",
                "Red lantern", "A red paper lantern.",
            ),
            StopEn(
                "Xi'an", "China",
                "The Terracotta Army: about 8,000 life-size soldiers guard the tomb of the first emperor.",
                "The former capital of China, it is the starting point of the Silk Road.",
                "The army was discovered in 1974 by farmers digging a well.",
                "Terracotta warrior", "The trophy of those who followed the whole Silk Road.",
            ),
        ),
    )
}
