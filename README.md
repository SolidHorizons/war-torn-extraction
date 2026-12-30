# War-torn Extraction 1.2.0

Een zelfstandige mod voor Minecraft Java 26.3, Forge 66.1.13 of NeoForge 26.3.0.119 en Java 25. Installeer op de client en de server de jar voor dezelfde loader. De mod gebruikt de technische ID `wartornextraction`. Alleen het thuisstation is als nieuw item geregistreerd.

## Veldgids in het spel

Druk in de wereld op **G**. Je kunt de toets wijzigen via de besturing onder **War-Torn veldgids**. Gebruik links en rechts of de pijltjestoetsen om een locatie te kiezen. De laagknop wisselt tussen bovenaanzicht, een doorsnede zonder daken en eventuele bunkers of scheepsdekken. Een groen plusje geeft een extractiepunt aan. Klik op **Buit** of **Bewakers** voor extra markeringen en beweeg de muis erover voor details. Aantallen gelden voor de hele locatie. De kaart toont het bouwplan en de startposities. Een locatie kan in de wereld 180° gedraaid zijn.

**Handboek** opent de uitleg over terugkeer en zes afzonderlijke bewakersprofielen. Blader met de pijltjestoetsen. Beweeg de muis horizontaal over het model om het vanuit een andere hoek te bekijken. Met **Kaarten** keer je terug. Sluit met G of Escape. De wereld blijft actief tijdens het lezen. Zoek dus eerst dekking.

## Op pad in survival

1. Maak een thuisstation. Je ontgrendelt het recept met een kompas. De bovenste rij is ijzerstaaf, kompas, ijzerstaaf. De middelste rij is redstonestof, zeilsteen, redstonestof. Leg onderaan drie ijzerstaven.
2. Zet het blok in de bovenwereld. Laat twee luchtblokken boven het station vrij en klik er met een lege hand op. Je koppeling blijft bewaard na uitloggen en overlijden. Je bed en gewone respawnpunt blijven intact. Je kunt later een ander station koppelen.
3. Optioneel kun je met één gewoon kompas in je hoofdhand op je gekoppelde station klikken. Een kompas zonder papier zoekt een hoofdbasis. Houd papier in je tweede hand om een kleinere buitenpost te zoeken. Het papier wordt niet verbruikt. De mod zoekt in maximaal twee ringen van het spreidingsraster. Bij een signaal krijgt het kompas de naam en de moeilijkheidsgraad van de locatie. Ook bij binnenkomst verschijnt de beoordeling. Een kompas met een bestaand doel blijft intact. De zoekfunctie heeft een wachttijd van 20 seconden. Bij geen signaal kun je het verderop proberen.
4. Zoek de bevoorradingsvaten. De moeilijker bereikbare commandovaten bevatten onder meer diamanten, diamantuitrusting of een totem. De bewakers verschijnen één keer bij het genereren van het terrein. Op vreedzaam worden ze overgeslagen. Leeggehaalde vaten vullen zich niet opnieuw.
5. Zoek een groene vlag, een verlicht vak met een witte X en een groene radio. Stap het vak in en klik op de radio. Je hebt 10 seconden lang een werkend signaal nodig. Blijf binnen de 7 × 7 blokken. Schade, weglopen, opnieuw klikken, opstappen, overlijden of uitloggen breekt het aftellen af.
6. Je verschijnt met je inventaris boven op je gekoppelde thuisstation. Als de bestemming geblokkeerd, verdwenen of buiten de wereldgrens is, blijf je ter plekke. Wonden en effecten blijven actief.

De drie radio’s per hoofdbasis en de enkele radio per buitenpost zijn vaste blokken zonder item of recept. Meerdere spelers kunnen tegelijk dezelfde radio gebruiken. Iedereen heeft een eigen bestemming en timer.

## Locaties en moeilijkheid

De beoordeling van 1 tot 5 beschrijft de vaste bezetting en het terrein. De gekozen Minecraft-moeilijkheidsgraad en de uitrusting van je groep blijven van invloed. De aantallen hieronder gelden per volledig gegenereerde locatie.

| Locatie | ID | Gevaar | Blokken | Vaten | Bewakers | Radio’s |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Vliegbasis | `airbase` | 4/5 | 253 × 209 | 32 | 32 | 3 |
| Fort IJzerwal | `garrison` | 5/5 | 221 × 211 | 41 | 38 | 3 |
| Vliegdekschip | `carrier` | 5/5 | 263 × 101 | 34 | 31 | 3 |
| Controlepost | `checkpoint` | 1/5 | 39 × 29 | 2 | 1 | 1 |
| Veldkliniek | `field_clinic` | 1/5 | 45 × 33 | 3 | 1 | 1 |
| Wrakveld | `crash_site` | 1/5 | 49 × 37 | 2 | 1 | 1 |
| Zendstation | `relay` | 2/5 | 43 × 41 | 3 | 3 | 1 |
| Brandstofdepot | `fuel_depot` | 2/5 | 55 × 43 | 3 | 3 | 1 |
| Gestrand konvooi | `convoy` | 2/5 | 73 × 29 | 4 | 3 | 1 |
| Grenspost | `watch_post` | 2/5 | 41 × 43 | 3 | 3 | 1 |
| Artilleriestelling | `artillery` | 3/5 | 63 × 49 | 5 | 5 | 1 |
| Overslagterrein | `supply_yard` | 3/5 | 61 × 51 | 5 | 5 | 1 |
| Schuilbunker | `bunker` | 3/5 | 51 × 47 | 4 | 5 | 1 |

### De drie hoofdbasissen

- **Vliegbasis** heeft twee startbanen, vier hangars, een terminal met twee verdiepingen, een verkeerstoren, radar, brandstoftanks, een laadkraan en een ondergrondse commandopost.
- **Fort IJzerwal** heeft een buitenring met artillerie, voertuigloodsen en legering. De tweede verdedigingslinie bewaakt de cellen, de schietbaan en de commandobunker. De poorten zijn kwetsbare oversteekplaatsen.
- **Vliegdekschip** heeft zes ladders vanaf zee. Vier trappen verbinden het vliegdek met de hangar. Nog vier trappen leiden naar de turbines, slaapplaatsen en beveiligde opslag onder de waterlijn. Op het vliegdek staat een commandotoren met drie verdiepingen.

### De bewaking

De zes typen zijn eigen vijandelijke entiteiten met een uniform, modelonderdelen, bewapening en vaardigheden per rol. Bewakers vallen elkaar niet aan. Na een gevecht proberen ze terug te keren naar hun post.

| Rol | Herkenning en gedrag |
| --- | --- |
| Schutter | Groene helm en blauwgroen vizier. Krijgt bij het laden van de kruisboog 2,25 seconden weerstand, maximaal eens per 6 seconden. |
| Patrouilleur | Zandkleurige pet en radio op de rug. Loopt tussen twee punten en kan een zichtbare speler eens per 15 seconden 3 seconden laten oplichten. |
| Scherpschutter | Camouflagekap en groen vizier. Schiet nauwkeurig tot 26 blokken en maakt een hoorbare klik bij het laden. |
| Bestormer | Oranje vizier en ijzeren bijl. Sprint als een zichtbare speler op 3 tot 10 blokken afstand komt. |
| Pantserwacht | Zware schouderplaten, rood vizier en strijdknots. Duwt spelers terug en is moeilijk weg te slaan. Alleen op hoofdbasissen. |
| Commandant | Rode baret en gouden schouderstukken. Roept bij zichtcontact elke 5 seconden beschikbare schutters, bestormers en patrouilleurs in de buurt op en versnelt ze even. Alleen op hoofdbasissen. |

### Spreiding en upgrades

Installeer per loader één Extraction-jar. Verwijder bij een update de oude jar uit je eigen mods-map. Maak vooraf een kopie van je wereld. De nieuwe indelingen verschijnen in nieuwe chunks met bouwwerken ingeschakeld in de bovenwereld. Al gegenereerde blokken blijven staan. Opgeslagen structuren uit 1.0 houden hun oorspronkelijke bouwplan voor ontbrekende chunks. De kaart en de beoordeling in deze gids gaan uit van de nieuwe indelingen.

Bij het laden van bestaande gebieden vervangen de eigen bewakers de gemarkeerde bewakers uit versie 1.1 op hun eerste actieve AI-tick. Rol, post, patrouillepunt en het percentage resterende gezondheid blijven behouden. Ongemarkeerde Minecraft-mobs blijven staan.

De mod plaatst de bouwwerken na de begroeiing. Bij de terreinaanleg worden stammen en boomkronen weggehaald en krijgt open terrein aangestampte modder. De wijziging geldt voor nieuwe chunks. Bestaande bomen in oude chunks blijven staan om bouwwerken van spelers te sparen. Er is geen achtergrondtaak die geplante bomen verwijdert.

De hoofdbasissen delen een raster met maximaal één kandidaat per 96 × 96 chunks. Buitenposten delen een tweede raster van 42 × 42 chunks en vermijden de kandidaten voor hoofdbasissen in een straal van 12 chunks. Ongeschikte hellingen, te ondiepe zeeën en verkeerde biomen vallen af. De landlocaties krijgen een extra terreinovergang van acht blokken per zijde voor hoofdbasissen en vier voor buitenposten. Elke indeling kan 180° gedraaid zijn.

### Andere mods

Vanilla-buit is altijd beschikbaar. Met Stims of War-torn Medical geïnstalleerd kunnen er ook injectoren en medische hulpmiddelen verschijnen. De optionele itemtags `wartornextraction:field_stims` en `wartornextraction:medical_supplies` laten uitbreiding via een datapack toe. De zeven buittabellen voor algemene voorraad, rantsoenen, techniek, munitie, medische voorraad, inlichtingen en commandobuit staan in `data/wartornextraction/loot_table/chests/`. Je kunt de spreiding en toegestane biomen aanpassen via `worldgen/structure_set/military_sites.json`, `worldgen/structure_set/outposts.json` en `tags/worldgen/biome/has_structure/` in dezelfde namespace.

### Testen met commando’s

In de offline veldgids staat onder **Verken het terrein** het zoekcommando voor de geselecteerde locatie. Gebruik het in de bovenwereld met commando’s ingeschakeld.

```mcfunction
/give @s wartornextraction:return_station
/locate structure wartornextraction:airbase
/locate structure wartornextraction:garrison
/locate structure wartornextraction:carrier
/locate structure #wartornextraction:military_sites
/locate structure #wartornextraction:main_bases
/locate structure #wartornextraction:outposts
/locate structure wartornextraction:field_clinic
```

## Ontwikkelen

Open de projectmap met `settings.gradle` in IntelliJ en selecteer JDK 25 als Gradle JVM. De map `.run` bevat startconfiguraties voor client en server per loader. De spelcode en de bouwplannen staan in `src/main/java/net/solidhorizons/wartornextraction/`. De mappen `src/forge` en `src/neoforge` bevatten de registraties en eventkoppelingen. De map `src/gametest` wordt alleen opgenomen bij gebruik van `-PgameTests`.

```powershell
.\gradlew.bat build
.\gradlew.bat -PgameTests :forge:runGameTestServer :neoforge:runGameTestServer
.\gradlew.bat :forge:runClient
.\gradlew.bat :neoforge:runClient
```

De installatiebestanden staan in `forge/build/libs/` en `neoforge/build/libs/`. Gebruik de jar zonder `-sources`. De speltests controleren de tijdslimiet, spelersisolatie, veilige terugkeer, kompas, opgeslagen koppelingen, schade, recept, wereldgeneratie, opgeslagen structuren, terreinindeling en buit. De testserver draait in een tijdelijke vlakke wereld. Voor de terreinkeuze gebruiken de tests de normale wereldgenerator met seed 4207. De test voor plaatsing controleert de chunks met alle vaten en radio’s. Een routetest controleert op de bouwplannen of alle radio’s, bewakers, vaten en de zes scheepsladders onderling bereikbaar zijn.

De overkoepelende werkmap kan alle drie de mods samen bouwen en testen met `.\build-mods.ps1 -GameTests`. Het testproces exporteert de bouwplannen voor een offline veldgids. De back-ups van versies 1.0 en 1.1 staan in `.migration/backups/extraction-1.0.0/` en `.migration/backups/extraction-1.1.0/`. Het oorspronkelijke Fabric-prototype voor 1.20.1 staat in `.migration/backups/before-extraction/` in die werkmap. De oude voorbeelditems maken geen deel meer uit van deze mod.

De eigen skins staan onder `assets/wartornextraction/textures/entity/`. Je kunt ze vanuit de projectmap opnieuw genereren met `java tools/GuardSkins.java`. De 3D-onderdelen staan in `client/GuardRenderer.java`. De clienttest gebruikt `-PgameTests -PguideCheck -PguideWorld :forge:runClient :neoforge:runClient`. Deze start per loader een aparte vlakke wereld in de buildmap en slaat afbeeldingen van de veldgids en de bewakers op.
