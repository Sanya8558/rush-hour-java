package hu.sanya.rushhour.logic;

import hu.sanya.rushhour.model.Board;
import hu.sanya.rushhour.model.Exit;
import hu.sanya.rushhour.model.Orientation;
import hu.sanya.rushhour.model.Side;
import hu.sanya.rushhour.model.Vehicle;

import java.util.List;
import java.util.Objects;

// Ellenőrzi a két céljármű jelenlétét és a hozzájuk tartozó kijáratokat.
public class ExitValidator {

    public void validate(Board board) {
        Objects.requireNonNull(board, "A tábla megadása kötelező.");

        validateHero(board, 'A');
        validateHero(board, 'B');
    }

    // Mindkét céljárműből és a saját kijáratából pontosan egy szükséges.
    private void validateHero(Board board, char heroId) {
        List<Vehicle> heroes = board.vehicles().stream()
                .filter(vehicle -> vehicle.id() == heroId)
                .toList();

        if (heroes.size() != 1) {
            throw new IllegalArgumentException(
                    "Pontosan egy céljármű szükséges ezzel az azonosítóval: " + heroId);
        }

        List<Exit> exits = board.exits().stream()
                .filter(exit -> exit.vehicleId() == heroId)
                .toList();

        if (exits.size() != 1) {
            throw new IllegalArgumentException(
                    "A céljárműhöz pontosan egy kijárat szükséges: " + heroId);
        }

        validateAlignment(board, heroes.get(0), exits.get(0));
    }

    // A kijárat helye és a jármű tengelye illeszkedjen egymáshoz.
    private void validateAlignment(Board board, Vehicle hero, Exit exit) {
        boolean horizontalExit = exit.side() == Side.LEFT
                || exit.side() == Side.RIGHT;

        // Bal és jobb oldalon a sorok, fent és lent az oszlopok száma a határ.
        int limit = horizontalExit ? board.rows() : board.columns();

        if (exit.index() >= limit) {
            throw new IllegalArgumentException(
                    "A kijárat indexe kívül esik a tábla méretén: " + hero.id());
        }

        Orientation requiredOrientation = horizontalExit
                ? Orientation.HORIZONTAL : Orientation.VERTICAL;

        if (hero.orientation() != requiredOrientation) {
            throw new IllegalArgumentException(
                    "A céljármű iránya nem illeszkedik a kijárathoz: " + hero.id());
        }

        // Vízszintes járműnél a sor, függőlegesnél az oszlop egyezzen.
        int vehicleIndex = horizontalExit
                ? hero.position().row() : hero.position().column();

        if (vehicleIndex != exit.index()) {
            throw new IllegalArgumentException(
                    "A céljármű nem a saját kijáratának vonalában áll: " + hero.id());
        }
    }
}