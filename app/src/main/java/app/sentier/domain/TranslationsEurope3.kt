/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Le troisième lot de tours d'Europe en anglais (voir [EuropeTours3]). */
object EuropeTours3En {
    val all: Map<String, JourneyEn> by lazy {
        mapOf(
            "irlande" to ireland, "norvege" to norway, "suede" to sweden, "danemark" to denmark,
            "pologne" to poland, "tchequie" to czechia, "hongrie" to hungary, "croatie" to croatia,
        )
    }

    private val ireland = JourneyEn(
        "Ireland",
        "From the pubs of Dublin to the Cliffs of Moher, by way of round towers and the Aran Islands.",
        listOf(
            StopEn(
                "Dublin", "Ireland",
                "The Long Room of Trinity College, a 65-metre library with a wooden vault, holds about 200,000 old books.",
                "In the pubs, musicians gather for traditional music “sessions”: fiddle, flute and bodhrán drum.",
                "The Book of Kells, a gospel book illuminated by monks around the year 800, is on display there: a page is turned every day.",
                "Miniature harp", "The harp is the emblem of Ireland: it appears on the coins.",
            ),
            StopEn(
                "Glendalough", "Ireland",
                "A stone round tower about thirty metres tall watches over the monastery founded by Saint Kevin in the 6th century.",
                "These towers served as bell towers and as refuges for the monks during Viking raids.",
                "The tower door opens more than three metres above the ground: monks climbed in by a ladder, which they pulled up behind them.",
                "Celtic cross", "A cross circled by a ring, carved with knotwork.",
            ),
            StopEn(
                "Kilkenny", "Ireland",
                "The 12th-century Norman castle and the “Medieval Mile”, a street lined with churches and old houses.",
                "Hurling, a Gaelic sport played with a wooden stick and a small ball, is a passion there.",
                "According to an old poem, two Kilkenny cats fought so hard that nothing was left of them but their tails.",
                "Kilkenny cat", "A stuffed cat, the town's mascot.",
            ),
            StopEn(
                "Rock of Cashel", "Ireland",
                "A cathedral, a Romanesque chapel and a round tower perched on a limestone outcrop, once the seat of the kings of Munster.",
                "Saint Patrick is said to have converted the king of Munster there in the 5th century.",
                "Legend says the rock fell from the devil's mouth when Saint Patrick drove him out of his cave.",
                "Shamrock", "Saint Patrick used it to explain the Trinity; it became the symbol of Ireland.",
            ),
            StopEn(
                "Blarney", "Ireland",
                "A 15th-century stronghold whose keep overlooks gardens and a forest.",
                "To kiss the Blarney Stone, you lie on your back at the edge of the drop, held by a guard.",
                "It is said that whoever kisses it receives the gift of eloquence.",
                "Blarney pebble", "A replica of the stone said to grant the gift of the gab.",
            ),
            StopEn(
                "Killarney", "Ireland",
                "The lakes, forests and Muckross House make up Ireland's oldest national park.",
                "People tour it by “jaunting car”, a horse-drawn carriage.",
                "Its red deer are the only ones in Ireland descended from the herds of the last ice age.",
                "Miniature jaunting car", "A little jaunting car and its driver.",
            ),
            StopEn(
                "Cliffs of Moher", "Ireland",
                "Cliffs more than 200 metres high drop sheer into the Atlantic for 8 kilometres.",
                "Thousands of birds nest there, including puffins with their colourful beaks.",
                "They appear in the film “Harry Potter and the Half-Blood Prince”.",
                "Puffin plush", "The little seabird with the orange beak.",
            ),
            StopEn(
                "Galway", "Ireland",
                "The Spanish Arch, a remnant of the 1584 walls, opens onto the quays and their colourful houses.",
                "In nearby Connemara, Irish is still spoken every day.",
                "The Claddagh ring, two hands holding a crowned heart, was born in Galway's fishing village.",
                "Claddagh ring", "Two hands, a heart and a crown: friendship, love and loyalty.",
            ),
            StopEn(
                "Aran Islands", "Ireland",
                "The fort of Dún Aonghasa, a semicircle of dry-stone walls, stops dead at the edge of a cliff.",
                "Dry-stone walls criss-cross the fields, won from the rock with seaweed and sand.",
                "Legend has it that each family had its own knitting stitch, to identify fishermen lost at sea.",
                "Aran jumper", "The trophy of those who have travelled across Ireland: a cable-knit wool jumper.",
            ),
        ),
    )

    private val norway = JourneyEn(
        "Norway",
        "From Oslo to the North Cape, by way of stave churches, fjords and the northern lights.",
        listOf(
            StopEn(
                "Oslo", "Norway",
                "The white marble opera house slopes gently down to the fjord: you can walk on its roof.",
                "Vigeland Park brings together more than 200 sculptures by a single artist.",
                "The Nobel Peace Prize is awarded there every year, in the city hall.",
                "Print of “The Scream”", "Edvard Munch's most famous painting.",
            ),
            StopEn(
                "Bygdøy", "Norway",
                "On this peninsula, museums house a 9th-century Viking ship and explorers' rafts.",
                "The Vikings sailed as far as North America, five centuries before Christopher Columbus.",
                "The Kon-Tiki, a balsa raft, is on display: in 1947, Thor Heyerdahl crossed the Pacific aboard it.",
                "Miniature longship", "A Viking ship with a dragon's head.",
            ),
            StopEn(
                "Heddal", "Norway",
                "The country's largest stave church, from around 1250: layered shingle roofs decorated with dragon heads.",
                "Fewer than thirty of these wooden churches remain, all in Norway.",
                "In folk tales, trolls turn to stone if they see sunlight.",
                "Wooden troll", "A little long-nosed troll, carved by hand.",
            ),
            StopEn(
                "Preikestolen", "Norway",
                "“Pulpit Rock”, a flat platform 604 metres above the Lysefjord.",
                "The right to roam lets you walk and camp almost anywhere, even on private land.",
                "Its flat top measures about 25 metres by 25 and has no railing at all.",
                "Hiking flask", "Norwegians are among the biggest coffee drinkers in the world.",
            ),
            StopEn(
                "Bergen", "Norway",
                "Bryggen, the old Hanseatic trading post: colourful wooden houses lined up along the quay.",
                "The composer Edvard Grieg was born there; his lakeside house can be visited.",
                "It rains there more than 200 days a year: it is one of the rainiest cities in Europe.",
                "Bryggen model", "A little red wooden house from the old wharf.",
            ),
            StopEn(
                "Flåm", "Norway",
                "The Flåm Railway climbs 866 metres in 20 kilometres and runs through 20 tunnels.",
                "Fjords are old valleys carved by glaciers, then flooded by the sea.",
                "The nearby Nærøyfjord, just 250 metres wide in places, is listed by UNESCO.",
                "Norwegian jumper", "A wool jumper with star and snowflake patterns.",
            ),
            StopEn(
                "Geiranger", "Norway",
                "The S-shaped fjord is lined with waterfalls, such as the Seven Sisters, and farms clinging to the cliffs.",
                "Brunost, a brown cheese that tastes of caramel, is cut into thin slices.",
                "The flat cheese slicer, the ostehøvel, was invented in Norway in 1925.",
                "Brown cheese", "Brunost, to enjoy on a waffle.",
            ),
            StopEn(
                "Trondheim", "Norway",
                "Nidaros Cathedral, the northernmost medieval cathedral, where kings were crowned.",
                "Pilgrims arrive on foot along St Olav's Way, more than 600 kilometres long.",
                "It is built over the tomb of Saint Olav, a Viking king who died in 1030.",
                "Pilgrim's candle", "A candle for Nidaros Cathedral.",
            ),
            StopEn(
                "Lofoten", "Norway",
                "Red fishermen's cabins on stilts, the rorbuer, at the foot of peaks rising out of the sea.",
                "From February to June, cod dry in the open air on large wooden racks.",
                "Beyond the Arctic Circle, the sun does not set from late May to mid-July.",
                "Stockfish", "Lofoten's dried cod, exported since Viking times.",
            ),
            StopEn(
                "North Cape", "Norway",
                "A 307-metre cliff facing the Arctic Ocean, topped by a metal globe.",
                "The Sámi, the indigenous people of the far north, have herded reindeer for centuries.",
                "It is called Europe's northernmost point, but the nearby Knivskjellodden headland reaches a little further.",
                "Sámi drum", "The trophy of those who have travelled across Norway: a small decorated drum.",
            ),
        ),
    )

    private val sweden = JourneyEn(
        "Sweden",
        "From Stockholm to the ice hotel, by way of Dala horses and the walls of Visby.",
        listOf(
            StopEn(
                "Stockholm", "Sweden",
                "Gamla stan, the old town, lines up its ochre and red houses on a small island.",
                "Fika, a coffee break with a cinnamon bun, is a daily ritual.",
                "The Nobel Prizes (except the Peace Prize) are awarded there every 10 December.",
                "Cinnamon bun", "The kanelbulle, which even has its own day, 4 October.",
            ),
            StopEn(
                "Vasa Museum", "Sweden",
                "A 17th-century warship almost intact, adorned with hundreds of carvings.",
                "Swedes love the sea: the Stockholm archipelago has about 30,000 islands.",
                "The Vasa sank in 1628 after 1,300 metres, on its maiden voyage; it was raised in 1961.",
                "Vasa model", "The famous ship, sails unfurled.",
            ),
            StopEn(
                "Uppsala", "Sweden",
                "Its 119-metre cathedral is the tallest church in Scandinavia.",
                "The botanist Carl Linnaeus, who gave Latin names to thousands of plants, taught there.",
                "At Gamla Uppsala, large burial mounds hold the graves of Iron Age kings.",
                "Linnaeus herbarium", "A notebook of pressed flowers and Latin names.",
            ),
            StopEn(
                "Mora", "Sweden",
                "Wooden houses painted Falu red, on the shores of Lake Siljan.",
                "At Midsummer, people dance around a flower-decked pole to celebrate the longest day.",
                "The Vasaloppet, a 90-kilometre cross-country ski race, has finished there every year since 1922.",
                "Dala horse", "A little wooden horse painted red, made in Nusnäs.",
            ),
            StopEn(
                "Gothenburg", "Sweden",
                "Its canals were dug in the 17th century by engineers from the Netherlands.",
                "The Liseberg amusement park lights up with thousands of lights at Christmas.",
                "The Volvo car brand was born there in 1927.",
                "Toy car", "A miniature Swedish car.",
            ),
            StopEn(
                "Malmö", "Sweden",
                "The Turning Torso, a 190-metre tower that twists 90 degrees from bottom to top.",
                "The Øresund Bridge, then a tunnel, link the city to Copenhagen in about twenty minutes.",
                "The bridge is nearly 8 kilometres long and reaches an artificial island in the middle of the strait.",
                "Swedish meatballs", "Köttbullar, served with lingonberry jam.",
            ),
            StopEn(
                "Ale's Stones", "Sweden",
                "Fifty-nine large stones outline a 67-metre ship on top of a cliff.",
                "Runestones, carved by the Vikings, are still plentiful in Sweden.",
                "The monument is thought to be about 1,400 years old; whether it was a grave or a sun calendar is still debated.",
                "Rune stone", "A pebble carved with the Viking alphabet.",
            ),
            StopEn(
                "Visby", "Sweden",
                "Medieval walls 3.4 kilometres long, with their towers, surround this old Hanseatic town.",
                "Every summer, Medieval Week fills the streets with knights and markets.",
                "The house of Pippi Longstocking, Astrid Lindgren's heroine, was filmed nearby.",
                "Woolly lamb", "A Gotland sheep in curly grey wool.",
            ),
            StopEn(
                "Jukkasjärvi", "Sweden",
                "The ice hotel, carved every winter since 1989 from the ice of the Torne river.",
                "Under the Lapland sky, the northern lights dance in green and purple.",
                "In spring, the hotel melts back into the river; it is rebuilt in the autumn.",
                "Ice lantern", "The trophy of those who have travelled across Sweden.",
            ),
        ),
    )

    private val denmark = JourneyEn(
        "Denmark",
        "From the Little Mermaid to the tip of Skagen, by way of castles, Vikings and toy bricks.",
        listOf(
            StopEn(
                "Copenhagen", "Denmark",
                "Nyhavn, the 17th-century “new harbour”, lines up its colourful houses along a canal.",
                "Hygge, the art of being cosy together by candlelight, is part of Danish life.",
                "Hans Christian Andersen lived in three different houses in Nyhavn.",
                "Blue porcelain cup", "Copenhagen porcelain, hand-painted since 1775.",
            ),
            StopEn(
                "The Little Mermaid", "Denmark",
                "A 1.25-metre bronze statue sitting on a rock at the water's edge since 1913.",
                "She illustrates Andersen's tale of a mermaid who dreams of living on land.",
                "She has been beheaded twice, in 1964 and 1998; each time, a new head was made.",
                "Andersen's fairy tales", "A collection of tales: The Little Mermaid, The Ugly Duckling…",
            ),
            StopEn(
                "Helsingør", "Denmark",
                "Kronborg Castle guards the strait leading to the Baltic.",
                "It is Shakespeare's Elsinore, where “Hamlet” takes place.",
                "In its dungeons sleeps Holger the Dane, who will wake if the country is in danger.",
                "Theatre mask", "To act out “To be or not to be”.",
            ),
            StopEn(
                "Roskilde", "Denmark",
                "The Viking Ship Museum displays five boats sunk around 1070 to block the fjord.",
                "Its brick cathedral holds the tombs of some forty kings and queens.",
                "Contrary to the usual image, Viking helmets did not have horns.",
                "Viking shield", "A round painted wooden shield, like those of the northern warriors.",
            ),
            StopEn(
                "Møns Klint", "Denmark",
                "White chalk cliffs 128 metres high above a turquoise sea.",
                "You go down to the beach by a long wooden staircase.",
                "The chalk formed 70 million years ago; fossil sea urchins can be found there.",
                "Fossil sea urchin", "A small star-shaped stone, millions of years old.",
            ),
            StopEn(
                "Odense", "Denmark",
                "Small, low, brightly coloured houses line the cobbled streets of the old quarter.",
                "Andersen was born there in 1805; a museum tells of his life and his tales.",
                "Andersen also cut silhouettes out of paper while telling his stories.",
                "Paper cut-out", "A swan silhouette cut out of white paper.",
            ),
            StopEn(
                "Billund", "Denmark",
                "The LEGO House looks like a giant stack of colourful bricks.",
                "The famous building toy was invented there by a carpenter, Ole Kirk Christiansen.",
                "Its name comes from the Danish “leg godt”, which means “play well”.",
                "Building bricks", "A handful of bricks that click together.",
            ),
            StopEn(
                "Aarhus", "Denmark",
                "On the roof of the ARoS museum, a rainbow-coloured glass ring lets you walk around the city.",
                "Den Gamle By, an open-air museum, gathers old houses from all over the country.",
                "Aarhus was European Capital of Culture in 2017.",
                "Rainbow glass", "A shard of coloured glass.",
            ),
            StopEn(
                "Skagen", "Denmark",
                "Yellow houses with red roofs, and a lighthouse on the point where two seas meet.",
                "In the 19th century, painters came for its light and its “blue hour”.",
                "A church swallowed by sand now shows only its tower.",
                "Skagen painting", "The trophy of those who have travelled across Denmark.",
            ),
        ),
    )

    private val poland = JourneyEn(
        "Poland",
        "From Warsaw to Kraków, by way of Chopin's house, Teutonic walls and a salt mine.",
        listOf(
            StopEn(
                "Warsaw", "Poland",
                "The Royal Castle and the Old Town, destroyed during the war, were rebuilt stone by stone.",
                "Pierogi, dumplings filled with potato, cheese or fruit, are the national dish.",
                "For the rebuilding, people relied on paintings of the city made in the 18th century by Bellotto.",
                "Pierogi", "Polish dumplings, boiled and then browned.",
            ),
            StopEn(
                "Żelazowa Wola", "Poland",
                "The small white manor house where Frédéric Chopin was born, in the middle of a park.",
                "In summer, pianists play Chopin in the open air in Warsaw's Łazienki Park.",
                "Chopin's heart, after he died in Paris, rests in a pillar of a Warsaw church.",
                "Chopin score", "A polonaise for piano.",
            ),
            StopEn(
                "Toruń", "Poland",
                "Gothic brick churches and houses on the banks of the Vistula.",
                "Gingerbread has been made there since the Middle Ages, in carved moulds.",
                "The astronomer Copernicus, who showed that the Earth goes around the Sun, was born there in 1473.",
                "Toruń gingerbread", "A heart-shaped moulded gingerbread.",
            ),
            StopEn(
                "Malbork", "Poland",
                "The largest castle in the world by area, all in brick, built by the Teutonic Knights.",
                "Every summer, a re-enactment of the 1410 siege draws knights in armour.",
                "It took almost a century to build, from the late 13th century.",
                "Teutonic coat of arms", "A white shield bearing a black cross.",
            ),
            StopEn(
                "Gdańsk", "Poland",
                "Narrow houses with ornate façades line the Royal Way; on the quay stands a 15th-century wooden crane.",
                "The Solidarity trade union was born there in 1980, in the shipyards.",
                "Baltic amber, a fossil resin, has been worked there for centuries.",
                "Baltic amber", "A golden resin stone, sometimes with an insect inside.",
            ),
            StopEn(
                "Poznań", "Poland",
                "The Renaissance town hall overlooks a market square with colourful houses.",
                "On 11 November, people eat St Martin's croissants filled with poppy seeds.",
                "Every day at noon, two mechanical goats come out of the clock and butt heads.",
                "St Martin's croissant", "A pastry filled with poppy seeds and almonds.",
            ),
            StopEn(
                "Wrocław", "Poland",
                "On Cathedral Island, the Gothic towers are reflected in the Oder.",
                "More than 600 little bronze dwarfs are hidden in the city's streets.",
                "Every evening, a lamplighter lights the island's gas lamps by hand.",
                "Bronze dwarf", "A little dwarf in a cap, like those in Wrocław's streets.",
            ),
            StopEn(
                "Wieliczka", "Poland",
                "A salt mine worked since the 13th century, with a chapel carved entirely out of salt.",
                "St Kinga's Chapel lies 101 metres underground.",
                "Even the chapel's chandeliers are made of salt crystals.",
                "Salt lamp", "A block of pink salt that gives off a soft light.",
            ),
            StopEn(
                "Kraków", "Poland",
                "Wawel Castle overlooks the Vistula; the market square is one of the largest of the Middle Ages.",
                "Every hour, a trumpeter plays from the top of St Mary's Basilica and stops in the middle of a note.",
                "Legend says a dragon lived beneath Wawel; its statue breathes fire on the riverbank.",
                "Little trumpet", "The trophy of those who have travelled across Poland.",
            ),
        ),
    )

    private val czechia = JourneyEn(
        "Czechia",
        "From the Prague clock to the colonnades of Karlovy Vary, by way of the castles of Bohemia.",
        listOf(
            StopEn(
                "Prague", "Czechia",
                "The town hall's astronomical clock, installed in 1410, is the oldest still working.",
                "Wooden puppets are a Czech tradition, listed by UNESCO.",
                "Legend says the clockmaker was blinded so that he could not build another one.",
                "Puppet", "A wooden string puppet.",
            ),
            StopEn(
                "Charles Bridge", "Czechia",
                "A 500-metre Gothic bridge over the Vltava, lined with thirty statues of saints.",
                "People touch the statue of St John of Nepomuk for luck and to come back to Prague.",
                "It is said that egg yolks were mixed into the mortar to make it stronger.",
                "Lucky medal", "A medal of St John of Nepomuk.",
            ),
            StopEn(
                "Prague Castle", "Czechia",
                "The largest ancient castle complex in the world, around St Vitus Cathedral.",
                "Bohemian crystal, cut and engraved, is famous all over the world.",
                "In Golden Lane, with its tiny houses, the writer Franz Kafka lived at number 22.",
                "Bohemian glass", "A cut crystal glass.",
            ),
            StopEn(
                "Karlštejn", "Czechia",
                "A Gothic castle perched in the forest, built in the 14th century by Emperor Charles IV.",
                "You go up on foot or by horse-drawn carriage from the village.",
                "It was built to keep the crown jewels and holy relics.",
                "Crown", "A replica of the Crown of St Wenceslas.",
            ),
            StopEn(
                "Kutná Hora", "Czechia",
                "St Barbara's Cathedral and its tent-shaped roofs, paid for by the silver miners.",
                "The town minted the Prague groschen, a silver coin used all over Europe.",
                "The Sedlec Ossuary is decorated with the bones of about 40,000 people, right down to the chandelier.",
                "Prague groschen", "A replica of a medieval silver coin.",
            ),
            StopEn(
                "Telč", "Czechia",
                "A square lined with Renaissance houses with colourful gables and arcades.",
                "The ponds around the town once served as defences.",
                "After a fire in 1530, the houses were rebuilt in stone.",
                "Moravian embroidery", "A doily embroidered with flowers.",
            ),
            StopEn(
                "Český Krumlov", "Czechia",
                "The castle and its painted tower overlook a bend of the Vltava.",
                "Its 1766 Baroque theatre has kept its original sets and machinery.",
                "Bears have lived in the castle moat since the 16th century.",
                "Baroque mask", "A gilded theatre mask.",
            ),
            StopEn(
                "Plzeň", "Czechia",
                "The main square and St Bartholomew's Cathedral, whose 102-metre spire is the tallest in the country.",
                "Pilsner-style lager was invented there in 1842.",
                "Beneath the old town, kilometres of tunnels served as cellars and stores.",
                "Stoneware mug", "A decorated stoneware beer mug.",
            ),
            StopEn(
                "Karlovy Vary", "Czechia",
                "The Mill Colonnade shelters hot springs beneath its 124 columns.",
                "People drink the spring water from small spouted cups as they stroll.",
                "One of the springs shoots 12 metres high, at more than 70 degrees.",
                "Spa cup", "The trophy of those who have travelled across Czechia: a spouted porcelain cup.",
            ),
        ),
    )

    private val hungary = JourneyEn(
        "Hungary",
        "From the Budapest Parliament to the vineyards of Eger, by way of the baths, Lake Balaton and the great plain.",
        listOf(
            StopEn(
                "Budapest", "Hungary",
                "The neo-Gothic Parliament, 268 metres long, lines the Danube; it is the largest building in the country.",
                "Buda, on the hill, and Pest, on the plain, have only formed a single city since 1873.",
                "The Holy Crown of Hungary, nearly a thousand years old, is kept beneath its dome.",
                "Paprika", "The red powder that colours goulash.",
            ),
            StopEn(
                "Széchenyi Baths", "Hungary",
                "A yellow neo-Baroque palace from 1913 surrounds large open-air hot pools.",
                "Budapest has more than a hundred thermal springs.",
                "Regulars play chess sitting in the hot water, even in the depths of winter.",
                "Thermal salt soap", "A soap made with minerals from the hot springs.",
            ),
            StopEn(
                "Fisherman's Bastion", "Hungary",
                "A white terrace that looks like a fairy-tale castle, with seven pointed towers.",
                "The Rubik's Cube was invented in Budapest in 1974 by Ernő Rubik.",
                "Its seven towers stand for the seven Hungarian tribes that arrived in the Danube basin.",
                "Puzzle cube", "The colourful puzzle invented in Budapest.",
            ),
            StopEn(
                "Szentendre", "Hungary",
                "Orthodox churches and colourful houses on a hill by the Danube.",
                "The village is a haven for artists, galleries and workshops.",
                "A marzipan museum displays a Parliament made entirely of almond paste.",
                "Marzipan", "A small almond paste figure.",
            ),
            StopEn(
                "Esztergom", "Hungary",
                "The basilica, the largest church in Hungary, crowned with a 100-metre dome.",
                "Esztergom was the first capital of the Kingdom of Hungary.",
                "Franz Liszt composed a mass for the consecration of the basilica in 1856.",
                "Painted icon", "A small holy image on wood.",
            ),
            StopEn(
                "Lake Balaton", "Hungary",
                "The largest lake in Central Europe, nicknamed the “Hungarian sea”, lined with sailing boats and beaches.",
                "On the Tihany peninsula, lavender fields bloom in July.",
                "The founding charter of Tihany Abbey, from 1055, contains the oldest words written in Hungarian.",
                "Tihany lavender", "A little bag of lavender.",
            ),
            StopEn(
                "Pécs", "Hungary",
                "On the main square, an Ottoman-era mosque has become a domed church.",
                "The Zsolnay factory makes ceramics with iridescent glazes there.",
                "Beneath the town, painted 4th-century Christian tombs are listed by UNESCO.",
                "Zsolnay ceramic", "A small vase with green and gold glints.",
            ),
            StopEn(
                "Hortobágy", "Hungary",
                "The puszta, a vast grassy plain dotted with sweep wells and a nine-arched stone bridge.",
                "The csikós, horse herders, can stand on the backs of five galloping horses.",
                "Hungarian grey cattle, with lyre-shaped horns, graze there all year round.",
                "Csikós hat", "The narrow-brimmed black hat of the riders of the puszta.",
            ),
            StopEn(
                "Eger", "Hungary",
                "A castle on the hill, and the northernmost Ottoman minaret in Europe.",
                "In the Valley of the Beautiful Women, cellars dug into the rock welcome visitors.",
                "In 1552, the defenders are said to have drunk red wine: the attackers thought they were drinking bull's blood.",
                "Bull's Blood", "The trophy of those who have travelled across Hungary: Eger's red wine.",
            ),
        ),
    )

    private val croatia = JourneyEn(
        "Croatia",
        "From Zagreb to the walls of Dubrovnik, by way of the Plitvice Lakes and the Adriatic islands.",
        listOf(
            StopEn(
                "Zagreb", "Croatia",
                "The cathedral and its two 108-metre spires overlook the lower town.",
                "Red gingerbread hearts, licitars, are given to sweethearts.",
                "It has a Museum of Broken Relationships, full of objects left behind by former couples.",
                "Licitar heart", "A decorated red gingerbread heart.",
            ),
            StopEn(
                "Upper Town", "Croatia",
                "St Mark's Church and its coloured tile roof showing the coats of arms of the city and the country.",
                "The necktie comes from 17th-century Croatian soldiers, whose scarves caught the Parisians' fancy.",
                "Every day at noon, a cannon is fired from the Lotrščak Tower.",
                "Necktie", "A silk tie, invented “the Croatian way”.",
            ),
            StopEn(
                "Plitvice", "Croatia",
                "Sixteen turquoise lakes linked by waterfalls, separated by natural limestone dams.",
                "Brown bears, wolves and lynx live in the park's forests.",
                "It was one of the first natural sites listed by UNESCO, in 1979.",
                "Teddy bear", "A brown bear from the Plitvice forests.",
            ),
            StopEn(
                "Pula", "Croatia",
                "A 1st-century Roman amphitheatre, one of the best preserved in the world, with its four towers.",
                "Every summer, a film festival screens films in the arena.",
                "In 1999, a 1.3-kilo white truffle was found in Istria, a record.",
                "Istrian truffle", "A small jar of truffles from the Motovun forest.",
            ),
            StopEn(
                "Zadar", "Croatia",
                "The Roman forum and the round Church of St Donatus; on the quay, the sea organ plays with the waves.",
                "Maraschino, a cherry liqueur, has been made there for centuries.",
                "Alfred Hitchcock is said to have called Zadar's sunset the most beautiful in the world.",
                "Maraschino", "A small bottle of cherry liqueur.",
            ),
            StopEn(
                "Split", "Croatia",
                "The palace of Emperor Diocletian, from around the year 300: its walls now hold streets and houses.",
                "Nearly 3,000 people live inside the old palace.",
                "The Dalmatian dog is named after Dalmatia, the coast around Split.",
                "Dalmatian plush", "A white dog with black spots.",
            ),
            StopEn(
                "Hvar", "Croatia",
                "A harbour of white stone façades, beneath a Spanish fortress.",
                "Lavender fields scent the island, one of the sunniest in Europe.",
                "Its 1612 theatre is one of the oldest public theatres in Europe.",
                "Lavender bag", "Lavender from the island of Hvar.",
            ),
            StopEn(
                "Ston", "Croatia",
                "Walls 5.5 kilometres long climb the hill to protect the salt pans.",
                "Ston oysters have been farmed in the bay since antiquity.",
                "Salt has been harvested there the same way since Roman times.",
                "Ston salt", "A little bag of sea salt.",
            ),
            StopEn(
                "Dubrovnik", "Croatia",
                "Walls 2 kilometres long surround the old town, its orange roofs and its main street, the Stradun.",
                "The series “Game of Thrones” filmed many scenes there.",
                "The Republic of Ragusa, Dubrovnik's old name, abolished the slave trade as early as 1416.",
                "Dubrovnik roof tile", "The trophy of those who have travelled across Croatia: a painted orange tile.",
            ),
        ),
    )
}
