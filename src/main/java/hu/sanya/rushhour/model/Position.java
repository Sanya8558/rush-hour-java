package hu.sanya.rushhour.model;

// Megváltoztathatatlan táblapozíció; a sor és az oszlop számozása nullától indul.
public record Position(int row, int column) {

    public Position {
        // A tábla felső mérethatárait majd a táblát is ismerő logika ellenőrzi.
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException(
                    "A sor és az oszlop nem lehet negatív.");
        }
    }
}