package hu.sanya.rushhour.model;

import java.util.Objects;

public record Exit(char vehicleId, Side side, int index) {

    // Egy céljármű saját kijárata.
    // Az index bal/jobb oldalon sorszám, fent/lent oszlopszám, nullától számozva.
    public Exit {
        // Csak a két céljármű hagyhatja el a táblát.
        if (vehicleId != 'A' && vehicleId != 'B') {
            throw new IllegalArgumentException(
                    "Kijárat csak az A vagy B céljárműhöz tartozhat.");
        }

        Objects.requireNonNull(side, "A kijárat oldalának megadása kötelező.");

        if (index < 0) {
            throw new IllegalArgumentException(
                    "A kijárat indexe nem lehet negatív.");
        }
    }
}