package rushhour.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.logic.DefaultBoardFactory;
import rushhour.model.Board;
import rushhour.model.GameState;
import rushhour.model.Turn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A teljes mentés visszatöltését és a hibás fájlok kezelését ellenőrzi.
class GameStateFileServiceTest {

    @TempDir
    Path directory;

    private final GameStateFileService service = new GameStateFileService();

    @Test
    void restoresNameBoardAndHumanTurn() throws IOException {
        // Az ékezetes, szóközt tartalmazó névnek is meg kell maradnia.
        GameState expected = new GameState(
                new DefaultBoardFactory().create(), "Teszt Ágnes", Turn.HUMAN);
        Path file = directory.resolve("ember.txt");

        service.save(file, expected);

        // Teljes mentésnél a fájlbeli név felülírja az átadott jelenlegi nevet.
        assertEquals(expected, service.load(file, "Másik játékos"));
    }

    @Test
    void restoresMachineTurn() throws IOException {
        GameState expected = new GameState(
                new DefaultBoardFactory().create(), "Sanya", Turn.MACHINE);
        Path file = directory.resolve("gep.txt");

        service.save(file, expected);

        assertEquals(expected, service.load(file, "Másik játékos"));
    }

    @Test
    void loadsLegacyBoardWithCurrentNameAndHumanTurn() throws IOException {
        // A korábbi pályafájl-formátum továbbra is használható.
        Board board = new DefaultBoardFactory().create();
        Path file = directory.resolve("regi.txt");
        new BoardFileService().save(file, board);

        GameState loaded = service.load(file, "Sanya");

        assertEquals(new GameState(board, "Sanya", Turn.HUMAN), loaded);
    }

    @Test
    void rejectsIncompleteSave() throws IOException {
        Path file = writeFile("hianyos.txt", "RUSH_HOUR_SAVE 1\nPLAYER Sanya\n");

        assertThrows(IllegalArgumentException.class,
                () -> service.load(file, "Sanya"));
    }

    @Test
    void rejectsUnsupportedVersion() throws IOException {
        Path file = writeFile(
                "verzio.txt", "RUSH_HOUR_SAVE 2\nPLAYER Sanya\nTURN HUMAN\nBOARD 6 12\n");

        assertThrows(IllegalArgumentException.class,
                () -> service.load(file, "Sanya"));
    }

    @Test
    void rejectsMissingPlayerField() throws IOException {
        Path file = writeFile(
                "nev.txt", "RUSH_HOUR_SAVE 1\nNAME Sanya\nTURN HUMAN\nBOARD 6 12\n");

        assertThrows(IllegalArgumentException.class,
                () -> service.load(file, "Sanya"));
    }

    @Test
    void rejectsMissingTurnField() throws IOException {
        Path file = writeFile(
                "kor.txt", "RUSH_HOUR_SAVE 1\nPLAYER Sanya\nNEXT HUMAN\nBOARD 6 12\n");

        assertThrows(IllegalArgumentException.class,
                () -> service.load(file, "Sanya"));
    }

    @Test
    void rejectsUnknownTurn() throws IOException {
        Path file = writeFile(
                "hibas-kor.txt", "RUSH_HOUR_SAVE 1\nPLAYER Sanya\nTURN OTHER\nBOARD 6 12\n");

        assertThrows(IllegalArgumentException.class,
                () -> service.load(file, "Sanya"));
    }

    @Test
    void rejectsInvalidBoardInSave() throws IOException {
        Path file = writeFile(
                "hibas-palya.txt", "RUSH_HOUR_SAVE 1\nPLAYER Sanya\nTURN HUMAN\nBOARD 0 12\n");

        assertThrows(IllegalArgumentException.class,
                () -> service.load(file, "Sanya"));
    }

    @Test
    void reportsMissingFile() {
        assertThrows(IOException.class,
                () -> service.load(directory.resolve("nincs.txt"), "Sanya"));
    }

    @Test
    void preservesExistingFileWhenBoardIsInvalid() throws IOException {
        Path file = writeFile("megorzott.txt", "Korábbi tartalom");

        // A Board létrejöhet céljárművek nélkül, de menthető pályának nem szabályos.
        Board invalid = new Board(6, 12, java.util.List.of(), java.util.List.of());
        GameState state = new GameState(invalid, "Sanya", Turn.HUMAN);

        assertThrows(IllegalArgumentException.class, () -> service.save(file, state));
        assertEquals("Korábbi tartalom", Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void overwritesExistingSave() throws IOException {
        Path file = directory.resolve("feluliras.txt");
        Board board = new DefaultBoardFactory().create();
        service.save(file, new GameState(board, "Korábbi hosszú név", Turn.HUMAN));

        GameState expected = new GameState(board, "Anna", Turn.MACHINE);
        service.save(file, expected);

        assertEquals(expected, service.load(file, "Sanya"));
        assertTrue(Files.readString(file).startsWith("RUSH_HOUR_SAVE 1\n"));
    }

    // Minden teszt csak a saját ideiglenes mappájában készít fájlt.
    private Path writeFile(String name, String content) throws IOException {
        Path file = directory.resolve(name);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }
}