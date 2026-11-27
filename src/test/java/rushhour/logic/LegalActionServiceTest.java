package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.ExitAction;
import rushhour.model.GameAction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Side;
import rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A szabályos műveletek összegyűjtését és az eredmény védelmét ellenőrizzük.
class LegalActionServiceTest {

    private final LegalActionService service = new LegalActionService();

    @Test
    void collectsHorizontalMovesUpToObstacle() {
        Board board = new DefaultBoardFactory().create();

        Map<Character, List<GameAction>> actions = service.findActions(board);

        // A balra egyet, jobbra legfeljebb kettőt léphet; utána C akadályozza.
        assertEquals(List.of(
                new Move('A', -1),
                new Move('A', 1),
                new Move('A', 2)
        ), actions.get('A'));
    }

    @Test
    void collectsVerticalMovesInBothDirections() {
        Board board = new DefaultBoardFactory().create();

        Map<Character, List<GameAction>> actions = service.findActions(board);

        // C felfelé egyet, lefelé egyet vagy kettőt csúszhat.
        assertEquals(List.of(
                new Move('C', -1),
                new Move('C', 1),
                new Move('C', 2)
        ), actions.get('C'));
    }

    @Test
    void excludesBlockedExits() {
        Board board = new DefaultBoardFactory().create();

        Map<Character, List<GameAction>> actions = service.findActions(board);

        assertFalse(actions.get('A').contains(new ExitAction('A')));
        assertFalse(actions.get('B').contains(new ExitAction('B')));
    }

    @Test
    void includesFreeExitsForBothHeroes() {
        Board board = freeBoard();

        Map<Character, List<GameAction>> actions = service.findActions(board);

        assertTrue(actions.get('A').contains(new ExitAction('A')));
        assertTrue(actions.get('B').contains(new ExitAction('B')));
    }

    @Test
    void includesExitEvenWhenHeroCannotSlide() {
        // A kitölti az egész sort, de a saját kijáratán kivezethető.
        Board board = new Board(2, 2, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(0, 0)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(1, 0))
        ), List.of(
                new Exit('A', Side.RIGHT, 0),
                new Exit('B', Side.LEFT, 1)
        ));

        Map<Character, List<GameAction>> actions = service.findActions(board);

        assertEquals(List.of(new ExitAction('A')), actions.get('A'));
        assertEquals(List.of(new ExitAction('B')), actions.get('B'));
    }

    @Test
    void returnsEmptyMapForBlockedBoard() {
        // Minden mező foglalt, és mindkét kijárati utat C és D zárja el.
        Board board = new Board(2, 4, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(0, 0)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(1, 0)),
                new Vehicle('C', Orientation.VERTICAL, 2, new Position(0, 2)),
                new Vehicle('D', Orientation.VERTICAL, 2, new Position(0, 3))
        ), List.of(
                new Exit('A', Side.RIGHT, 0),
                new Exit('B', Side.RIGHT, 1)
        ));

        // A pálya szabályos, csak éppen nincs rajta végrehajtható művelet.
        new BoardValidator().validate(board);

        assertTrue(service.findActions(board).isEmpty());
    }

    @Test
    void preservesOriginalBoard() {
        Board board = new DefaultBoardFactory().create();
        Board snapshot = new Board(
                board.rows(), board.columns(),
                List.copyOf(board.vehicles()), List.copyOf(board.exits()));

        service.findActions(board);

        // A próbalépések és próbakivezetések nem változtathatják meg a bemenetet.
        assertEquals(snapshot, board);
    }

    @Test
    void returnsUnmodifiableResults() {
        Map<Character, List<GameAction>> actions = service.findActions(freeBoard());

        // Sem a járműcsoportok, sem azok műveletlistái nem módosíthatók.
        assertThrows(UnsupportedOperationException.class, actions::clear);
        assertThrows(UnsupportedOperationException.class,
                () -> actions.get('A').add(new Move('A', 1)));
    }

    @Test
    void rejectsMissingBoard() {
        assertThrows(NullPointerException.class, () -> service.findActions(null));
    }

    @Test
    void rejectsInvalidBoard() {
        Board original = freeBoard();

        // A kötelező kijáratok hiánya hibás pálya, nem pedig beragadt állapot.
        Board invalid = new Board(
                original.rows(), original.columns(), original.vehicles(), List.of());

        assertThrows(IllegalArgumentException.class,
                () -> service.findActions(invalid));
    }

    // Két céljármű akadály nélkül, külön sorban és saját kijárattal.
    private Board freeBoard() {
        return new Board(6, 8, List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(1, 2)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(4, 4))
        ), List.of(
                new Exit('A', Side.RIGHT, 1),
                new Exit('B', Side.LEFT, 4)
        ));
    }
}