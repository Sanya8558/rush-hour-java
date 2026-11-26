package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Side;
import rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A csúsztatást, az akadályokat és az eredeti állapot megőrzését vizsgáljuk.
class MoveServiceTest {

    private final MoveService service = new MoveService();

    @ParameterizedTest
    @CsvSource({"A, 2, 1, 4", "A, -2, 1, 0", "C, 3, 4, 7", "C, -1, 0, 7"})
    void movesVehicleAndPreservesOriginal(
            char id, int distance, int expectedRow, int expectedColumn) {
        Board original = boardWith();
        List<Vehicle> originalVehicles = List.copyOf(original.vehicles());

        Board result = service.move(original, new Move(id, distance));

        // Az eredmény új tábla, a kiinduló járműlista változatlan marad.
        assertNotSame(original, result);
        assertEquals(originalVehicles, original.vehicles());
        assertEquals(original.rows(), result.rows());
        assertEquals(original.columns(), result.columns());
        assertEquals(original.exits(), result.exits());
        assertEquals(original.vehicles().size(), result.vehicles().size());

        for (int index = 0; index < original.vehicles().size(); index++) {
            Vehicle before = original.vehicles().get(index);
            Vehicle after = result.vehicles().get(index);

            if (before.id() == id) {
                // Csak a pozíció változhat; az azonosító, irány és hossz nem.
                assertEquals(new Position(expectedRow, expectedColumn), after.position());
                assertEquals(before.id(), after.id());
                assertEquals(before.orientation(), after.orientation());
                assertEquals(before.length(), after.length());
            } else {
                assertEquals(before, after);
            }
        }

        assertDoesNotThrow(() -> new BoardValidator().validate(result));
    }

    @ParameterizedTest
    @CsvSource({"A, 5", "A, -3", "C, 4", "C, -2"})
    void rejectsLeavingBoard(char id, int distance) {
        // A négy eset a jobb, bal, alsó és felső táblahatárt vizsgálja.
        Board board = boardWith();

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move(id, distance)));
    }

    @ParameterizedTest
    @ValueSource(ints = {Integer.MAX_VALUE, Integer.MIN_VALUE})
    void rejectsExtremeDistance(int distance) {
        // A nagyon nagy távolság sem okozhat hibás koordinátát túlcsordulás miatt.
        Board board = boardWith();

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('A', distance)));
    }

    @Test
    void rejectsJumpingOverHorizontalObstacle() {
        // A célhely üres, de a 4-es oszlopban álló D elzárja az utat.
        Board board = boardWith(
                new Vehicle('D', Orientation.VERTICAL, 3, new Position(0, 4)));

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('A', 3)));
    }

    @Test
    void rejectsMovingLeftIntoObstacle() {
        Board board = boardWith(
                new Vehicle('D', Orientation.VERTICAL, 3, new Position(0, 1)));

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('A', -2)));
    }

    @Test
    void rejectsJumpingOverVerticalObstacle() {
        // C célhelye a 4-es és 5-ös sor lenne, de D a 3-as sorban akadályozza.
        Board board = boardWith(
                new Vehicle('D', Orientation.HORIZONTAL, 2, new Position(3, 6)));

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('C', 3)));
    }

    @Test
    void rejectsMovingUpIntoObstacle() {
        Board board = boardWith(
                new Vehicle('D', Orientation.HORIZONTAL, 2, new Position(0, 6)));

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('C', -1)));
    }

    @Test
    void rejectsUnknownVehicle() {
        Board board = boardWith();

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('Z', 1)));
    }

    @Test
    void rejectsInvalidStartingBoard() {
        // D már a kezdőállapotban átfedi A egyik mezőjét.
        Board board = boardWith(
                new Vehicle('D', Orientation.VERTICAL, 2, new Position(1, 2)));

        assertThrows(IllegalArgumentException.class,
                () -> service.move(board, new Move('C', 1)));
    }

    @Test
    void rejectsMissingBoard() {
        assertThrows(NullPointerException.class,
                () -> service.move(null, new Move('A', 1)));
    }

    @Test
    void rejectsMissingMove() {
        Board board = boardWith();

        assertThrows(NullPointerException.class,
                () -> service.move(board, null));
    }

    // Közös tesztpálya, amely szükség esetén további akadályokkal egészíthető ki.
    private Board boardWith(Vehicle... obstacles) {
        List<Vehicle> vehicles = new ArrayList<>(List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(1, 2)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(4, 4)),
                new Vehicle('C', Orientation.VERTICAL, 2, new Position(1, 7))
        ));

        vehicles.addAll(List.of(obstacles));

        return new Board(6, 8, vehicles, List.of(
                new Exit('A', Side.RIGHT, 1),
                new Exit('B', Side.LEFT, 4)
        ));
    }
}