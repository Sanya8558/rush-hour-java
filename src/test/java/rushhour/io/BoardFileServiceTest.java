package rushhour.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.logic.DefaultBoardFactory;
import rushhour.model.Board;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Valódi fájlműveleteket tesztel a JUnit által létrehozott ideiglenes mappában.
class BoardFileServiceTest {

    @TempDir
    Path directory;

    private final BoardFileService service = new BoardFileService();

    @Test
    void savesAndLoadsBoard() throws IOException {
        Board original = new DefaultBoardFactory().create();
        Path file = directory.resolve("palya.txt");

        service.save(file, original);
        Board restored = service.load(file);

        assertTrue(Files.isRegularFile(file));
        assertEquals(original, restored);
    }

    @Test
    void loadsUtf8FileWithHungarianComment() throws IOException {
        Path file = directory.resolve("ékezetes-pálya.txt");
        String text = """
                # Kezdőpálya két céljárművel
                BOARD 4 7
                VEHICLE A HORIZONTAL 2 1 1
                VEHICLE B HORIZONTAL 2 4 5
                EXIT A RIGHT 1
                EXIT B LEFT 4
                """;

        Files.writeString(file, text, StandardCharsets.UTF_8);

        Board board = service.load(file);

        assertEquals(4, board.rows());
        assertEquals(7, board.columns());
        assertEquals(2, board.vehicles().size());
    }

    @Test
    void overwritesExistingFile() throws IOException {
        Path file = directory.resolve("felulirt.txt");
        Board expected = new DefaultBoardFactory().create();

        // A hosszabb régi tartalomból sem maradhat semmi a fájl végén.
        Files.writeString(file, "régi tartalom\n".repeat(100), StandardCharsets.UTF_8);

        service.save(file, expected);

        assertEquals(expected, service.load(file));
    }

    @Test
    void rejectsMissingFile() {
        Path file = directory.resolve("nincs-ilyen.txt");

        assertThrows(IOException.class, () -> service.load(file));
    }

    @Test
    void rejectsInvalidFileContent() throws IOException {
        Path file = directory.resolve("hibas.txt");
        Files.writeString(file, "Ez nem pályaleírás.", StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> service.load(file));
    }

    @Test
    void preservesExistingFileWhenBoardIsInvalid() throws IOException {
        Path file = directory.resolve("megorzott.txt");
        String originalText = "Ezt a tartalmat nem szabad felülírni.";
        Files.writeString(file, originalText, StandardCharsets.UTF_8);

        Board original = new DefaultBoardFactory().create();
        Board invalid = new Board(
                original.rows(), original.columns(), original.vehicles(), List.of());

        // A hiányzó kijáratok miatt az ellenőrzésnek írás előtt meg kell állnia.
        assertThrows(IllegalArgumentException.class, () -> service.save(file, invalid));
        assertEquals(originalText, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void rejectsMissingTargetDirectory() {
        Path file = directory.resolve("nem-letezo-mappa").resolve("palya.txt");
        Board board = new DefaultBoardFactory().create();

        assertThrows(IOException.class, () -> service.save(file, board));
    }

    @Test
    void rejectsMissingLoadPath() {
        assertThrows(NullPointerException.class, () -> service.load(null));
    }

    @Test
    void rejectsMissingSavePath() {
        Board board = new DefaultBoardFactory().create();

        assertThrows(NullPointerException.class, () -> service.save(null, board));
    }

    @Test
    void rejectsMissingBoardWithoutCreatingFile() {
        Path file = directory.resolve("nem-jon-letre.txt");

        assertThrows(NullPointerException.class, () -> service.save(file, null));
        assertTrue(Files.notExists(file));
    }
}