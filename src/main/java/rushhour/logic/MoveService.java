package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.List;
import java.util.Objects;

// Ellenőrzi és végrehajtja a táblán belüli csúsztatást.
// Az eredeti tábla megmarad, a lépés eredménye egy új Board.
public class MoveService {

    private final BoardValidator boardValidator = new BoardValidator();

    public Board move(Board board, Move move) {
        Objects.requireNonNull(move, "A lépés megadása kötelező.");
        boardValidator.validate(board);

        // Megkeressük a mozgatandó járművet az azonosítója alapján.
        Vehicle vehicle = board.vehicles().stream()
                .filter(candidate -> candidate.id() == move.vehicleId())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Nincs ilyen jármű a táblán: " + move.vehicleId()));

        Position target = calculateTarget(board, vehicle, move.distance());
        validatePath(board, vehicle, target);

        // Csak a kiválasztott jármű kap új pozíciót.
        Vehicle movedVehicle = new Vehicle(
                vehicle.id(), vehicle.orientation(), vehicle.length(), target);

        List<Vehicle> vehicles = board.vehicles().stream()
                .map(candidate -> candidate.id() == vehicle.id()
                        ? movedVehicle : candidate)
                .toList();

        return new Board(board.rows(), board.columns(), vehicles, board.exits());
    }

    // Kiszámítjuk a célpozíciót, és ellenőrizzük a teljes jármű táblahatárait.
    private Position calculateTarget(Board board, Vehicle vehicle, int distance) {
        boolean horizontal = vehicle.orientation() == Orientation.HORIZONTAL;

        // A long típus megakadályozza a túlcsordulást nagyon nagy távolságnál.
        long row = vehicle.position().row();
        long column = vehicle.position().column();

        if (horizontal) {
            column += distance;
        } else {
            row += distance;
        }

        int height = horizontal ? 1 : vehicle.length();
        int width = horizontal ? vehicle.length() : 1;

        if (row < 0 || column < 0
                || row + height > board.rows()
                || column + width > board.columns()) {
            throw new IllegalArgumentException(
                    "A lépés kivinné a járművet a tábláról.");
        }

        // A határellenőrzés után a koordináták biztonságosan int-re alakíthatók.
        return new Position((int) row, (int) column);
    }

    // A teljes bejárt területet vizsgáljuk, így másik járművet sem ugorhatunk át.
    private void validatePath(Board board, Vehicle vehicle, Position target) {
        boolean horizontal = vehicle.orientation() == Orientation.HORIZONTAL;

        int firstRow = Math.min(vehicle.position().row(), target.row());
        int firstColumn = Math.min(vehicle.position().column(), target.column());

        int lastRow = Math.max(vehicle.position().row(), target.row())
                + (horizontal ? 1 : vehicle.length()) - 1;
        int lastColumn = Math.max(vehicle.position().column(), target.column())
                + (horizontal ? vehicle.length() : 1) - 1;

        for (Vehicle other : board.vehicles()) {
            // A mozgó jármű saját eredeti helye nem jelent akadályt.
            if (other.id() == vehicle.id()) {
                continue;
            }

            boolean otherHorizontal = other.orientation() == Orientation.HORIZONTAL;

            int otherLastRow = other.position().row()
                    + (otherHorizontal ? 1 : other.length()) - 1;
            int otherLastColumn = other.position().column()
                    + (otherHorizontal ? other.length() : 1) - 1;

            // Ütközés van, ha a sor- és oszloptartományok egyaránt átfedik egymást.
            boolean rowsOverlap = firstRow <= otherLastRow
                    && other.position().row() <= lastRow;
            boolean columnsOverlap = firstColumn <= otherLastColumn
                    && other.position().column() <= lastColumn;

            if (rowsOverlap && columnsOverlap) {
                throw new IllegalArgumentException(
                        "A jármű útját akadályozza: " + other.id());
            }
        }
    }
}