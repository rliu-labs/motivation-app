# Changelog

**English** · [Français](CHANGELOG.md)

All notable changes to Sentier. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and versions follow [Semantic Versioning](https://semver.org/).

## [0.47.0] - 2026-12-27

Encrypted backup.

### Added
- **Encrypted copy every night** in `Documents/Défi du Jour`, with a password you choose once. The last three are kept, even after an uninstall. A notification tells you if it fails.
- **Send to Proton Drive**: the app prepares an encrypted copy, you confirm the upload. A reminder comes every Sunday.
- Backups now also include routines, the companion's name, the Top 3 and low-energy mode.

### Changed
- **The unencrypted export and weekly copy are gone.** If the automatic copy was on, choose a password to resume it. Your old files can still be restored.
- A restore now truly replaces everything, and finishes at the next launch if it was cut short.
- The app is excluded from Google's cloud backup.

### Kept
- No database migration, no new permission.

## [0.46.0] - 2026-12-24

Comfort and reliability.

### Added
- **Correct a past day**: tap a day in a habit's calendar. A correction older than 7 days earns no XP or gold.
- **Pause a habit** (1 to 30 days, or one past day from the calendar): streak and score stay put.
- **Reminders**: two test buttons and, if Android is saving battery on the app, a shortcut to the setting.
- **“Today” blocks**: choose in Settings what is shown.
- **Quick add**: “sport tomorrow 18h” sets the date and reminder.
- **Single-habit widget** with a +1 button; tap the name to switch habit.

### Kept
- No database migration, no new permission.

## [0.45.0] - 2026-12-24

More motivation, especially on hard days.

### Added
- **Low energy**: the battery icon at the top of “Today” trims the screen to the essentials (your Top 3 or first 3 tasks, and one habit). “Show all” brings the full screen back, and so does the next day.
- **Habits to avoid** (smoking, sugar, screens…): check “I held on”, a counter shows the days without a slip, and “I slipped” resets it with no penalty.
- **Companion accessories** bought with gold: bow tie, flower, glasses, scarf and cap.

### Fixed
- The companion is no longer squeezed by the encouraging message on small screens.

### Kept
- No database migration, no new permission. Optional penalties, if you turned them on, still apply on low-energy days.

## [0.44.0] - 2026-12-23

Settings within reach.

### Changed
- A gear at the top of the "Today" page opens a new "Settings" screen: reminders, theme, language, app icon and name, backup, credits.
- These settings no longer sit at the bottom of the Progress tab. The reminders bell stays.

### Kept
- No database migration, no new permission.

## [0.43.0] - 2026-12-23

A widget to see your tasks at a glance.

### Added
- Small "Tasks" home screen widget, a dark pill: how many tasks are left for today, how many are overdue, and a ring showing the share already done. A tap opens the app on the "Today" page.

### Kept
- No database migration, no new permission.

## [0.42.0] - 2026-12-21

The surprise chest opens big.

### Changed
- Opening the chest shows an animated pop-up in the middle of the screen (the chest shakes, opens, the prize bursts out) instead of the bottom strip. It has its own color for gold, XP, the big chest and the streak freeze, and shows your balance, your level or your freezes.
- If the chest makes you level up or earn a treasure, the announcement comes afterwards.
- Animations turned off on the phone: the result is shown right away.

### Kept
- Prizes and their odds are unchanged. No database migration, no new permission.

## [0.41.0] - 2026-12-17

Optional penalties and the evening alert.

### Added
- **Evening alert** (10 pm by default): if fewer than 5 tasks are done, a notification says how many are left. It stays quiet when the goal is reached, on a rest day or in pause mode. The goal and the time are set in Reminders.
- **Penalties** (new screen, reached from Reminders), **off by default**: below a minimum of 3 or 5 tasks a day, you lose XP and gold. The loss per missing task (0 to 20 XP, 0 to 5 gold) and the daily cap can be set. By default: 10 XP and 2 gold per missing task, at most 30 XP and 6 gold a day.
- Rest days of your choice (Sunday by default) and a pause mode: no penalty and no alert.

### Rules
- Once turned on, penalties only apply from today, never before. They are checked each morning for the day before (at most one week back).
- You never lose a level, or gold you do not have. If fewer tasks were planned than the minimum, that number counts.
- A day saved by a streak rest day or by a freeze is forgiven. A penalty does not count as an action for the streak.
- The settings are included in backups.

## [0.40.0] - 2026-12-17

A companion that grows with you.

### Added
- On the Today screen, a little companion (Pépin by default) in the progress card. It starts as an egg, then becomes a baby (level 3), young (8), adult (15) and legendary (25). Its face follows your day: asleep, happy, then beaming when everything is done.
- Tap it to hear it, see its next stage and rename it.

### Kept
- No database migration: the name is in the settings, your data is not touched.

## [0.39.0] - 2026-12-17

Morning and evening routines.

### Added
- Two buttons at the bottom of the Today screen: "Morning routine" and "Evening routine". You choose the (yes/no) habits of each routine, then go through them on a guided screen, with a progress bar and the next step highlighted.
- Finishing all the habits of a routine earns a 15 XP bonus (once per routine per day).

### Kept
- No database migration: routines are in the settings, your data is not touched.

## [0.38.0] - 2026-12-17

Mood and habits: what goes with your good days.

### Added
- In Statistics, below the mood chart: tasks done per day on good days (mood 4 or 5) compared with the others, and up to three habits most linked to good days ("done on 80% of good days against 40% of the others"). Everything is computed on the phone, and nothing is shown until there are at least 3 days on each side.

### Kept
- No database migration: your data is not touched by the update.

## [0.37.0] - 2026-12-16

The focus session.

### Added
- A "Focus session" button at the bottom of the Today screen: a 15, 25 or 45 minute timer, with a task of the day if you like. A session completed to the end earns XP and gold (about 4 XP per 5 minutes).
- The timer follows the end time: you can close the app, and a notification tells you when the session ends.

### Kept
- No database migration: your data is not touched by the update.

## [0.36.0] - 2026-12-16

The surprise chest.

### Added
- On the Today screen, one surprise chest a day: it unlocks after 3 tasks or habits done. Once opened, it randomly gives gold, XP, a big prize, and rarely a free streak freeze.
- The content is fixed for the day: restarting the app does not change it.

### Fixed
- The Top 3 bonus does not count as a day of activity for the streak.

### Kept
- No database migration: your data is not touched by the update.

## [0.35.0] - 2026-12-16

The Top 3 of the day.

### Added
- On the Today screen, a "My Top 3" card: you pick the 3 tasks that matter most today and tick them off from the card. Finishing all three earns a 20 XP bonus (once a day).

### Kept
- No database migration: your data is not touched by the update.

## [0.34.0] - 2026-12-15

New name and new icon: "Défi du Jour", with four other logos, tiers and seasons.

### Added
- New icon and new default name: "Défi du Jour" (trophy).
- In Settings, "App icon and name": Défi du Jour, Pas à Pas, Objectif Jour, Boost or MotivaJour. The choice only changes the icon and the name on the home screen.
- Icon tiers unlocked by level: Bronze (level 3), Silver (8), Gold (15), Platinum (25) and Diamond (40), for each of the five logos.
- Seasonal looks open to everyone, over an extended period: Christmas (December 1 to January 6), Halloween (October 15 to November 3) and Valentine's Day (February 1 to 21). When the season ends, the icon goes back to the classic version of the same logo.

### Changed
- The app's texts, widgets and notifications say "Défi du Jour" instead of "Sentier".

### Kept

- The app's technical id does not change: your data and updates are preserved. On some launchers, you may need to put the icon back on the home screen after the update.

## [0.33.0] - 2026-12-15

Fuller recurrence for tasks.

### Added
- New recurrences: every year, every N weeks, every N months (N of your choice), and "the 2nd Tuesday of the month" / "the last Friday of the month".
- Optional end date: after the last occurrence, the task is finished for good.
- A "repeat" button in quick add (Today and Tasks) to create a recurring task right away.

### Kept
- No database migration: existing rules are read as they are, your recurring tasks do not change.

## [0.32.0] - 2026-12-15

Multiple selection of tasks and reminder for overdue tasks.

### Added
- In the Tasks tab, a long press on a task starts multiple selection. An action bar then lets you complete, move to another date (today, tomorrow, next Monday, in a week or a date of your choice), duplicate, move to another list or delete all the selected tasks, with "Select all" and an "Undo" button after each action.
- Daily reminder of overdue tasks (10:00 by default, set in Reminders, silent when nothing is overdue): the list of tasks with how many days late each is, and a "Reschedule to today" button.
- "N overdue tasks" banner at the top of the Tasks screens ("Reschedule" selects the overdue tasks) and Today ("All to today"), and a light red background on overdue rows.

### Kept
- No database migration: your data is not touched by the update.

## [0.31.0] - 2026-12-12

Analysis over time: your strong and weak days, and trends.

### Added
- In Statistics, "Your strong and weak days": average activity per weekday over the last 12 weeks (everything, habits only or tasks only), with your peak and your low ("Your peak: Wednesday…"). The verdict only appears after two weeks of history.
- "Week after week": the number of actions in each of the last 12 weeks, and a sentence comparing the last 4 weeks with the 4 before.
- For each habit, the success rate of the last 30 days compared with the 30 before, and a sentence when a habit is improving or slipping.

### Kept
- No schema or data change: everything comes from the existing action log.

## [0.30.0] - 2026-12-12

Habit frequency and history per habit.

### Added
- "X times a week" and "X times a month" now have a visible effect: a "2/3 this week" or "4/10 this month" counter appears on the Today screen and in the habit list, with a tick when the goal is reached.
- History in each habit's page: current streak (in days, weeks or months depending on the frequency), best streak, 30-day success rate, total, and a monthly calendar with done, missed and off days.

### Kept
- No schema or data change: everything is computed from the existing history.

## [0.29.0] - 2026-12-09

In-app rewards, bought with gold.

### Added
- "In-app rewards" section in Progress: 4 color themes, 5 profile icons (shown next to the level) and 3 confetti effects. You buy them with gold, once, then equip them whenever you like; the original choice always stays available, for free.

### Changed
- No schema change: a purchase is a line in the game log, so it is already in the JSON backup, and the equipped choice is in the saved settings. A purchase counts neither towards the streak nor towards the badges of the real-reward shop. Nothing is lost on update.

### Kept
- All data is kept on update, same signature and same id.

## [0.28.0] - 2026-12-09

Weekly quests.

### Added
- Every Monday, three quests are drawn from eight challenges (the same draw all week). The workout challenge is only offered if a workout habit exists, and two similar challenges never come up together.
- A big 150 XP bonus (and its gold) when all three quests are done, with confetti and a congratulation message.
- Two new challenges: "Short tour" (40,000 steps) and "The big clean-up" (15 tasks).
- No schema change: the database stays at version 8, existing data and the JSON backup are preserved (the bonus is a new type of event in the game log).

## [0.27.0] - 2026-12-09

Mood of the day.

### Added
- Mood of the day: on Today, a card with five emojis (from "Very hard" to "Great") to rate your day in the evening. One choice per day, can be changed; tapping the chosen emoji again clears it.
- In Statistics, a "Mood" section: average mood, chart over 7 days, 30 days or 12 months, and a comparison of "good" or "great" days with the others (steps and hours of sleep, from three days on each side). Sleep comes from the measured sleep habit, entered by hand or read from Health Connect.

### Changed
- Database at version 8 (migration 7→8: new "mood" table, nothing is lost). The JSON backup includes mood; older backups can still be read.

## [0.25.0] - 2026-12-09

History of real rewards and choice of icon.

### Added
- "What you treated yourself to" in Progress: every reward taken, with the date and the price paid (the last 5, then "See all"). The history keeps the original name and price, even if the reward is later renamed, changed or deleted.
- Choice of icon when you create or edit a shop reward.

### Changed
- Database at version 7 (migration 6→7: new history table, rebuilt from your past purchases, nothing is lost). The JSON backup includes the history; older backups can still be read and the history is then rebuilt.

### Kept
- All data is kept on update, same signature and same id.

## [0.24.0] - 2026-12-08

The streak freeze tells you when it saves you.

### Added
- "A freeze protected your streak" notification: as soon as a freeze is used for a missed day, with the streak that goes on and the number of freezes left. Checked when the app opens and once a day in the background. On the first launch of this version, nothing is announced for freezes already used.
- Clearer streak card: full or empty snowflakes for freezes in reserve (2 at most), an explanation of automatic use, and the number of freezes already used.

### Changed
- No database schema change (still version 6, no migration needed). The number of freezes already announced is a setting, included in the JSON backup; older backups can still be read.

### Kept
- All data is kept on update, same signature and same id.

## [0.23.0] - 2026-12-08

Task order, set days for habits, task reminders and congratulations.

### Added
- Today follows "My order": the same order as in the Tasks tab, with the handle to drag tasks and change the day's priorities. Reordering a selection does not move the other tasks.
- Habits on set days: weekdays, weekends, every Monday or days of your choice. Off days do not lower the score, trigger no reminder and hide the habit from Today.
- A reminder for a task at the time you choose, with a notification and a "Done" button: on the due date, then every day while it is overdue and not done.
- Productive-day bonus: from the 6th task completed in a day, +25 XP (once a day, removed if you undo back to 5 tasks).
- Congratulation pop-up for each task or habit completed: varied messages, points earned, encouragement near the bonus threshold, confetti for the bonus. Light: it disappears on its own and is replaced at each new completion.

### Changed
- Database at version 6 (migration 5→6: habit days and task reminder time added, nothing is lost). The JSON backup includes these new fields; older backups can still be read.

### Kept
- All data is kept on update, same signature and same id.

## [0.22.1] - 2026-12-08

Updates without data loss, verified.

### Added
- The backup also keeps the chosen language and the automatic reading of sleep and workouts (Health Connect). After a restore, the language applies the next time the app opens.
- Safeguards in the tests: every database version has its migration and exported schema, and the backup contains all the database tables.
- README: how to update without losing anything (back up before installing, never uninstall).

### Kept
- All data is kept on update; the database does not change.

## [0.22.0] - 2026-11-28

Fixes from the security audit.

### Added
- Reminders hidden on the lock screen: tasks and habits only appear once the phone is unlocked (setting in Reminders, on by default).
- README: a warning about backups, which are not encrypted (do not put them in the cloud), and the list of libraries used with their version and license.

### Fixed
- Two very quick taps in the shop can no longer spend the same gold twice.
- After midnight, screens move to the new day, even if the app stayed open.

### Changed
- Libraries updated (Kotlin 2.4, Compose, Room, WorkManager, stable Health Connect, Glance…).

### Kept
- All data is kept on update; the database does not change.

## [0.21.0] - 2026-11-28

Two new themed journeys, in France.

### Added
- Wine Route: Épernay, Hautvillers, Riquewihr, Clos de Vougeot, Beaune, Châteauneuf-du-Pape, Limoux, Saint-Émilion, Bordeaux and Cognac (10 stops, 150 km).
- Loire Valley châteaux: Orléans, Chambord, Cheverny, Blois, Chaumont-sur-Loire, Amboise, Clos Lucé, Chenonceau, Villandry, Azay-le-Rideau, Fontevraud and Saumur (12 stops, 104 km).
- 4 new illustrations: wine cellar, Burgundy glazed roofs, château on the water, French formal gardens.
- Everything is translated into English.

### Kept
- All data is kept on update; the database does not change.

## [0.20.0] - 2026-11-28

The first themed journeys.

### Added
- Way of St James: from Le Puy-en-Velay to Cape Finisterre, by Conques, Moissac, Saint-Jean-Pied-de-Port, Roncesvalles, Pamplona, Puente la Reina, Burgos, León, O Cebreiro and Santiago de Compostela (12 stops, 128 km).
- Capitals of Europe: Paris, London, Brussels, Luxembourg, Berlin, Vienna, Bratislava, Budapest, Ljubljana, Vatican City, Madrid and Lisbon (12 stops, 160 km).
- Silk Road: Venice, Murano, Istanbul, the Sultanhanı caravanserai, Tabriz, Bukhara, Samarkand, Kashgar, Dunhuang, Jiayuguan and Xi'an (11 stops, 156 km), with its own dotted map of Asia.
- 12 new illustrations: cloister, Romanesque bridge, Galician round houses, Louvre pyramid, Tower Bridge, Berlin television tower, Prater Ferris wheel, Chain Bridge, caravanserai, bazaar, camel caravan, terracotta army.
- Themed journeys have their own section in "My journeys" and are chosen, like countries, once the Tour de France is completed.
- Everything is translated into English.

### Kept
- All data is kept on update; the database does not change.

## [0.19.0] - 2026-11-28

Journeys in English: the app is now fully bilingual.

### Added
- In English, journeys are fully translated: cities, countries, architecture, culture, facts and souvenirs of the 207 stops (world tour, Tour de France and eighteen European countries), journey titles and introductions, and illustration descriptions for screen readers.

### Kept
- Passport stamps, souvenirs earned and progress do not change; neither does the database.

## [0.18.0] - 2026-11-27

Eight new countries, in northern and eastern Europe.

### Added
- Ireland: Dublin, Glendalough, Kilkenny, the Rock of Cashel, Blarney, Killarney, the Cliffs of Moher, Galway and the Aran Islands.
- Norway: Oslo, Bygdøy, Heddal stave church, Preikestolen, Bergen, Flåm, Geiranger, Trondheim, Lofoten and the North Cape.
- Sweden: Stockholm, the Vasa Museum, Uppsala, Mora, Gothenburg, Malmö, Ales stenar, Visby and the Jukkasjärvi ice hotel.
- Denmark: Copenhagen, the Little Mermaid, Helsingør, Roskilde, Møns Klint, Odense, Billund, Aarhus and Skagen.
- Poland: Warsaw, Chopin's birthplace, Toruń, Malbork, Gdańsk, Poznań, Wrocław, the Wieliczka salt mine and Kraków.
- Czech Republic: Prague's astronomical clock and Charles Bridge, Prague Castle, Karlštejn, Kutná Hora, Telč, Český Krumlov, Plzeň and Karlovy Vary.
- Hungary: the Parliament, the Széchenyi baths and Fisherman's Bastion in Budapest, Szentendre, Esztergom, Lake Balaton, Pécs, the puszta and Eger.
- Croatia: Zagreb, Plitvice, Pula, Zadar, Split, Hvar, Ston and Dubrovnik.
- 17 new illustrations: Irish round tower, cliffs, stave church, fjord, northern lights, longship, Little Mermaid, colorful quayside houses, ramparts, Budapest Parliament, thermal baths, waterfalls, salt chapel, toy bricks, shadoof well, Lofoten cabins, twisting tower.
- These countries are chosen, like the others, once the Tour de France is completed.

### Kept
- All data is kept on update; the database does not change.

## [0.17.0] - 2026-11-27

Sentier speaks English: choose the language in settings.

### Added
- "Language" setting (Progress tab): Same as phone, Français or English. The app restarts to apply the choice.
- The whole interface in English: screens, notifications, reminders, widgets, weekly review, challenges, badges, treasures, seasonal challenges and habit templates. Dates, times and numbers follow the chosen language.

### Coming
- The texts of journey stops (cities, architecture, culture, facts) stay in French for now; their translation comes in a later version.

### Kept
- French remains the default language. All data is kept; the database does not change.

## [0.16.0] - 2026-11-27

Five new European countries.

### Added
- Netherlands: Amsterdam, the Zaanse Schans and Kinderdijk windmills, the Keukenhof tulips, Delft, Rotterdam, Utrecht, the Hoge Veluwe and Giethoorn.
- Belgium: Brussels and the Atomium, Antwerp, Ghent, Bruges, Ypres, Waterloo, Dinant, Liège and Spa.
- Switzerland: Geneva, Lavaux, Montreux, Zermatt, the Jungfraujoch, Bern, Lucerne, Zurich and Appenzell.
- Austria: Vienna, Melk, Linz, Hallstatt, Salzburg, Innsbruck, the Grossglockner, Graz and Lake Neusiedl.
- Greece: Athens, Corinth, Mycenae, Olympia, Delphi, Meteora, Mount Olympus, Thessaloniki and Santorini.
- 17 new illustrations: windmills, tulip fields, cube houses, Atomium, water jet, mountain train, Hallstatt, ski jump, Corinth Canal, Lion Gate, Acropolis, Meteora, Santorini…
- These countries are chosen, like the first five, once the Tour de France is completed.

## [0.15.0] - 2026-11-27

Travel passport, seasonal challenges, automatic sleep and workouts.

### Added
- Travel passport (Journey tab, "My passport"): a stamp for every stop reached, across all journeys, dated the day the stop was reached and in the country's ink. One page per journey, upcoming stops dotted, and on the cover the number of stamps, countries and completed journeys. Stops already reached get their stamp as soon as you update.
- Seasonal challenges (Progress tab): ten challenges that come back every year, from New Year to the holiday truce, by way of Valentine's Day, spring, summer, back to school, Halloween, November and the Advent calendar. Each earns an XP and gold bonus and a rare badge; when none is running, the next one is announced.
- Rare badges: one per seasonal challenge, with the number of times it has been won. They are added to the 14 badges without changing the treasures already earned.
- Automatic sleep and workouts (Habits tab, with Health Connect): nights fill in the sleep habit (hours slept) and workouts tick the sport habit, over the last 7 days. Optional setting; a value entered by hand is never lowered.

### Changed
- The app stays entirely in French even on a phone set to another language: the date picker calendar, the time picker clock and numbers now follow French.

### Kept
- All data (tasks, habits, XP, journeys) is kept on update; the database does not change.

## [0.14.0] - 2026-11-27

Journeys by country: the Tour de France, then five first European countries.

### Added
- Tour de France, unlocked once the world tour is completed: 14 stops from Notre-Dame to the Arc de Triomphe, by Reims, Strasbourg, Chamonix, Lyon, Avignon, Marseille, Carcassonne, Biarritz, Bordeaux, Chambord, Carnac, Mont-Saint-Michel and Lille (about 210 km of walking).
- After France, you choose the next country: Italy, Spain, Portugal, the United Kingdom or Germany, 8 to 9 stops each, with architecture, culture, a fact and a souvenir at every stage.
- Steps walked after finishing a journey already count for the next one.
- A detailed map of the country for journeys in Europe, still drawn by the app from Natural Earth.
- 36 new monument illustrations (cathedrals, castles, lighthouse, trulli, Colosseum, leaning tower, aqueduct…).
- "My journeys": the list of all journeys; finished ones can be opened again with their stops and souvenirs.
- The current journey and finished journeys are included in backups (older ones can still be read).

### Kept
- World tour progress, its stops already rewarded and its souvenirs do not change on update.

## [0.13.0] - 2026-11-27

Weekly review, year calendar and habit journal.

### Added
- Weekly review: every Sunday at 6 pm (time adjustable, or can be turned off in Reminders), a notification sums up the week. It opens a screen with active days, habits and tasks compared with the week before, highlights (best day, standout habit, 3-month record, step record) and a slightly higher goal for the following week, tracked day by day. The review is also in the Progress tab.
- Heatmap calendar in statistics: the whole year at a glance, one square per day, darker when the day was full. Tapping a square shows its details.
- Note of the day for each habit, like a small journal: a button on the Today screen to write it, the note shows below the habit, and all notes can be found in the habit's page. Notes are included in backups (older backups can still be read).

## [0.12.0] - 2026-11-27

Tablets, illustrations and finishing touches.

### Added
- Layout for tablets, unfolded foldables and landscape: navigation moves to a side rail and content stays centered instead of stretching.
- An illustration for every stop of the world tour (Eiffel Tower, Parthenon, Taj Mahal, Kyoto pagoda, Sydney Opera House, Reykjavik northern lights…), drawn by the app, with no downloaded image.
- A small confirmation vibration when you tick a task or a habit (it follows the phone's setting).
- Widget previews in the picker, in light or dark theme (Android 12 and later).

## [0.11.0] - 2026-11-27

Automatic backup and streak freeze.

### Added
- Automatic weekly backup to a chosen folder (on the phone, an SD card or a synced folder), with a first backup right away; the last four are kept.
- Streak freezes: when no rest day is left, a freeze protects the streak for a missed day. One freeze is given at the start and then every quarter, and the shop sells them for 40 gold coins (two in reserve at most). A freeze only protects the days that follow its arrival.

## [0.10.0] - 2026-11-27

Search, manual order and task calendar.

### Added
- Search in tasks (titles and notes), ignoring capitals and accents.
- Three layouts for the Tasks tab, remembered: by date, "My order" and calendar.
- "My order": arrange tasks by dragging their handle; with a screen reader, the "Move up" and "Move down" actions do the same.
- Month calendar: a dot for each task planned each day, the list of the chosen day below, and quick add puts the task on that day.

## [0.9.0] - 2026-11-27

Welcome and reminders per habit.

### Added
- Welcome on first launch, in four screens: welcome, choice of first habits from the templates, step goal (fixed or adaptive) and morning and evening reminders. It can be skipped in one tap and is not shown after an update.
- Reminder per habit, at the time chosen in its page: only if it is not done yet and its quota for the period is not reached, with a "Done" button for yes/no habits.
- Habit reminders are part of the backup; backups from previous versions can still be read.

## [0.8.0] - 2026-11-27

Statistics, adaptive goal, theme and animations.

### Added
- "Statistics" screen (Progress tab) over 7 days, 30 days or 12 months: charts of steps (with the goal line), habits done and XP earned, active days, record, average, and success rate of each habit.
- Optional adaptive step goal: every day, it follows your steps of the last two weeks (the median, plus 10%), without moving more than 1,000 steps from one day to the next, between 3,000 and 20,000 steps.
- Choice of theme: same as the phone, always light or always dark (Progress tab > Theme).
- On-screen celebrations with confetti: new level, badge earned, challenge completed and new treasure. Animations are off if they are off in the phone's accessibility settings.

## [0.7.0] - 2026-11-27

Widgets and backup.

### Added
- "Today" home screen widget: the streak, today's steps and things to do, ticked off with one tap without opening the app (XP and gold included).
- Small "Steps and streak" widget: today's steps with their goal, the streak and the level.
- Widgets update as soon as a task, a habit or the steps change, and at least every 30 minutes.
- Backup (Progress tab): export all data (tasks, habits, steps, game, journey, settings) to a JSON file kept wherever you like, and restore it on this phone or a new one.
- The restore asks for confirmation, checks the file and is all-or-nothing: a damaged file changes nothing.

## [0.6.0] - 2026-11-26

Challenges and treasures.

### Added
- Weekly challenges, from Monday to Sunday, in the Progress tab: 70,000 steps ("The Silk Road"), workout 7 days in a row ("Olympic spirit"), active 5 days ("Kaizen"), 10 tasks, 3 hard tasks ("The labours of Hercules") and 15 habits ("The mate ritual").
- Each completed challenge earns a bonus of 30 to 80 XP, with the matching gold, paid right away.
- 17 rare treasures from the world's cultures (Portuguese compass, raku bowl, Murano glass, Fabergé egg, moai…), earned with levels, streaks, badges and challenges. Rare, epic or legendary, each has its story and its "Did you know?" fact.
- The travel journal, in the Journey tab, gathers the souvenirs of the stops and the treasures.
- A new treasure is announced as soon as it is earned, wherever you are in the app.
- 2 new badges: "Challenge met" (1 challenge) and "Adventurer" (10 challenges).

## [0.5.0] - 2026-11-26

The world tour.

### Added
- "Journey" tab: your steps take you around the world eastward, from Paris to Paris, in 25 stops (about 700 km of walking; the first stops are close).
- For each stop: its architecture, its culture and a "Did you know?" fact.
- A typical souvenir to bring back from each country (daruma, babouches, Persian rug, pandeiro…), gathered in a collection.
- Dotted world map drawn by the app, with no online service: arced legs, path travelled, position, next stop.
- Each stop reached earns 15 XP and 3 gold coins.
- 2 new badges: "On the road" (5 stops) and "Around the world" (all 25 stops).

### Fixed
- The reminder bell is aligned to the right of the Today screen.

## [0.4.0] - 2026-11-26

Stage 4: reminders.

### Added
- Morning reminder: the plan for the day (tasks, overdue ones, habits, current streak).
- Evening reminder: what is left to do, only if something is left, with an alert when the streak is at stake.
- "Done" button in the evening reminder to complete a task or a habit without opening the app, XP and gold included.
- "Reminders" screen (bell at the top of the Today screen): turn each reminder on, choose its time, receive a test.
- Habits with a flexible frequency (3 times a week…) are only reminded if their quota is not reached.
- Reminders are off by default; the notification permission is only asked when you turn them on.

## [0.3.0] - 2026-11-26

Stage 3: the game.

### Added
- Experience and gold for each task completed, habit done and step goal reached, according to difficulty.
- Levels, with progress visible at the top of the Today screen.
- Personal reward shop: add, edit, take a reward with your gold.
- Day streak with rest days: one missed day does not break the streak (1 rest day at the start, 1 more every 7 active days, 2 at most).
- 10 badges to unlock.
- Choice of difficulty for tasks and habits.

### Changed
- Database at version 3, with a migration that keeps everything.
- Undoing a completion also removes the XP and gold earned.
- Much lighter APK (4 MB instead of 48): unused code and resources are removed at build time (R8).

### Project
- Every APK is installed on an emulator and explored automatically before being published.
- Dependency updates grouped once a month.
- README in English.

## [0.2.0] - 2026-11-25

Stage 2: habits and steps.

### Added
- Habits in the style of Loop Habit Tracker: yes/no or measurable, flexible frequency (every day, X times a week or a month), boxes for the last 5 days, 6 ready-made templates.
- Strength score of each habit, computed with Loop's formula.
- Steps read from Health Connect, with the phone's sensor as a fallback: adjustable goal, kilometres of the day, last 7 days, total distance.
- Steps and habits of the day on the Today screen.

### Changed
- Database at version 2, with a migration that keeps tasks.

### Project
- Presentation README with automatically generated screenshots.
- Versions numbered by stage, release notes taken from this changelog.
- Preview APKs of pull requests deleted automatically when they close.
- Signing key provided by the repository secrets.

## [0.1.0] - 2026-11-25

Stage 1: tasks.

### Added
- Today screen with the day's progress and quick add.
- Tasks with color-coded priority, due date, subtasks and lists, in the style of Tasks.org.
- Recurrence: every day, every N days, certain weekdays, every month, counted from completion.
- Local storage (Room), Credits page and GPL-3.0 license.
- Automatic APK build and publication with GitHub Actions.

[0.5.0]: https://github.com/rliu-labs/motivation-app/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/rliu-labs/motivation-app/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/rliu-labs/motivation-app/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/rliu-labs/motivation-app/releases/tag/v0.2.0
