package hu.sanya.rushhour.logic;

import hu.sanya.rushhour.model.Board;
import hu.sanya.rushhour.model.Orientation;
import hu.sanya.rushhour.model.Position;
import hu.sanya.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import hu.sanya.rushhour.model.Exit;
import hu.sanya.rushhour.model.Side;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A táblahatárok ellenőrzését szabályos és hibás járműhelyzetekkel teszteljük.
class BoardValidatorTest {

    private final BoardValidator validator = new BoardValidator();

    @Test
    void acceptsVehiclesExactlyAtEdges() {
        // Mindkét jármű pontosan a tábla széléig ér, és saját kijárata van.
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(0, 4)),
                new Vehicle('B', Orientation.VERTICAL, 3, new Position(3, 0))
        ), List.of(
                new Exit('A', Side.RIGHT, 0),
                new Exit('B', Side.BOTTOM, 0)
        ));

        assertDoesNotThrow(() -> validator.validate(board));
    }

    @Test
    void rejectsHorizontalOverflow() {
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 3, new Position(0, 4))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsVerticalOverflow() {
        Board board = new Board(6, 6, List.of(
                new Vehicle('B', Orientation.VERTICAL, 3, new Position(4, 0))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsStartingRowOutsideBoard() {
        // Hat sor esetén az utolsó megengedett sorindex az öt.
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(6, 0))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsStartingColumnOutsideBoard() {
        Board board = new Board(6, 6, List.of(
                new Vehicle('B', Orientation.VERTICAL, 2, new Position(0, 6))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsMissingBoard() {
        assertThrows(NullPointerException.class, () -> validator.validate(null));
    }
    @Test
    void rejectsDuplicateIdentifiers() {
        // A járművek nem fedik egymást, kizárólag az azonosítójuk hibás.
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(0, 0)),
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(2, 0))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsCrossingVehicles() {
        // A vízszintes és függőleges jármű közös mezője a (2, 2).
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 3, new Position(2, 1)),
                new Vehicle('B', Orientation.VERTICAL, 3, new Position(1, 2))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsOverlappingParallelVehicles() {
        // Azonos irányú járművek sem foglalhatják el ugyanazt a mezőt.
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 3, new Position(0, 0)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(0, 2))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void acceptsAdjacentVehiclesOnRectangularBoard() {
        // A céljárművek lehetnek egy sorban, egymás kijáratát akadályozva.
        Board board = new Board(4, 7, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(0, 0)),
                new Vehicle('B', Orientation.HORIZONTAL, 3, new Position(0, 2)),
                new Vehicle('C', Orientation.VERTICAL, 3, new Position(1, 6))
        ), List.of(
                new Exit('A', Side.RIGHT, 0),
                new Exit('B', Side.LEFT, 0)
        ));

        assertDoesNotThrow(() -> validator.validate(board));
    }
    @Test
    void rejectsBoardWithoutExits() {
        // A járművek elhelyezése szabályos, de a kijáratok hiányoznak.
        Board board = new Board(6, 6, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(2, 0)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(4, 3))
        ), List.of());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }
}