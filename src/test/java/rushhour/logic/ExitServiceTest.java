package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.ExitResult;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Side;
import rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A kivezetést, a győztest és az akadályok miatti elutasítást ellenőrizzük.
class ExitServiceTest {

    private final ExitService service = new ExitService();

    @ParameterizedTest
    @EnumSource(Side.class)
    void exitsThroughOwnSide(Side side) {
        // Ugyanazt az ellenőrzést mind a négy kijárati oldallal elvégezzük.
        Board board = boardWith(side, new Position(2, 2));

        assertSuccessfulExit(board, 'A');
    }

    @ParameterizedTest
    @EnumSource(Side.class)
    void exitsWhenAlreadyAtEdge(Side side) {
        // A szélen álló jármű kivezetéséhez nem kell nulla hosszúságú Move.
        Position position = switch (side) {
            case LEFT -> new Position(2, 0);
            case RIGHT -> new Position(2, 6);
            case TOP -> new Position(0, 2);
            case BOTTOM -> new Position(4, 2);
        };

        Board board = boardWith(side, position);

        assertSuccessfulExit(board, 'A');
    }

    @ParameterizedTest
    @EnumSource(Side.class)
    void rejectsBlockedExit(Side side) {
        // D mindig A és a saját kijárata közé kerül, átfedés nélkül.
        Position obstaclePosition = switch (side) {
            case LEFT -> new Position(2, 0);
            case RIGHT -> new Position(2, 5);
            case TOP -> new Position(0, 2);
            case BOTTOM -> new Position(4, 2);
        };

        boolean horizontal = side == Side.LEFT || side == Side.RIGHT;
        Orientation orientation = horizontal
                ? Orientation.HORIZONTAL : Orientation.VERTICAL;

        Vehicle obstacle = new Vehicle('D', orientation, 2, obstaclePosition);
        Board board = boardWith(side, new Position(2, 2), obstacle);

        // Biztosítjuk, hogy szabályos pályán az akadály miatt bukjon a kivezetés.
        new BoardValidator().validate(board);

        assertThrows(IllegalArgumentException.class, () -> service.exit(board, 'A'));
    }

    @Test
    void declaresBAsWinnerWhenBExits() {
        // A győztes mindig a kivezetett céljármű tulajdonosa.
        Board board = boardWith(Side.RIGHT, new Position(2, 2));

        assertSuccessfulExit(board, 'B');
    }

    @Test
    void rejectsNeutralVehicle() {
        // D létező jármű, de nem céljármű, ezért nem vezethető ki.
        Board board = boardWith(Side.RIGHT, new Position(2, 2),
                new Vehicle('D', Orientation.HORIZONTAL, 2, new Position(4, 0)));

        assertThrows(IllegalArgumentException.class, () -> service.exit(board, 'D'));
    }

    @Test
    void rejectsUnknownVehicle() {
        Board board = boardWith(Side.RIGHT, new Position(2, 2));

        assertThrows(IllegalArgumentException.class, () -> service.exit(board, 'Z'));
    }

    @Test
    void rejectsMissingBoard() {
        assertThrows(NullPointerException.class, () -> service.exit(null, 'A'));
    }

    @Test
    void rejectsInvalidStartingBoard() {
        Board original = boardWith(Side.RIGHT, new Position(2, 2));

        // A járművek megvannak, de a kijáratok hiányoznak.
        Board invalid = new Board(
                original.rows(), original.columns(), original.vehicles(), List.of());

        assertThrows(IllegalArgumentException.class, () -> service.exit(invalid, 'A'));
    }

    // Közös ellenőrzések minden sikeres kivezetéshez.
    private void assertSuccessfulExit(Board original, char winnerId) {
        List<Vehicle> originalVehicles = List.copyOf(original.vehicles());

        ExitResult result = service.exit(original, winnerId);

        assertEquals(winnerId, result.winnerId());
        assertNotSame(original, result.board());

        // Az eredeti tábla változatlan, a végsőből csak a nyertes jármű hiányzik.
        assertEquals(originalVehicles, original.vehicles());

        List<Vehicle> expectedVehicles = originalVehicles.stream()
                .filter(vehicle -> vehicle.id() != winnerId)
                .toList();

        assertEquals(expectedVehicles, result.board().vehicles());
        assertEquals(original.rows(), result.board().rows());
        assertEquals(original.columns(), result.board().columns());
        assertEquals(original.exits(), result.board().exits());
    }

    // A iránya és kijárata a vizsgált oldalhoz igazodik; B külön sorban áll.
    private Board boardWith(Side side, Position position, Vehicle... obstacles) {
        boolean horizontal = side == Side.LEFT || side == Side.RIGHT;
        Orientation orientation = horizontal
                ? Orientation.HORIZONTAL : Orientation.VERTICAL;

        int exitIndex = horizontal ? position.row() : position.column();

        List<Vehicle> vehicles = new ArrayList<>(List.of(
                new Vehicle('A', orientation, 2, position),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(0, 5))
        ));

        vehicles.addAll(List.of(obstacles));

        return new Board(6, 8, vehicles, List.of(
                new Exit('A', side, exitIndex),
                new Exit('B', Side.RIGHT, 0)
        ));
    }
}