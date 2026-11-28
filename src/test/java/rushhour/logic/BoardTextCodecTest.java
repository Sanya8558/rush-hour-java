package rushhour.logic;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import rushhour.model.Board;
import rushhour.model.Position;
import rushhour.model.Side;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A szöveges formátumot, a koordinátaváltást és a hibás pályák elutasítását vizsgálja.
class BoardTextCodecTest {

    private final BoardTextCodec codec = new BoardTextCodec();

    @Test
    void readsDefaultBoardWithCommentsAndWhitespace() {
        // A megjegyzések, üres sorok és eltérő szóközök nem változtatják meg a pályát.
        String text = "# Mintapálya\r\n\r\n"
                + "  BOARD   6\t12  \r\n"
                + "VEHICLE A HORIZONTAL 2 3 2\r\n"
                + "VEHICLE B HORIZONTAL 2 4 10\r\n"
                + "VEHICLE C VERTICAL 3 2 6\r\n"
                + "VEHICLE D VERTICAL 2 4 8\r\n"
                + "EXIT A RIGHT 3\r\n"
                + "EXIT B LEFT 4\r\n";

        Board actual = codec.parse(text);
        Board expected = new DefaultBoardFactory().create();

        assertEquals(expected, actual);
    }

    @Test
    void preservesBoardWhenFormattingAndReadingAgain() {
        // A mentett szöveg visszaolvasásával ugyanazokat az adatokat kell kapnunk.
        Board original = new DefaultBoardFactory().create();

        String text = codec.format(original);
        Board restored = codec.parse(text);

        assertEquals(original, restored);
        assertEquals("BOARD 6 12", text.lines().findFirst().orElseThrow());
    }

    @Test
    void convertsVerticalVehiclesAndExitIndexes() {
        String text = """
                BOARD 4 7
                VEHICLE A VERTICAL 2 1 1
                VEHICLE B VERTICAL 2 2 7
                EXIT A TOP 1
                EXIT B BOTTOM 7
                """;

        Board board = codec.parse(text);

        // A fájlban szereplő első sor és oszlop a modellben nulla.
        assertEquals(new Position(0, 0), board.vehicles().get(0).position());
        assertEquals(new Position(1, 6), board.vehicles().get(1).position());
        assertEquals(Side.TOP, board.exits().get(0).side());
        assertEquals(0, board.exits().get(0).index());
        assertEquals(Side.BOTTOM, board.exits().get(1).side());
        assertEquals(6, board.exits().get(1).index());
        assertEquals(board, codec.parse(codec.format(board)));
    }

    @Test
    void rejectsOverlappingVehicles() {
        // A szöveg formailag helyes, de C elfoglalja A egyik mezőjét.
        String text = validText() + "VEHICLE C VERTICAL 2 2 2\n";

        assertThrows(IllegalArgumentException.class, () -> codec.parse(text));
    }

    @Test
    void rejectsMissingExit() {
        // A fájlban mindkét céljármű saját kijáratának szerepelnie kell.
        String text = validText().replace("EXIT B LEFT 4\n", "");

        assertThrows(IllegalArgumentException.class, () -> codec.parse(text));
    }

    @Test
    void refusesToFormatInvalidBoard() {
        Board original = new DefaultBoardFactory().create();
        Board invalid = new Board(
                original.rows(), original.columns(), original.vehicles(), List.of());

        assertThrows(IllegalArgumentException.class, () -> codec.format(invalid));
    }

    @Test
    void rejectsMissingText() {
        assertThrows(NullPointerException.class, () -> codec.parse(null));
    }

    @Test
    void rejectsMissingBoard() {
        assertThrows(NullPointerException.class, () -> codec.format(null));
    }

    @ParameterizedTest
    @MethodSource("invalidDescriptions")
    void rejectsInvalidDescription(String text) {
        // Minden felsorolt hibás szöveg külön tesztesetként fut le.
        assertThrows(IllegalArgumentException.class, () -> codec.parse(text));
    }

    // Egy szabályos alapból egyenként rontjuk el a vizsgált adatokat.
    private static Stream<String> invalidDescriptions() {
        String valid = validText();

        return Stream.of(
                "",
                "# Csak megjegyzés\n",
                "VEHICLE A HORIZONTAL 2 1 1\n",
                valid.replace("BOARD 6 12", "BOARD 6"),
                valid.replace("BOARD 6 12", "BOARD 0 12"),
                valid.replace("BOARD 6 12", "BOARD hat 12"),
                valid.replace("BOARD 6 12", "BOARD 2147483648 12"),
                valid + "BOARD 6 12\n",
                valid + "UNKNOWN A\n",
                valid.replace("VEHICLE A HORIZONTAL 2 3 2", "VEHICLE A HORIZONTAL 2"),
                valid.replace("HORIZONTAL", "DIAGONAL"),
                valid.replace("2 3 2", "2 -1 2"),
                valid.replace("VEHICLE A ", "VEHICLE AA "),
                valid.replace("VEHICLE A ", "VEHICLE a "),
                valid.replace("RIGHT", "MIDDLE"),
                valid.replace("EXIT A RIGHT 3", "EXIT A RIGHT 3 EXTRA")
        );
    }

    // Egyszerű, szabályos pálya két céljárművel és a saját kijárataikkal.
    private static String validText() {
        return """
                BOARD 6 12
                VEHICLE A HORIZONTAL 2 3 2
                VEHICLE B HORIZONTAL 2 4 10
                EXIT A RIGHT 3
                EXIT B LEFT 4
                """;
    }
}