package hu.sanya.rushhour.logic;

import hu.sanya.rushhour.model.Board;
import hu.sanya.rushhour.model.Exit;
import hu.sanya.rushhour.model.Orientation;
import hu.sanya.rushhour.model.Position;
import hu.sanya.rushhour.model.Side;
import hu.sanya.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A céljárművek és kijárataik kapcsolatát ellenőrző tesztek.
class ExitValidatorTest {

    private final ExitValidator validator = new ExitValidator();

    @Test
    void acceptsHorizontalExits() {
        // A jobbra, B balra távozhat, a saját sorában.
        Board board = horizontalBoard(List.of(
                new Exit('A', Side.RIGHT, 2),
                new Exit('B', Side.LEFT, 4)
        ));

        assertDoesNotThrow(() -> validator.validate(board));
    }

    @Test
    void acceptsVerticalExits() {
        // A felfelé, B lefelé távozhat, a saját oszlopában.
        Board board = verticalBoard(List.of(
                new Exit('A', Side.TOP, 1),
                new Exit('B', Side.BOTTOM, 6)
        ));

        assertDoesNotThrow(() -> validator.validate(board));
    }

    @Test
    void rejectsMissingHero() {
        Board original = horizontalBoard(List.of(
                new Exit('A', Side.RIGHT, 2),
                new Exit('B', Side.LEFT, 4)
        ));

        // Külön kipróbáljuk azt is, amikor A, és azt is, amikor B hiányzik.
        for (char missingId : new char[] {'A', 'B'}) {
            List<Vehicle> remaining = original.vehicles().stream()
                    .filter(vehicle -> vehicle.id() != missingId)
                    .toList();

            Board board = new Board(6, 8, remaining, original.exits());

            assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
        }
    }

    @Test
    void rejectsDuplicateHero() {
        // Az A céljármű kétszer szerepel, eltérő pozícióban.
        Board board = new Board(6, 8, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(2, 0)),
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(2, 3)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(4, 4))
        ), List.of(
                new Exit('A', Side.RIGHT, 2),
                new Exit('B', Side.LEFT, 4)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsMissingExit() {
        // Mindkét céljármű létezik, de B kijárata hiányzik.
        Board board = horizontalBoard(List.of(
                new Exit('A', Side.RIGHT, 2)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsDuplicateExit() {
        // A céljármű nem kaphat két kijáratot.
        Board board = horizontalBoard(List.of(
                new Exit('A', Side.RIGHT, 2),
                new Exit('A', Side.LEFT, 2),
                new Exit('B', Side.LEFT, 4)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsExitOutsideRows() {
        // Hat sor esetén a 6-os sorindex már kívül van a táblán.
        Board board = horizontalBoard(List.of(
                new Exit('A', Side.RIGHT, 6),
                new Exit('B', Side.LEFT, 4)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsExitOutsideColumns() {
        // Nyolc oszlop esetén a 8-as oszlopindex már kívül van.
        Board board = verticalBoard(List.of(
                new Exit('A', Side.TOP, 8),
                new Exit('B', Side.BOTTOM, 6)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsWrongOrientation() {
        // Vízszintes jármű nem használhat felső kijáratot.
        Board board = horizontalBoard(List.of(
                new Exit('A', Side.TOP, 0),
                new Exit('B', Side.LEFT, 4)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsWrongRow() {
        // A jármű a 2-es sorban van, a kijárat viszont a 3-asban.
        Board board = horizontalBoard(List.of(
                new Exit('A', Side.RIGHT, 3),
                new Exit('B', Side.LEFT, 4)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsWrongColumn() {
        // A jármű az 1-es oszlopban van, a kijárat viszont a 2-esben.
        Board board = verticalBoard(List.of(
                new Exit('A', Side.TOP, 2),
                new Exit('B', Side.BOTTOM, 6)
        ));

        assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
    }

    @Test
    void rejectsMissingBoard() {
        assertThrows(NullPointerException.class, () -> validator.validate(null));
    }

    // Azonos vízszintes járműelrendezéshez különböző kijáratokat próbálunk ki.
    private Board horizontalBoard(List<Exit> exits) {
        return new Board(6, 8, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(2, 0)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(4, 4))
        ), exits);
    }

    // A függőleges járművek a felső és alsó kijáratok teszteléséhez kellenek.
    private Board verticalBoard(List<Exit> exits) {
        return new Board(6, 8, List.of(
                new Vehicle('A', Orientation.VERTICAL, 2, new Position(0, 1)),
                new Vehicle('B', Orientation.VERTICAL, 2, new Position(2, 6))
        ), exits);
    }
}