# Rush Hour – Java

Java 21 és Maven használatával készülő, kétszemélyes,
parancssoros Rush Hour NxM játék.

A projekt egy egyetemi beadandó részeként, lépésenként készül.

## Jelenlegi állapot

Elkészült:
- Java 21 Maven projektalap.
- Git-verziókezelés és GitHub-tároló.
- Az IDE-beállításokat és buildkimenetet kizáró .gitignore.
- Main belépési pont és Game.start() indítás.
- Futtatható JAR készítése a szükséges könyvtárakkal együtt.
- Automatikus kódstílus-ellenőrzés Checkstyle használatával.
- JaCoCo lefedettségmérés és jelentéskészítés.
- A logic csomag osztályaira külön-külön legalább 80% sorlefedettség
  automatikus ellenőrzése a Maven verify szakaszában.
- Pozíciók és járművek modellezése: Position, Orientation és Vehicle.
- A tábla és kijáratok modellezése: Board, Side és Exit.
- A járművek táblahatárainak, azonosítóinak és átfedéseinek ellenőrzése.
- A céljárművek és kijárataik ellenőrzése külön ExitValidator osztályban.
- A BoardValidator és az ExitValidator összekötése.
- 133 teszteset a pályaellenőrzéshez, mozgatáshoz, kivezetéshez
    és a kezdőpályához.
- Rövid magyar magyarázó kommentek a Java-kódban.
- Move adatmodell a jármű azonosítójának és elmozdulásának tárolására.
- Táblán belüli csúsztatás MoveService használatával:
  táblahatár-ellenőrzés, akadályok és átugrás kizárása.
- Új táblaállapot létrehozása az eredeti állapot módosítása nélkül.
- A céljárművek kivezetése a saját kijáratukon ExitService használatával.
- A végső tábla és a nyertes céljármű azonosítójának tárolása ExitResult típusban.
- Beégetett 6×12-es kezdőpálya DefaultBoardFactory használatával.
- Konzolos táblakiírás BoardRenderer használatával,
  sor- és oszlopjelölésekkel, valamint a kijáratok felsorolásával.
- A kezdőpálya létrehozása, ellenőrzése és megjelenítése a Game.start() metódusban.
- Konzolos parancskezelés: mozgatás, kivezetés, táblakiírás, súgó és kilépés.
- Hibás lépés esetén hibaüzenet és az aktuális állapot megőrzése.
- Sikeres kivezetéskor a győztes megjelenítése és a játék lezárása.
- GameAction közös művelettípus a csúsztatáshoz és a kivezetéshez.
- ExitAction a kivezetési szándék tárolására.
- LegalActionService a szabályos műveletek járművenkénti összegyűjtésére.
- A mozdíthatatlan járművek kihagyása és a beragadt pálya felismerése.
- Véletlenszerű gépi döntés külön RandomPlayer osztályban:
  először járművet, majd annak szabályos műveletei közül választ.
- A gépi döntés ellenőrzése Mockito használatával.
- Szöveges pályaformátum és mintapálya a boards/default.txt fájlban.
- Pályaleírás átalakítása Board objektummá és vissza a BoardTextCodec segítségével.
- A szöveges formátum és a betöltött pálya szabályosságának ellenőrzése.
- SQLite-adatbáziskezelés a játékosok győzelmeinek tárolásához.
- PlayerScore adatmodell és ScoreRepository adatbáziskezelő.
- Győzelmek számának növelése és ranglista lekérdezése.
- Tizenhárom adatbázisos teszt ideiglenes SQLite-fájlokkal.


A program induláskor létrehozza, ellenőrzi és megjeleníti a kezdőpályát.
A járművek konzolos parancsokkal mozgathatók, a céljárművek
a saját kijáratukon kivezethetők. Sikeres kivezetéskor a program
kiírja a győztest és befejezi a játékot.

Az ember és a gép felváltva következik, az ember kezd.
Sikeres emberi mozgatás után a gép automatikusan választ
és végrehajt egy szabályos műveletet.
Hibás parancs, tiltott lépés, súgókérés és táblakiírás
után az ember köre folytatódik.

A szöveges pályaleírás feldolgozása, valamint a pályák UTF-8
szövegfájlból történő betöltése és fájlba mentése elkészült.
Induláskor a program a boards/default.txt fájlból tölti be a pályát.
Hiányzó, olvashatatlan vagy hibás fájl esetén hibaüzenetet ír ki,
majd a beégetett alapértelmezett pályával indul.

Játék közben a save és load parancsokkal menthető és betölthető
a pálya. Ezek nem számítanak lépésnek; utánuk az ember következik.
Sikertelen betöltés esetén az aktuális pálya változatlan marad.
A mentés a pálya adatait tárolja, nem a teljes játékállapotot.

Az adatbázisos eredménytárolás és a ranglista lekérdezése elkészült.
A játékosnév bekérése, a győzelmek automatikus mentése és
a ranglista konzolos megjelenítése még nincs bekötve a játékba.

## Fordítás és indítás

Java 21 és Maven szükséges. A projekt mappájában:

```shell
mvn clean package
java -jar target/rush-hour-java-1.0-SNAPSHOT-jar-with-dependencies.jar
```

IntelliJ-ben a Main osztály futtatásával is elindítható.

A Main létrehozza a Game objektumot és meghívja annak start() metódusát.
A játékmenetet a Game osztály vezérli.

### Pálya mentése és betöltése

Az alábbi parancsokat a futó játék `Parancs>` sorában adjuk meg:

- `save boards/mentes.txt`: az aktuális pálya mentése.
- `load boards/mentes.txt`: pálya betöltése.

A célmappának léteznie kell. A mentés a meglévő fájlt felülírja.
A szóközt tartalmazó útvonalakat idézőjelek nélkül adjuk meg.



## Tervezett működés

- Tetszőleges pozitív N × M méretű játéktábla.
- Emberi játékos és véletlen lépéseket választó gépi ellenfél.
- Rögzített irányú járművek csúsztatása, ütközésvizsgálattal.
- Két céljármű és saját kijáratok.
- Pályák betöltése és mentése szövegfájlba.
- Hiányzó vagy hibás kezdőpályafájl esetén alapértelmezett pálya.
- Győzelmek tárolása adatbázisban és ranglista megjelenítése.
- Opcionálisan teljes játékállás mentése és visszatöltése XML-ben.

## Technikai követelmények

- Java 21 és Maven.
- JUnit 5 és Mockito a teszteléshez.
- Logback a naplózáshoz.
- Maven JAR és Assembly plugin a futtatható csomag elkészítéséhez.
- JaCoCo: legalább 80% lefedettség az üzleti logikát tartalmazó osztályokra.
- Checkstyle a kódstílus ellenőrzéséhez.
- A végleges projekt hibamentesen épüljön a mvn clean install paranccsal.

A felsorolt könyvtárak és ellenőrzések beállítása még folyamatban van.

## Fejlesztési napló

### 2026. november 23.
- Maven projektalap létrehozása Java 21 beállítással.
- .gitignore beállítása.
- Első commit és feltöltés GitHubra.
- Kezdeti projektdokumentáció elkészítése.
- JUnit 5, Mockito és Logback függőségek hozzáadása.
- A Java-fordító és a tesztfuttató Maven-plugin beállítása.
- A Maven-beállítások ellenőrzése: mvn clean test – sikeres.
  Játékkód és egységtesztek még nincsenek.
- Main és Game osztályok létrehozása.
- JAR és Assembly plugin beállítása.
- Sikeres csomagolás és a JAR kézi indításának ellenőrzése.
- Checkstyle beállítása saját kódstílus-szabályokkal.
- A kódellenőrzés a Maven build részeként automatikusan lefut.
- Ellenőrzés: mvn clean package – sikeres, 0 Checkstyle-szabálysértés.
- JaCoCo lefedettségmérés és jelentéskészítés előkészítése.
- A teljes mvn clean install parancs sikeresen lefutott.
- Lefedettségi eredmény még nincs; a tesztek és a 80%-os
  minimum ellenőrzése a játéklogika fejlesztésével készülnek el.

### 2026. november 24.

- Orientation enum létrehozása a vízszintes és függőleges irányhoz.
- Position record létrehozása nullától számozott koordinátákkal.
- Vehicle record létrehozása azonosítóval, iránnyal, hosszal és pozícióval.
- Alapellenőrzések: negatív koordináta, hibás azonosító,
  hiányzó irány vagy pozíció és nem pozitív hossz elutasítása.
- Ellenőrzés: mvn clean test – sikeres fordítás, 0 Checkstyle-hiba.
  A táblahatárok ellenőrzéséhez már hat egységteszt készült.
- Side és Exit típusok létrehozása a céljárművek kijárataihoz.
- Board adatmodell létrehozása módosíthatatlan jármű- és kijáratlistákkal.
- Az eddigi Java-kód rövid kommenteket kapott.
- Ellenőrzés: mvn clean test – sikeres fordítás és Checkstyle-ellenőrzés.
- BoardValidator létrehozása a járművek táblahatárainak ellenőrzésére.
- Hat JUnit-teszt a szabályos és hibás elhelyezések ellenőrzésére.
- Ellenőrzés: mvn clean test – 6 sikeres teszt, 0 hiba.
- A pályaellenőrzés bővítése az ismétlődő járműazonosítók
    és az átfedő járművek elutasításával.
- Négy új teszt: ismétlődő azonosító, kereszteződő és párhuzamosan
  átfedő járművek, valamint szabályos elhelyezés téglalap alakú táblán.
- Ellenőrzés: mvn clean test – 10 sikeres teszt, 0 hiba.

### 2026. november 25.
- ExitValidator létrehozása a céljárművek és kijárataik ellenőrzésére.
- Mindkét céljárműhöz pontosan egy jármű és egy kijárat szükséges.
- A kijárat indexének, valamint a jármű irányával és helyzetével
  való egyezésének ellenőrzése.
- Tizenkét új tesztmetódus a kijárati szabályokhoz.
- Ellenőrzés: mvn clean test – összesen 22 sikeres teszt, 0 hiba.
- A BoardValidator és az ExitValidator összekötése.
- A szabályos tesztpályák kiegészítése kijáratokkal.
- Új teszt annak ellenőrzésére, hogy a BoardValidator
  elutasítja a kijáratok nélküli pályát.
- Ellenőrzés: mvn clean test – 23 sikeres teszt, 0 hiba.
- Az első JaCoCo-jelentés ellenőrzése: a BoardValidator és
  az ExitValidator sor-, utasítás- és elágazás-lefedettsége 100%.
- Osztályonként legalább 80% sorlefedettség előírása a logic csomagra.
- Ellenőrzés: mvn clean install – 23 sikeres teszt,
  teljesült lefedettségi követelmény és sikeres build.
- Refaktorálás gyakorlása: a csomagnevek egyszerűsítése
    rushhour, rushhour.model és rushhour.logic nevekre.
- A Maven projektazonosító, a belépési pontok és a JaCoCo-szűrő frissítése.
- Ellenőrzés: 23 sikeres teszt, teljesült lefedettségi követelmény
  és sikeres mvn clean install.
- A futtatható JAR indítása sikeres; a program működése változatlan.

### 2026. november 26.

- Move és MoveService létrehozása rövid magyar kommentekkel.
- Csúsztatás mindkét tengely mentén, pozitív és negatív távolsággal.
- A teljes bejárt terület ellenőrzése az akadályok átugrása ellen.
- 18 új teszteset a mozgatáshoz, összesen 41 sikeres teszteset.
- MoveService lefedettség: 100% sor- és utasításlefedettség,
  97% elágazás-lefedettség.
- Ellenőrzés: mvn clean install – sikeres build és teljesült
  lefedettségi követelmény.
- ExitService és ExitResult létrehozása a kivezetéshez és a győzelem eredményéhez.
- 17 új teszteset, összesen 58 sikeres teszteset.
- A logic csomag mind a négy osztályának sor-, utasítás-
  és elágazás-lefedettsége 100%.
- DefaultBoardFactory létrehozása három teszttel.
- BoardRenderer elkészítése a tábla és a kijáratok megjelenítéséhez.
- A kezdőpálya létrehozásának, ellenőrzésének és kirajzolásának
  bekötése a Game.start() metódusba.
- A JAR kézi indításával a kezdőpálya megjelenítésének ellenőrzése.
- Konzolos parancskezelés bekötése a Game osztályba.
- A mozgatás és kivezetés összekapcsolása a felhasználói bemenettel.
- Kézi próba: akadályozott lépés elutasítása, akadály elmozdítása,
  sikeres csúsztatás és az A céljármű kivezetése.
- A győzelmi üzenet és a játék lezárásának ellenőrzése.

### 2026. november 27.
- GameAction interfész létrehozása; a Move és az ExitAction
  egységesen kezelhető játékműveletként.
- LegalActionService létrehozása a szabályos csúsztatások
  és kivezetések összegyűjtésére.
- Tíz új teszt a műveletlistákhoz, a beragadt pályához,
  az eredeti állapot megőrzéséhez és az eredmény módosíthatatlanságához.
- Ellenőrzés: mvn clean install – sikeres build.
- A RandomPlayer elkészítése a szabályos műveletek közötti választáshoz.
- Hét új teszt a gépi döntés ellenőrzésére, Mockito használatával.
- Ellenőrzés: mvn clean install – 78 sikeres teszt,
  teljesült lefedettségi követelmény és sikeres build.
- A körváltás és az automatikus gépi lépés bekötése a konzolos játékba.
- Közös eredménykiírás az ember és a gép által kezdeményezett kivezetéshez.
- Ellenőrzés: mvn clean install – 78 sikeres teszt,
  teljesült lefedettségi követelmény és sikeres build.
- Kézi próba: a súgó, táblakiírás és hibás lépések nem váltanak kört;
  sikeres emberi mozgatás után a gép egyszer lép, majd az ember következik.
- Négy automatikus teszt a konzolos körváltáshoz és a játék lezárásához.
- Ellenőrzés, hogy hibás parancs után nincs gépi lépés,
  sikeres mozgatás után pedig pontosan egyszer következik a gép.
- Az emberi és gépi kivezetés utáni befejezés ellenőrzése.
- A tesztekben a gépi választást Mockito rögzíti,
  a műveleteket a valódi játéklogika hajtja végre.
- Ellenőrzés: mvn clean install – 82 sikeres teszt,
  teljesült lefedettségi követelmény és sikeres build.

### 2026. november 28.

- A TXT-pályaformátum meghatározása és a default.txt mintapálya elkészítése.
- A BoardTextCodec megírása a szöveg és a Board közötti átalakításhoz.
- A fájlbeli, egytől induló koordináták átváltása a modell indexeire.
- Huszonnégy új teszteset a szabályos és hibás leírásokra,
  valamint a mentés utáni visszaolvasás ellenőrzésére.
- Sikeres mvn clean install.
- A BoardFileService elkészítése pályafájlok betöltéséhez és mentéséhez.
- Tíz új fájlkezelési teszt ideiglenes mappával.
- A hibás pálya mentése nem írja felül a meglévő fájlt.
- A JaCoCo 80%-os sorlefedettségi követelményének kiterjesztése
  a rushhour.io csomag osztályaira.
- Sikeres mvn clean install.
- A kezdőpálya fájlból történő betöltésének bekötése a Game osztályba.
- Alapértelmezett pálya használata sikertelen betöltés esetén.
- A körváltási tesztek függetlenítése a külső kezdőfájltól.
- Ellenőrzés: 116 sikeres teszt és sikeres mvn clean install.
- Kézi indulási próba érvényes, hiányzó és hibás pályafájllal.
- A save és load parancsok bekötése a konzolos játékba.
- Négy új teszt a mentéshez, betöltéshez és a fájlhibák kezeléséhez.
- Ellenőrzés: 120 sikeres teszt és sikeres mvn clean install.
- Kézi próba: mentés, emberi és gépi lépés, majd az elmentett
  pálya visszatöltése körváltás nélkül.
- Az SQLite JDBC-függőség hozzáadása.
- A PlayerScore és ScoreRepository elkészítése.
- Az ismételt győzelmek, a ranglista sorrendje és az adatok
  újranyitás utáni megőrzésének tesztelése.
- Ellenőrzés: 133 sikeres teszt, teljesült lefedettségi
  követelmény és sikeres mvn clean install.