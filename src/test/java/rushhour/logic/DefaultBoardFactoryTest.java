package rushhour.logic;

import rushhour.model.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A kezdőpálya szabályosságát és a céljárművek kezdeti akadályozását vizsgáljuk.
class DefaultBoardFactoryTest {

    private final DefaultBoardFactory factory = new DefaultBoardFactory();

    @Test
    void createsValidBoard() {
        Board board = factory.create();

        assertEquals(6, board.rows());
        assertEquals(12, board.columns());

        // Az eddig megírt összes pályaszabálynak teljesülnie kell.
        assertDoesNotThrow(() -> new BoardValidator().validate(board));
    }

    @Test
    void blocksImmediateExitForA() {
        Board board = factory.create();

        // A játék kezdetén A nem vezethető ki az akadályok elmozdítása nélkül.
        assertThrows(IllegalArgumentException.class,
                () -> new ExitService().exit(board, 'A'));
    }

    @Test
    void blocksImmediateExitForB() {
        Board board = factory.create();

        // B kijáratához vezető útját is akadályok zárják el.
        assertThrows(IllegalArgumentException.class,
                () -> new ExitService().exit(board, 'B'));
    }
}