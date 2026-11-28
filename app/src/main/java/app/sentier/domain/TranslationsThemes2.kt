/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.domain

/** Le deuxième lot de voyages à thème en anglais (voir [ThemeTours2]). */
object ThemeTours2En {
    val all: Map<String, JourneyEn> by lazy {
        mapOf("vins" to wine, "loire" to loire)
    }

    private val wine = JourneyEn(
        "Wine Route",
        "From the cellars of Champagne to the storehouses of Cognac, by way of Alsace, Burgundy, the Rhône and Bordeaux.",
        listOf(
            StopEn(
                "Épernay", "France",
                "The Champagne houses line the Avenue de Champagne; beneath them run 110 kilometres of cellars dug into the chalk.",
                "In the chalk it is 12 degrees all year round: the ideal temperature for ageing bottles.",
                "People who collect the caps of Champagne corks have a name: placomusophiles.",
                "Champagne cap", "The small round plate on top of the cork, to collect.",
            ),
            StopEn(
                "Hautvillers", "France",
                "A village perched among the vines, with wrought-iron signs, around a former abbey.",
                "Dom Pérignon, a monk of the abbey, perfected the art of blending grapes from several hillsides.",
                "He is said to have invented Champagne; in fact he was trying to avoid bubbles, which made bottles burst.",
                "Wrought-iron sign", "A small winegrower's sign.",
            ),
            StopEn(
                "Riquewihr", "France",
                "Brightly coloured half-timbered houses, surrounded by ramparts and vines, on the Alsace Wine Route.",
                "The Alsace Wine Route winds for 170 kilometres along the foot of the Vosges.",
                "Storks, the symbols of Alsace, come back every spring to nest on roofs and bell towers.",
                "Stork plush", "The lucky bird of Alsace.",
            ),
            StopEn(
                "Clos de Vougeot", "France",
                "A château in the middle of a walled vineyard, with huge medieval wooden wine presses.",
                "Cistercian monks planted the vines in the 12th century and studied every plot of land.",
                "The Brotherhood of the Knights of the Tastevin has held its banquets there since the 1940s.",
                "Tastevin", "The small silver cup used to taste wine.",
            ),
            StopEn(
                "Beaune", "France",
                "The Hospices de Beaune, a hospital from 1443, and their roofs of glazed tiles in colourful patterns.",
                "Burgundy is divided into “climats”, small plots of vines listed by UNESCO.",
                "Every November, the Hospices auction their wine for charity, a tradition since 1859.",
                "Glazed tile", "A tile in the colours of Burgundy's roofs.",
            ),
            StopEn(
                "Châteauneuf-du-Pape", "France",
                "The ruins of the summer castle of the popes of Avignon overlook the vines.",
                "The vines grow among large round pebbles that keep the sun's heat for the night.",
                "In 1954, the mayor issued an order forbidding flying saucers to land in the town.",
                "Rolled pebble", "A pebble from the vineyards of Châteauneuf, still warm from the sun.",
            ),
            StopEn(
                "Limoux", "France",
                "A small town on the Aude, with its stone bridge and arcaded square.",
                "Its carnival is one of the longest in the world: it lasts from January to March.",
                "Monks are said to have made a sparkling wine there, the blanquette, as early as 1531, long before Champagne.",
                "Carnival mask", "A mask from the Limoux festivities.",
            ),
            StopEn(
                "Saint-Émilion", "France",
                "A monolithic church carved into the rock in the 12th century, under a bell tower that overlooks the village.",
                "Its vineyards were the first wine landscape listed by UNESCO, in 1999.",
                "Saint-Émilion macarons are made there to a recipe from 17th-century nuns.",
                "Saint-Émilion macarons", "Small almond cakes on their paper.",
            ),
            StopEn(
                "Bordeaux", "France",
                "The Cité du Vin, opened in 2016, has a shape that recalls wine swirling in a glass.",
                "The Bordeaux vineyards have several thousand wine châteaux.",
                "Bordeaux wines have been shipped down the Garonne to England since the Middle Ages.",
                "Decanter", "A glass decanter to let the wine breathe.",
            ),
            StopEn(
                "Cognac", "France",
                "Stone storehouses on the banks of the Charente, where the brandy ages in oak casks.",
                "Every year, about 2% of the brandy evaporates from the casks: it is called “the angels' share”.",
                "This evaporation feeds a small fungus that blackens the walls and roofs of the town.",
                "Miniature cask", "The trophy of those who followed the Wine Route: a small oak barrel.",
            ),
        ),
    )

    private val loire = JourneyEn(
        "Loire Valley Châteaux",
        "From Orléans to Saumur, from château to château, by way of Chambord, Chenonceau and the gardens of Villandry.",
        listOf(
            StopEn(
                "Orléans", "France",
                "The Sainte-Croix cathedral and its Gothic towers overlook the banks of the Loire.",
                "Every spring, the Joan of Arc festival celebrates her, as it has since the 15th century.",
                "In 1429, Joan of Arc freed the besieged city: she has been called “the Maid of Orléans” ever since.",
                "Joan of Arc statuette", "The liberator of Orléans, on horseback.",
            ),
            StopEn(
                "Chambord", "France",
                "The largest of the Loire châteaux: 426 rooms, 282 fireplaces and 77 staircases.",
                "Its park, home to deer and wild boar, is the largest enclosed forest park in Europe.",
                "The wall around it is 32 kilometres long, the longest in France.",
                "Bronze stag", "The king of the Chambord forest.",
            ),
            StopEn(
                "Cheverny", "France",
                "A classical château in white stone, still lived in by the same family for more than five centuries.",
                "Its pack of about a hundred hunting hounds is fed every day in front of visitors.",
                "Hergé took inspiration from it to draw Marlinspike Hall, Captain Haddock's château.",
                "Comic book", "An album of adventures at the château.",
            ),
            StopEn(
                "Blois", "France",
                "The royal château and its François I staircase, a stone spiral open onto the courtyard.",
                "Seven kings and ten queens of France lived there.",
                "Opposite, the House of Magic regularly sends dragons out of its windows.",
                "Magic wand", "To make dragons appear.",
            ),
            StopEn(
                "Chaumont-sur-Loire", "France",
                "A château with round towers perched above the Loire, surrounded by a large park.",
                "Every year since 1992, an international garden festival has shown gardens invented by artists.",
                "Catherine de' Medici exchanged it for Chenonceau with Diane de Poitiers.",
                "Dried flower bouquet", "A bouquet from the gardens of Chaumont.",
            ),
            StopEn(
                "Amboise", "France",
                "The royal château overlooks the Loire; the Saint-Hubert chapel holds the tomb of Leonardo da Vinci.",
                "The kings of France brought Italian artists here and introduced the Renaissance.",
                "In 1498, King Charles VIII died there after hitting his head on the lintel of a door.",
                "Royal coat of arms", "A blue shield scattered with golden fleurs-de-lis.",
            ),
            StopEn(
                "Clos Lucé", "France",
                "The pink brick manor where Leonardo da Vinci spent his last three years, from 1516 to 1519.",
                "In the park, giant models bring his inventions to life: swing bridge, tank, flying machine.",
                "Leonardo had brought the Mona Lisa with him, and it never left France again.",
                "Flying machine model", "A wooden model based on Leonardo's drawings.",
            ),
            StopEn(
                "Chenonceau", "France",
                "The “Ladies' Château”, whose gallery spans the Cher on a row of arches.",
                "Diane de Poitiers and then Catherine de' Medici adorned it with gardens and ballrooms.",
                "During the Second World War, the demarcation line followed the Cher: the gallery let people cross.",
                "Chenonceau rose", "A rose from Diane's gardens.",
            ),
            StopEn(
                "Villandry", "France",
                "Renaissance gardens laid out in squares of box, flowers and vegetables, at the foot of the château.",
                "The ornamental kitchen garden mixes cabbages, lettuces and flowers in geometric patterns.",
                "The kitchen garden has nine large squares, replanted twice a year.",
                "Basket of vegetables", "Vegetables from the Villandry kitchen garden.",
            ),
            StopEn(
                "Azay-le-Rideau", "France",
                "A Renaissance château set on an island in the Indre, reflected in a water mirror.",
                "Its white tufa façades are decorated with salamanders and ermines.",
                "Balzac described it as “a faceted diamond set in the Indre”.",
                "Small mirror", "A pocket mirror, like the water around the château.",
            ),
            StopEn(
                "Fontevraud", "France",
                "The largest monastic city in Europe, with its cloister, church and Romanesque kitchens.",
                "For centuries, the abbey was run by abbesses, who also gave orders to the monks.",
                "Richard the Lionheart, his mother Eleanor of Aquitaine and his father Henry II rest there.",
                "Miniature effigy", "A small reclining statue, like those of the abbey's kings.",
            ),
            StopEn(
                "Saumur", "France",
                "The white château with pointed towers, painted in the “Très Riches Heures du duc de Berry”.",
                "The National Riding School and its Cadre Noir perform famous dressage figures.",
                "In the cellars dug into the tufa, mushrooms are grown and wine is aged.",
                "Horseshoe", "The trophy of those who toured the Loire Valley châteaux.",
            ),
        ),
    )
}
