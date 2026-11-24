package hu.sanya.rushhour.model;

import java.util.List;
import java.util.Objects;

// A tábla méretét, járműveit és kijáratait összefogó megváltoztathatatlan adatmodell.
public record Board(
        int rows,
        int columns,
        List<Vehicle> vehicles,
        List<Exit> exits) {

    public Board {
        if (rows < 1 || columns < 1) {
            throw new IllegalArgumentException(
                    "A tábla sorainak és oszlopainak száma pozitív legyen.");
        }

        Objects.requireNonNull(vehicles, "A járműlista megadása kötelező.");
        Objects.requireNonNull(exits, "A kijáratlista megadása kötelező.");

        // A másolatok megakadályozzák a tárolt listák kívülről történő módosítását.
        vehicles = List.copyOf(vehicles);
        exits = List.copyOf(exits);
    }
}