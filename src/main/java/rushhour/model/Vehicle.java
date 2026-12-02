package rushhour.model;

import java.util.Objects;

// A jármű adatai; a position a bal felső mezőjét jelöli.
// Mozgatáskor új példány készül az új pozícióval.
public record Vehicle(
        char id,
        Orientation orientation,
        int length,
        Position position) {

    public Vehicle {
        // Az egyedi azonosítókat a táblán belül később külön ellenőrizzük.
        if (id < 'A' || id > 'Z') {
            throw new IllegalArgumentException(
                    "A jármű azonosítója A és Z közötti nagybetű legyen.");
        }

        Objects.requireNonNull(orientation, "Az irány megadása kötelező.");
        Objects.requireNonNull(position, "A pozíció megadása kötelező.");

        // A járműnek legalább két mezőt kell elfoglalnia.
        if (length < 2) {
            throw new IllegalArgumentException(
                    "A jármű hossza legalább két mező legyen.");
        }
    }
}