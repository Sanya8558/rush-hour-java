package hu.sanya.rushhour.model;

import java.util.Objects;

public record Vehicle(
        char id,
        Orientation orientation,
        int length,
        Position position) {

    public Vehicle {
        if (id < 'A' || id > 'Z') {
            throw new IllegalArgumentException(
                    "A jármű azonosítója A és Z közötti nagybetű legyen.");
        }

        Objects.requireNonNull(orientation, "Az irány megadása kötelező.");
        Objects.requireNonNull(position, "A pozíció megadása kötelező.");

        if (length < 1) {
            throw new IllegalArgumentException(
                    "A jármű hossza pozitív egész szám legyen.");
        }
    }
}