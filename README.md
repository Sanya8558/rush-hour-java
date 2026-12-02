# Rush Hour – Java

Java 21 és Maven használatával készülő, kétszemélyes,
parancssoros Rush Hour NxM játék.

A projekt egy egyetemi beadandó részeként, lépésenként készül.

## Jelenlegi állapot

A játék konzolból vezérelhető, az ember és a gép felváltva következik.
A pályák szövegfájlból betölthetők. A játékállás mentése a pálya mellett
az emberi játékos nevét és a következő kört is megőrzi.
A program bekéri a játékos nevét, és győzelemkor megjeleníti azt.

Az eredménytárolást és a ranglista lekérdezését a `ScoreRepository` végzi.
A program a győztes eredményét automatikusan elmenti a
`data/scores.db` SQLite-adatbázisba. Az ismételt győzelmek
növelik a játékos számlálóját.

A `scores` paranccsal megjeleníthető a ranglista.
Megtekintése nem vált kört és nem módosítja az eredményeket.
Kilépéskor és döntetlennél nem rögzítünk győzelmet.

A `data` és `logs` mappák helyi adatokat tartalmaznak,
ezért a `.gitignore` kizárja őket a verziókezelésből.

Elkészült:

- Java 21 Maven projektalap és Git-verziókezelés.
- GitHub-tároló és az IDE-beállításokat, valamint a buildkimenetet kizáró `.gitignore`.
- `Main` belépési pont és a játékmenetet vezérlő `Game` osztály.
- Futtatható JAR készítése a szükséges könyvtárakkal együtt.
- Automatikus kódstílus-ellenőrzés Checkstyle használatával.
- JaCoCo lefedettségmérés és jelentéskészítés.
- A `rushhour.logic` és `rushhour.io` csomagok osztályaira,
  valamint a `rushhour.Game` osztályra külön-külön legalább
  80% sorlefedettség automatikus ellenőrzése.
- Módosíthatatlan adatmodellek a pozíciókhoz, járművekhez,
  táblákhoz, kijáratokhoz és játékműveletekhez.
- A járművek táblahatárainak, azonosítóinak és átfedéseinek ellenőrzése.
- A céljárművek és saját kijárataik ellenőrzése.
- Táblán belüli csúsztatás, a teljes útvonal akadályellenőrzésével.
- Új táblaállapot létrehozása az eredeti állapot módosítása nélkül.
- A céljárművek kivezetése és a győztes meghatározása.
- Beégetett 6×12-es kezdőpálya.
- Konzolos táblakiírás sor- és oszlopjelölésekkel, valamint a kijáratok felsorolásával.
- Konzolos parancskezelés és körváltás.
- A szabályos műveletek járművenkénti összegyűjtése.
- Véletlenszerű gépi műveletválasztás.
- Döntetlen felismerése, ha nincs szabályos művelet.
- Szöveges pályaformátum és mintapálya a `boards/default.txt` fájlban.
- UTF-8 pályafájlok beolvasása és mentése.
- Induláskori fájlbetöltés, sikertelen betöltésnél alapértelmezett pálya használata.
- Játék közbeni `save` és `load` parancsok a teljes játékálláshoz.
- `GameState` és `Turn` adatmodellek, valamint `GameStateFileService`.
- A korábbi, csak pályát tartalmazó fájlok betöltésének támogatása.
- Játékosnév bekérése és ellenőrzése.
- `PlayerScore` adatmodell és SQLite-alapú `ScoreRepository`.
- Győzelmek automatikus mentése és konzolos ranglista.
- Fájlos naplózás Logback használatával.
- 163 sikeres automatikus teszteset a játéklogikához,
  a konzolos működéshez, a fájlkezeléshez és az adatbázishoz.
- Rövid magyar magyarázó kommentek a Java-kódban.
- Az egymezős járművek elutasítása: minden jármű legalább két mezőt foglal el.


## A játék működése

Az ember céljárműve A, a gépé B. A többi jármű mozgatható akadály.
Mindkét játékos bármelyik járművet mozgathatja.

A járművek csak a saját tengelyük mentén csúszhatnak.
Egy lépésben több mezővel is elmozdulhatnak, ha a teljes út szabad.
Nem fordulhatnak el, nem fedhetik egymást, és nem ugorhatnak át egymáson.

Az ember kezd. Sikeres emberi mozgatás után a gép automatikusan
választ és végrehajt egy szabályos műveletet. Először a szabályos
művelettel rendelkező járművek közül választ, majd az adott jármű
lehetséges műveletei közül.

Hibás parancs, tiltott lépés, súgókérés, táblakiírás,
ranglistanézés és mentés után az ember köre folytatódik.
Játékállás betöltésekor a mentett kör áll vissza. Ha a gép következik,
automatikusan végrehajtja a következő műveletét.

A céljármű saját kijáratán történő sikeres kivezetése győzelmet jelent.
A kivezetett céljármű tulajdonosa nyer, függetlenül attól,
hogy ki kezdeményezte a műveletet. A program kiírja a győztest,
elmenti az eredményt, és befejezi a játékot.

Ha egyik járművel sem végezhető szabályos művelet,
a játék döntetlennel zárul.

### Játékosnév

A program a `Játékos neve>` felszólításnál kéri be az ember nevét.

- A név nem lehet üres vagy csak szóközökből álló szöveg.
- A név elején és végén lévő szóközöket eltávolítja.
- A néven belüli szóközök megmaradnak.
- A `Gép` név kis- és nagybetűtől függetlenül az automatikus ellenfélnek van fenntartva.

### Kezdőpálya

Induláskor a program a `boards/default.txt` fájlból tölti be,
ellenőrzi és megjeleníti a pályát.

Hiányzó, olvashatatlan vagy hibás fájl esetén hibaüzenetet ír ki,
majd a beégetett alapértelmezett pályával indul.

A relatív fájlútvonalakat az aktuális munkamappához képest értelmezi.
A megadott példákhoz a projekt gyökérmappájából indítsuk a programot.

## Fordítás és indítás

Java 21 és Maven szükséges.

A projekt mappájában a teljes ellenőrzés és csomagolás:

```shell
mvn clean install
```

A függőségeket tartalmazó JAR indítása:

```shell
java -jar target/rush-hour-java-1.0-SNAPSHOT-jar-with-dependencies.jar
```

IntelliJ-ben a `Main` osztály futtatásával is elindítható.
A munkamappa itt is a projekt gyökérmappája legyen.

A `Main` létrehozza a `Game` objektumot és meghívja annak
`start()` metódusát. A játékmenetet a `Game` osztály vezérli.

## Használható parancsok

A név megadása után az alábbi parancsokat a játék
`Parancs>` sorában adhatjuk meg:

| Parancs | Működés |
| --- | --- |
| `A 2` | A mozgatása két mezővel a pozitív irányba. |
| `C -1` | C mozgatása egy mezővel a negatív irányba. |
| `exit A` | A teljes kivezetése a saját kijáratán. |
| `board` | A tábla ismételt megjelenítése. |
| `help` | Súgó megjelenítése. |
| `save boards/mentes.txt` | A pálya, a játékosnév és a következő kör mentése. |
| `load boards/mentes.txt` | Játékállás vagy korábbi pályafájl betöltése. |
| `scores` | A mentett győzelmek ranglistájának megjelenítése. |
| `quit` | Kilépés. |

Pozitív távolság jobbra vagy lefelé, negatív távolság balra
vagy felfelé jelent mozgást, a jármű rögzített irányától függően.
Nulla távolság nem megengedett.

### Mentés és betöltés

A célmappának léteznie kell. A mentés létrehozza a fájlt,
vagy felülírja a már létező fájl tartalmát.

A szóközt tartalmazó útvonalakat idézőjelek nélkül adjuk meg:

```text
save boards/sajat palya.txt
load boards/sajat palya.txt
```

A TXT-mentés a pálya méretét, járműveit és kijáratait,
az emberi játékos nevét és a következő kört tárolja.
Sikeres betöltéskor mindezek visszaállnak. Ha a mentés szerint
a gép következik, automatikusan végrehajtja a következő műveletét.

A mentés nem vált kört. Mivel mentési parancsot az ember adhat meg
a saját körében, az így készített mentésekben az ember következik.

A korábbi, csak pályát tartalmazó fájlok továbbra is betölthetők.
Ilyenkor az aktuális játékosnév megmarad, és az ember következik.
Sikertelen betöltéskor az aktuális pálya, játékosnév és kör változatlan marad.
A beégetett alapértelmezett pályára váltás csak az induláskori
kezdőpálya-betöltés hibájánál történik.

A játékállás mentési formátuma a pályaleírás előtt három fejlécsort tartalmaz:

```text
RUSH_HOUR_SAVE 1
PLAYER Sanya
TURN HUMAN
BOARD 6 12
VEHICLE A HORIZONTAL 2 3 2
VEHICLE B HORIZONTAL 2 4 10
VEHICLE C VERTICAL 3 2 6
VEHICLE D VERTICAL 2 4 8
EXIT A RIGHT 3
EXIT B LEFT 4
```

A `TURN` értéke `HUMAN` (ember) vagy `MACHINE` (gép).
A `PLAYER` sor az emberi játékos nevét tartalmazza.
A ranglista adatai külön, az SQLite-adatbázisban maradnak;
a játékállás betöltése nem állítja vissza és nem módosítja őket.

## A pályafájl formátuma

A pályák UTF-8 kódolású szövegfájlok.

Példa:

```text
# A tábla mérete: sorok és oszlopok
BOARD 6 12

# Jármű: azonosító, irány, hossz, kezdősor, kezdőoszlop
VEHICLE A HORIZONTAL 2 3 2
VEHICLE B HORIZONTAL 2 4 10
VEHICLE C VERTICAL 3 2 6
VEHICLE D VERTICAL 2 4 8

# Kijárat: céljármű, oldal, sor vagy oszlop
EXIT A RIGHT 3
EXIT B LEFT 4
```

A formátum szabályai:

- Az első adatsor a `BOARD` sor, amely a sorok és oszlopok számát adja meg.
- A `VEHICLE` sor egy jármű adatait tartalmazza.
- A jármű azonosítója egyetlen nagy A–Z betű.
- A jármű hossza legalább két mező.
- Az irány `HORIZONTAL` vagy `VERTICAL`.
- A jármű kezdőpozíciója a bal szélső, illetve felső mezője.
- Az `EXIT` sor a céljármű saját kijáratát adja meg.
- A kijárati oldal `LEFT`, `RIGHT`, `TOP` vagy `BOTTOM`.
- Bal és jobb oldali kijáratnál sorszámot, felső és alsó kijáratnál oszlopszámot adunk meg.
- A fájlban a sorok és oszlopok számozása 1-től indul.
- Az üres sorokat és a `#` karakterrel kezdődő megjegyzéssorokat kihagyjuk.
- A kulcsszavakat és az irányokat a példában látható nagybetűs alakban használjuk.

A program a fájl formátuma mellett a pálya szabályosságát is ellenőrzi.
A mentés az adatokat őrzi meg, az eredeti megjegyzéseket és üres sorokat nem.

## Adatbázisos eredménytárolás

Az adatbáziskezelést a `ScoreRepository` végzi SQLite használatával.
A `PlayerScore` egy játékos nevét és győzelmeinek számát tartalmazza.

Az adatbázis helye:

```text
data/scores.db
```

A program szükség esetén létrehozza a mappát, az adatbázisfájlt
és az eredményeket tároló táblát.

A működés:

- Első győzelemkor a játékos egy győzelemmel bekerül az adatbázisba.
- Újabb győzelemkor a meglévő számláló eggyel nő.
- A gép győzelmei `Gép` néven kerülnek mentésre.
- A `scores` parancs győzelmek szerint csökkenő sorrendben mutatja a ranglistát.
- Azonos eredménynél név szerinti adatbázisos rendezés történik.
- Az adatok a program újraindítása után is megmaradnak.
- Kilépéskor és döntetlennél nem rögzítünk győzelmet.

A név elején és végén lévő szóközöket eltávolítjuk.
Az eltérő kis- és nagybetűs nevek jelenleg külön játékost jelentenek.

Ha az adatbázis induláskor nem nyitható meg, a program
hibaüzenettel leáll. Ha a győzelem mentése közben történik
adatbázishiba, a játék befejeződik, de jelzi a mentés sikertelenségét.

## Naplózás

A technikai eseményeket a Logback a következő fájlba írja:

```text
logs/rush-hour.log
```

Naplózott események:

- A játék indulása és befejezése.
- A kezdőpálya betöltése és az alapértelmezett pályára váltás.
- Játék közbeni sikeres játékállás-betöltés és játékállás-mentés.
- Sikeres győzelemmentés.
- Adatbázis-megnyitási, eredménymentési és ranglista-lekérdezési hibák.

A napló UTF-8 kódolású, napi archiválással és hét napnyi
archív előzmény megőrzésével.

A `logback-test.xml` külön tesztkonfiguráció:
az automatikus tesztek nem írnak a játék naplójába.

## Tesztelés és kódellenőrzés

A tesztek futtatása:

```shell
mvn clean test
```

Teljes build, lefedettségi jelentéssel és minimumellenőrzéssel:

```shell
mvn clean install
```

A JaCoCo-jelentés helye:

```text
target/site/jacoco/index.html
```

A Checkstyle a Maven `validate` szakaszában ellenőrzi a kódstílust.

A JaCoCo a `verify` szakaszban ellenőrzi, hogy a `rushhour.logic`
és `rushhour.io` csomagok osztályai, valamint a `rushhour.Game`
osztály külön-külön elérik-e a legalább 80%-os sorlefedettséget.

A `mvn clean test` nem futtatja le a `verify` szakaszt,
ezért önmagában nem ellenőrzi a lefedettségi minimumot.

A tesztek JUnit 5-öt és Mockitót használnak.
A fájlkezelési és adatbázisos tesztek ideiglenes mappákban,
valódi fájlokkal és SQLite-adatbázisokkal dolgoznak.

A legutóbbi teljes ellenőrzés eredménye:

- 163 sikeres teszteset.
- Nulla sikertelen teszt, nulla hiba és nulla kihagyott teszt.
- Teljesült lefedettségi követelmények.
- Sikeres `mvn clean install`.

## Technikai háttér

- Java 21 és Maven.
- JUnit 5 és Mockito a teszteléshez.
- SQLite JDBC az adatbázis eléréséhez.
- Logback a fájlos naplózáshoz.
- Maven JAR és Assembly plugin a futtatható csomaghoz.
- JaCoCo a lefedettség méréséhez és ellenőrzéséhez.
- Checkstyle a kódstílus ellenőrzéséhez.

## Fejlesztési napló

A naplóban szereplő tesztszámok és lefedettségi eredmények
az adott fejlesztési lépés akkori állapotát mutatják.

### 2026. november 23.

- Maven projektalap létrehozása Java 21 beállítással.
- `.gitignore` beállítása, első commit és feltöltés GitHubra.
- Kezdeti projektdokumentáció elkészítése.
- JUnit 5, Mockito és Logback függőségek hozzáadása.
- A Java-fordító és a tesztfuttató Maven-plugin beállítása.
- Ellenőrzés: `mvn clean test` – sikeres.
  Ekkor még nem volt játékkód és egységteszt.
- `Main` és `Game` osztályok létrehozása.
- JAR és Assembly plugin beállítása.
- Sikeres csomagolás és a JAR kézi indításának ellenőrzése.
- Checkstyle beállítása saját kódstílus-szabályokkal.
- Ellenőrzés: `mvn clean package` – sikeres, 0 Checkstyle-szabálysértés.
- JaCoCo lefedettségmérés és jelentéskészítés előkészítése.
- Sikeres `mvn clean install`.
- Lefedettségi eredmény és automatikus minimumellenőrzés ekkor még nem volt.

### 2026. november 24.

- `Orientation` enum létrehozása a vízszintes és függőleges irányhoz.
- `Position` record létrehozása nullától számozott koordinátákkal.
- `Vehicle` record létrehozása azonosítóval, iránnyal, hosszal és pozícióval.
- Alapellenőrzések: negatív koordináta, hibás azonosító,
  hiányzó irány vagy pozíció és nem pozitív hossz elutasítása.
- `Side` és `Exit` típusok létrehozása.
- `Board` adatmodell létrehozása módosíthatatlan jármű- és kijáratlistákkal.
- Az eddigi Java-kód rövid magyar kommenteket kapott.
- Sikeres fordítás és Checkstyle-ellenőrzés.
- `BoardValidator` létrehozása a járművek táblahatárainak ellenőrzésére.
- Hat JUnit-teszt a szabályos és hibás elhelyezésekhez.
- Ellenőrzés: 6 sikeres teszt.
- Az ismétlődő járműazonosítók és az átfedő járművek elutasítása.
- Négy új teszt az azonosítókhoz, az átfedésekhez és a téglalap alakú táblához.
- Ellenőrzés: 10 sikeres teszt.

### 2026. november 25.

- `ExitValidator` létrehozása a céljárművek és kijárataik ellenőrzésére.
- Mindkét céljárműhöz pontosan egy jármű és egy kijárat ellenőrzése.
- A kijárat indexének, valamint a jármű irányával és helyzetével
  való egyezésének vizsgálata.
- Tizenkét új teszt a kijárati szabályokhoz.
- Ellenőrzés: 22 sikeres teszt.
- A `BoardValidator` és az `ExitValidator` összekötése.
- A szabályos tesztpályák kiegészítése kijáratokkal.
- Új teszt a kijáratok nélküli pálya elutasítására.
- Ellenőrzés: 23 sikeres teszt.
- A `BoardValidator` és az `ExitValidator` sor-, utasítás-
  és elágazás-lefedettsége 100%.
- Osztályonként legalább 80% sorlefedettség előírása a `logic` csomagra.
- Sikeres `mvn clean install`, teljesült lefedettségi követelmény.
- Refaktorálás gyakorlása: a csomagnevek egyszerűsítése
  `rushhour`, `rushhour.model` és `rushhour.logic` nevekre.
- A Maven projektazonosító, a belépési pontok és a JaCoCo-szűrő frissítése.
- A 23 teszt és a futtatható JAR ellenőrzése az átalakítás után is sikeres.

### 2026. november 26.

- `Move` és `MoveService` létrehozása.
- Csúsztatás mindkét tengely mentén, pozitív és negatív távolsággal.
- A teljes bejárt terület ellenőrzése az akadályok átugrása ellen.
- 18 új teszteset, összesen 41 sikeres teszteset.
- `MoveService`: 100% sor- és utasításlefedettség,
  97% elágazás-lefedettség.
- Sikeres teljes build és teljesült lefedettségi követelmény.
- `ExitService` és `ExitResult` létrehozása.
- 17 új teszteset, összesen 58 sikeres teszteset.
- Az ekkor meglévő négy logikai osztály sor-, utasítás-
  és elágazás-lefedettsége 100%.
- `DefaultBoardFactory` létrehozása három teszttel.
- A tesztkészlet 61 tesztesetre bővült.
- `BoardRenderer` elkészítése.
- A kezdőpálya létrehozásának, ellenőrzésének és megjelenítésének bekötése.
- A JAR kézi indításával a táblakiírás ellenőrzése.
- Konzolos parancskezelés bekötése a `Game` osztályba.
- A mozgatás és kivezetés összekapcsolása a felhasználói bemenettel.
- Kézi próba: akadályozott lépés elutasítása, akadály elmozdítása,
  sikeres csúsztatás és A kivezetése.
- A győzelmi üzenet és a játék lezárásának ellenőrzése.

### 2026. november 27.

- `GameAction` interfész létrehozása a `Move` és `ExitAction` közös típusaként.
- `LegalActionService` létrehozása a szabályos műveletek összegyűjtésére.
- Tíz új teszt, összesen 71 teszteset.
- A műveletlisták, a beragadt pálya, az eredeti állapot megőrzése
  és az eredmény módosíthatatlanságának ellenőrzése.
- `RandomPlayer` elkészítése.
- Hét új teszt a gépi döntéshez, Mockito használatával.
- Ellenőrzés: 78 sikeres teszt és sikeres teljes build.
- Körváltás és automatikus gépi lépés bekötése.
- Közös eredménykiírás az emberi és gépi kivezetéshez.
- Kézi próba: a súgó, táblakiírás és hibás lépések nem váltanak kört;
  sikeres mozgatás után a gép egyszer lép.
- Négy automatikus teszt a konzolos körváltáshoz és a játék lezárásához.
- A tesztekben a gépi választást Mockito rögzíti,
  a műveleteket a valódi játéklogika hajtja végre.
- Ellenőrzés: 82 sikeres teszt, teljesült lefedettségi követelmény
  és sikeres `mvn clean install`.

### 2026. november 28.

- TXT-pályaformátum meghatározása és a `boards/default.txt` elkészítése.
- `BoardTextCodec` megírása a szöveg és a `Board` közötti átalakításhoz.
- A fájlbeli, egytől induló koordináták átváltása a modell indexeire.
- Huszonnégy új teszteset, összesen 106 sikeres teszteset.
- A szabályos és hibás leírások, valamint a mentés utáni visszaolvasás ellenőrzése.
- `BoardFileService` elkészítése.
- Tíz új fájlkezelési teszt ideiglenes mappával.
- Annak ellenőrzése, hogy hibás pálya mentése nem írja felül a meglévő fájlt.
- A JaCoCo minimumellenőrzésének kiterjesztése a `rushhour.io` csomagra.
- Ellenőrzés: 116 sikeres teszt és sikeres teljes build.
- Kezdőpálya betöltésének bekötése a `Game` osztályba.
- Sikertelen induláskori betöltésnél beégetett pálya használata.
- A körváltási tesztek függetlenítése a külső kezdőfájltól.
- Kézi indulási próba érvényes, hiányzó és hibás pályafájllal.
- A `save` és `load` parancsok bekötése.
- Négy új konzolos fájlkezelési teszt.
- Ellenőrzés: 120 sikeres teszt és sikeres teljes build.
- Kézi próba: mentés, emberi és gépi lépés,
  majd az elmentett pálya visszatöltése körváltás nélkül.
- SQLite JDBC-függőség hozzáadása.
- `PlayerScore` és `ScoreRepository` elkészítése.
- Tizenhárom adatbázisos teszt.
- Az ismételt győzelmek, a ranglista sorrendje és az adatok
  újranyitás utáni megőrzésének ellenőrzése.
- Ellenőrzés: 133 sikeres teszt és sikeres teljes build.
- Játékosnév bekérése és név szerinti győzelmi üzenet.
- Négy új teszt az üres és foglalt névre, a szélső szóközök
  eltávolítására és a név megadása előtt lezárt bemenetre.
- Ellenőrzés: 137 sikeres teszt, teljesült lefedettségi követelmény
  és sikeres `mvn clean install`.

### 2026. november 29.

- A README áttekintése és aktualizálása.
- A névbekérés és a 137 tesztes állapot dokumentálása.
- A használható parancsok és a TXT-pályaformátum részletes leírása.
- Az elkészült funkciók és a hátralévő feladatok szétválasztása.
- A győzelmek automatikus SQLite-mentésének bekötése.
- A valódi játék és a tesztek adatbázisának elkülönítése.
- A `data` mappa kizárása a verziókezelésből.
- A `scores` parancs és a konzolos ranglista elkészítése.
- Hat új teszt a győzelmek mentéséhez, a kilépéshez
  és a ranglista megjelenítéséhez.
- Ellenőrzés: 143 sikeres teszt és sikeres `mvn clean install`.
- Kézi próba: saját győzelmem mentése, majd megjelenítése
  a ranglistában a program újraindítása után.
- Logback-konfiguráció és külön tesztkonfiguráció létrehozása.
- A `logs` mappa kizárása a verziókezelésből.
- Játékindítás, befejezés, pályabetöltés, pályamentés,
  győzelemmentés és adatbázishibák naplózása.
- Ellenőrzés: 143 sikeres teszt és sikeres `mvn clean install`.
- Kézi próba: a JAR futtatása után a naplófájlban megjelent
  az indulás, a pályabetöltés és a befejezés.
- A projekt összevetése a kötelező követelményekkel.
- A sikeres győzelemmentés naplóüzenetének áthelyezése
  az adatbázis-művelet befejezése utánra.
- Három új teszt az üres parancsokra, a hibás azonosítókra
  és távolságokra, valamint a játék közben lezárt bemenetre.
- A 80%-os sorlefedettségi ellenőrzés kiterjesztése a `Game` osztályra.
- Ellenőrzés: 146 sikeres teszt, a `Game` sorlefedettsége 83,1%,
  teljesült lefedettségi követelmények és sikeres `mvn clean install`.
- Az opcionális XML-mentés nem része a megvalósításnak.

### 2026. november 30.

- A végső projektellenőrzés lezárása és a README frissítése.
- A futtatható JAR ellenőrzése: indulás, hibás lépés elutasítása,
  pályamentés és betöltés szóközt tartalmazó fájlnévvel.
- A győzelem mentésének és a ranglista újraindítás utáni
  megőrzésének ellenőrzése.
- Hiányzó és hibás kezdőpályánál az alapértelmezett pálya
  használatának ellenőrzése.

### 2026. december 2.

- A járművek minimális hosszának módosítása két mezőre.
- Két új teszt az egymezős jármű elutasítására és a kétmezős elfogadására.
- Ellenőrzés: 148 sikeres teszteset és sikeres mvn clean install.
- A játékmentés kiegészítése játékosnévvel és a következő körrel.
- `GameState` és `Turn` adatmodellek, valamint `GameStateFileService` létrehozása.
- Tizenkét új fájlkezelési teszt; összesen 160 sikeres teszteset.
- A konzolos mentés és betöltés összekötése az új játékállással.
- A korábbi pályafájlok betölthetőségének megőrzése.
- Három új konzolos teszt a név és kör visszaállítására,
  az azonnali gépi lépésre és a visszaállított játékos győzelmének rögzítésére.
- Ellenőrzés: 163 sikeres teszt, teljesült lefedettségi követelmények
  és sikeres `mvn clean install`.
- Kézi próba: újraindítás után a mentett pálya, játékosnév és kör visszaállt.
