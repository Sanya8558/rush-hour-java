package hu.sanya.rushhour.logic;

import hu.sanya.rushhour.model.Board;
import hu.sanya.rushhour.model.Orientation;
import hu.sanya.rushhour.model.Position;
import hu.sanya.rushhour.model.Vehicle;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

// A járművek elhelyezését ellenőrzi, majd meghívja a kijáratellenőrzőt.
public class BoardValidator {

    // A kijáratok szabályait külön ellenőrző objektum kezeli.
    private final ExitValidator exitValidator = new ExitValidator();

    public void validate(Board board) {
        Objects.requireNonNull(board, "A tábla megadása kötelező.");

        // Megjegyezzük a már látott azonosítókat és foglalt mezőket.
        Set<Character> identifiers = new HashSet<>();
        Set<Position> occupied = new HashSet<>();

        for (Vehicle vehicle : board.vehicles()) {
            validateBounds(board, vehicle);

            if (!identifiers.add(vehicle.id())) {
                throw new IllegalArgumentException(
                        "Ismétlődő járműazonosító: " + vehicle.id());
            }

            validateOccupiedCells(vehicle, occupied);
        }

        // A járművek elhelyezése után ellenőrizzük a céljárműveket és kijárataikat.
        exitValidator.validate(board);
    }

    // A jármű minden mezőjének a táblán belül kell lennie.
    private void validateBounds(Board board, Vehicle vehicle) {
        int row = vehicle.position().row();
        int column = vehicle.position().column();

        // Először a jármű kezdőmezőjét ellenőrizzük.
        if (row >= board.rows() || column >= board.columns()) {
            throw new IllegalArgumentException(
                    "A jármű kezdőmezője a táblán kívül van: " + vehicle.id());
        }

        // Kiszámítjuk a jármű tengelye mentén rendelkezésre álló helyet.
        int available;
        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            available = board.columns() - column;
        } else {
            available = board.rows() - row;
        }

        if (vehicle.length() > available) {
            throw new IllegalArgumentException(
                    "A jármű túlnyúlik a tábla szélén: " + vehicle.id());
        }
    }

    // Végigjárjuk a jármű mezőit, és elutasítjuk a már foglalt mezőt.
    private void validateOccupiedCells(Vehicle vehicle, Set<Position> occupied) {
        for (int offset = 0; offset < vehicle.length(); offset++) {
            int row = vehicle.position().row();
            int column = vehicle.position().column();

            // Az irány határozza meg, melyik koordinátát növeljük.
            if (vehicle.orientation() == Orientation.HORIZONTAL) {
                column += offset;
            } else {
                row += offset;
            }

            Position cell = new Position(row, column);

            if (!occupied.add(cell)) {
                throw new IllegalArgumentException(
                        "A járművek átfedik egymást ezen a mezőn: " + cell);
            }
        }
    }
}