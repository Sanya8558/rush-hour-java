# Rush Hour – Java

Java 21 és Maven használatával készülő, kétszemélyes,
parancssoros Rush Hour NxM játék.

A projekt egy egyetemi beadandó részeként, lépésenként készül.

## Jelenlegi állapot

Elkészült:
- Java 21 Maven projektalap.
- Git-verziókezelés és GitHub-tároló.
- Az IDE-beállításokat és buildkimenetet kizáró .gitignore.

A játékfunkciók még fejlesztés alatt állnak.
A projekt jelenleg nem tartalmaz futtatható játékot.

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
- - JUnit 5, Mockito és Logback függőségek hozzáadása.
- A Java-fordító és a tesztfuttató Maven-plugin beállítása.
- A Maven-beállítások ellenőrzése: mvn clean test – sikeres.
  Játékkód és egységtesztek még nincsenek.