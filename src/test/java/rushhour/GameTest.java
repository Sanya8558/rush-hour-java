package rushhour;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.io.TempDir;
import rushhour.logic.DefaultBoardFactory;
import rushhour.logic.MoveService;
import rushhour.logic.RandomPlayer;
import rushhour.model.Board;
import rushhour.model.ExitAction;
import rushhour.model.Move;
import rushhour.io.BoardFileService;
import rushhour.io.ScoreRepository;
import rushhour.model.PlayerScore;


import java.sql.SQLException;
import java.util.List;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

// A teljes konzolos parancskezelést ellenőrzi előre megadott gépi választásokkal.
class GameTest {

    private final RandomPlayer randomPlayer = mock(RandomPlayer.class);
    @TempDir
    Path directory;

    @Test
    void keepsHumanTurnAfterInformationalAndInvalidCommands() {
        // A súgó, táblakiírás, hibás formátum és tiltott lépés sem adja át a kört.
        String output = runGame("help\nboard\nA3\nA 3\nquit\n");

        assertTrue(output.contains("Két adatot adj meg"));
        assertTrue(output.contains("A jármű útját akadályozza: C"));
        assertTrue(output.contains("Viszlát!"));
        assertFalse(output.contains("A gép parancsa:"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void performsExactlyOneMachineActionAfterSuccessfulMove() {
        // A gép biztosan D-t mozgatja felfelé, így a teszt nem függ a véletlentől.
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new Move('D', -1)));

        String output = runGame("A 1\nquit\n");

        // A gép már az ember lépésével módosított táblát kapja meg.
        ArgumentCaptor<Board> capturedBoard = ArgumentCaptor.forClass(Board.class);
        verify(randomPlayer).chooseAction(capturedBoard.capture());

        Board expected = new MoveService().move(
                new DefaultBoardFactory().create(), new Move('A', 1));

        assertEquals(expected, capturedBoard.getValue());
        assertTrue(output.contains("A gép parancsa: D -1"));
        assertTrue(output.contains("Viszlát!"));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void stopsAfterHumanExitWithoutAnotherMachineTurn() {
        // C elmozdítása szabaddá teszi A útját; a gép D-t lefelé mozgatja.
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new Move('D', 1)));

        String output = runGame("C 2\nexit A\nquit\n");

        assertTrue(output.contains("Teszt Elek nyert!"));

        // A győzelem után már a következő quit parancsot sem dolgozza fel.
        assertFalse(output.contains("Viszlát!"));
        verify(randomPlayer).chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void stopsAfterMachineExitAndAnnouncesVehicleOwnerAsWinner() {
        // A gép A-t is kivezetheti, de ilyenkor A tulajdonosa, az ember nyer.
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new ExitAction('A')));

        String output = runGame("C 2\nquit\n");

        assertTrue(output.contains("A gép parancsa: exit A"));
        assertTrue(output.contains("Teszt Elek nyert!"));
        assertFalse(output.contains("Gép nyert!"));
        assertFalse(output.contains("Viszlát!"));
        verify(randomPlayer).chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void savesBoardWithoutGivingMachineATurn() throws IOException {
        // A szóközös fájlnevet is egyetlen útvonalként kell kezelni.
        Path file = directory.resolve("sajat palya.txt");

        String output = runGame("save " + file + "\nquit\n");

        Board saved = new BoardFileService().load(file);
        assertEquals(new DefaultBoardFactory().create(), saved);
        assertTrue(output.contains("Pálya elmentve:"));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void usesLoadedBoardForTheNextMove() throws IOException {
        Path file = directory.resolve("betoltott palya.txt");
        MoveService moveService = new MoveService();

        // A fájlban A már egy mezővel jobbra áll az eredeti helyéhez képest.
        Board loaded = moveService.move(
                new DefaultBoardFactory().create(), new Move('A', 1));
        new BoardFileService().save(file, loaded);

        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new Move('D', -1)));

        String output = runGame("load " + file + "\nA 1\nquit\n");

        // A következő emberi lépésnek a betöltött pályát kell módosítania.
        ArgumentCaptor<Board> capturedBoard = ArgumentCaptor.forClass(Board.class);
        verify(randomPlayer).chooseAction(capturedBoard.capture());

        Board expected = moveService.move(loaded, new Move('A', 1));
        assertEquals(expected, capturedBoard.getValue());
        assertTrue(output.contains("Pálya betöltve:"));
        assertTrue(output.contains("Viszlát!"));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void preservesCurrentBoardWhenLoadingInvalidFile() throws IOException {
        Path invalidFile = directory.resolve("hibas.txt");
        Path savedFile = directory.resolve("megorzott.txt");
        Files.writeString(invalidFile, "BOARD 0 12\n");

        // Előbb módosítjuk a pályát, hogy ne csak az alapállapot megőrzését vizsgáljuk.
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new Move('D', -1)));

        String output = runGame(
                "A 1\nload " + invalidFile + "\nsave " + savedFile + "\nquit\n");

        MoveService moveService = new MoveService();
        Board afterHuman = moveService.move(
                new DefaultBoardFactory().create(), new Move('A', 1));
        Board expected = moveService.move(afterHuman, new Move('D', -1));

        assertEquals(expected, new BoardFileService().load(savedFile));
        assertTrue(output.contains("Hiba:"));
        assertFalse(output.contains("Pálya betöltve:"));
        assertTrue(output.contains("Viszlát!"));
        verify(randomPlayer).chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void continuesAfterFileReadAndWriteErrors() {
        Path missingFile = directory.resolve("hianyzo.txt");
        Path invalidTarget = directory.resolve("nincs-mappa").resolve("mentes.txt");

        // A hiányzó fájl és célmappa sem állíthatja le a parancskezelést.
        String output = runGame(
                "load " + missingFile + "\nsave " + invalidTarget + "\nquit\n");

        long errorCount = output.lines()
                .filter(line -> line.contains("Hiba:"))
                .count();

        assertEquals(2L, errorCount);
        assertTrue(output.contains("Viszlát!"));
        assertTrue(Files.notExists(invalidTarget));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void asksAgainAfterBlankPlayerName() {
        // Az üres és a csak szóközökből álló név után is új nevet kérünk.
        String output = runGameWithInput("\n   \nAnna\nquit\n");

        long errors = output.lines()
                .filter(line -> line.contains("A játékos neve nem lehet üres."))
                .count();

        assertEquals(2L, errors);
        assertTrue(output.contains("Játékos: Anna (A), ellenfél: Gép (B)."));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void rejectsReservedMachineNameRegardlessOfCase() {
        String output = runGameWithInput("gÉp\nAnna\nquit\n");

        assertTrue(output.contains("A Gép név foglalt. Válassz másik nevet."));
        assertTrue(output.contains("Játékos: Anna (A), ellenfél: Gép (B)."));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void trimsPlayerNameButPreservesSpacesInsideIt() {
        String output = runGameWithInput("  Teszt Anna  \nquit\n");

        assertTrue(output.contains("Játékos: Teszt Anna (A), ellenfél: Gép (B)."));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void stopsWhenInputEndsBeforePlayerName() {
        // Név nélkül nem jutunk el az első játékparancs bekéréséig.
        String output = runGameWithInput("");

        assertTrue(output.contains("A bemenet lezárult."));
        assertFalse(output.contains("Parancs>"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void savesHumanWinAfterHumanExit() throws IOException, SQLException {
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new Move('D', 1)));

        String output = runGame("C 2\nexit A\n");

        // Ugyanazt az adatbázist nyitjuk meg, amelybe a Game mentett.
        ScoreRepository repository =
                new ScoreRepository(directory.resolve("scores.db"));

        assertEquals(
                List.of(new PlayerScore("Teszt Elek", 1)),
                repository.findHighScores());
        assertTrue(output.contains("A győzelmet elmentettük."));
        verify(randomPlayer).chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void savesVehicleOwnersWinWhenMachineExitsHumanCar() throws IOException, SQLException {
        // A gép vezeti ki A-t, de a győzelem az emberhez tartozik.
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(Optional.of(new ExitAction('A')));

        String output = runGame("C 2\n");

        ScoreRepository repository =
                new ScoreRepository(directory.resolve("scores.db"));

        assertEquals(
                List.of(new PlayerScore("Teszt Elek", 1)),
                repository.findHighScores());
        assertTrue(output.contains("Teszt Elek nyert!"));
        assertTrue(output.contains("A győzelmet elmentettük."));
        verify(randomPlayer).chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void doesNotRecordWinWhenPlayerQuits() throws IOException, SQLException {
        String output = runGame("quit\n");

        ScoreRepository repository =
                new ScoreRepository(directory.resolve("scores.db"));

        assertTrue(repository.findHighScores().isEmpty());
        assertTrue(output.contains("Viszlát!"));
        assertFalse(output.contains("A győzelmet elmentettük."));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void savesMachineWinAfterExitingItsOwnCar() throws IOException, SQLException {
        // A gép először félrehúzza C-t, majd a következő körében kivezeti B-t.
        when(randomPlayer.chooseAction(any(Board.class)))
                .thenReturn(
                        Optional.of(new Move('C', -1)),
                        Optional.of(new ExitAction('B')));

        // D lefelé mozgatása és A elcsúsztatása után B teljes útja szabad.
        String output = runGame("D 1\nA 1\n");

        ScoreRepository repository =
                new ScoreRepository(directory.resolve("scores.db"));

        assertEquals(
                List.of(new PlayerScore("Gép", 1)),
                repository.findHighScores());
        assertTrue(output.contains("A gép parancsa: exit B"));
        assertTrue(output.contains("Gép nyert!"));
        assertTrue(output.contains("A győzelmet elmentettük."));
        assertFalse(output.contains("Teszt Elek nyert!"));

        verify(randomPlayer, org.mockito.Mockito.times(2))
                .chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    @Test
    void showsEmptyHighScoresWithoutGivingMachineATurn() {
        String output = runGame("scores\nquit\n");

        assertTrue(output.contains("Ranglista:"));
        assertTrue(output.contains("Még nincs mentett győzelem."));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void showsSavedHighScoresInOrderWithoutChangingThem() throws IOException, SQLException {
        // Előre feltöltjük azt az adatbázist, amelyet a játék meg fog nyitni.
        ScoreRepository repository =
                new ScoreRepository(directory.resolve("scores.db"));

        repository.recordWin("Bela");
        repository.recordWin("Anna");
        repository.recordWin("Anna");

        String output = runGame("scores\nquit\n");

        int firstPlace = output.indexOf("1. Anna - 2 győzelem");
        int secondPlace = output.indexOf("2. Bela - 1 győzelem");

        assertTrue(output.contains("Ranglista:"));
        assertTrue(firstPlace >= 0);
        assertTrue(secondPlace > firstPlace);
        assertTrue(output.contains("Viszlát!"));

        // A ranglista megtekintése nem módosíthatja a mentett eredményeket.
        assertEquals(
                List.of(
                        new PlayerScore("Anna", 2),
                        new PlayerScore("Bela", 1)),
                repository.findHighScores());

        verifyNoInteractions(randomPlayer);
    }

    @Test
    void ignoresBlankCommandsWithoutGivingMachineATurn() {
        // Az üres sor és a szóközökből álló sor sem számít lépésnek.
        String output = runGame("\n   \nquit\n");

        assertFalse(output.contains("Hiba:"));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void rejectsInvalidIdentifiersAndDistancesWithoutChangingTurn() {
        // Hibás azonosítók, nem számszerű és túl nagy távolság.
        String output = runGame("AA 1\n1 1\nA sok\nA 2147483648\nquit\n");

        long errorCount = output.lines()
                .filter(line -> line.contains("Hiba:"))
                .count();

        assertEquals(4L, errorCount);
        assertTrue(output.contains("A jármű azonosítója egyetlen A–Z közötti betű legyen."));
        assertTrue(output.contains("A távolság a megengedett int tartományba eső egész szám legyen."));
        assertTrue(output.contains("Viszlát!"));
        verifyNoInteractions(randomPlayer);
    }

    @Test
    void stopsWhenInputEndsDuringHumanTurn() {
        // A runGame megadja a játékosnevet, de utána már nem küld parancsot.
        String output = runGame("");

        assertTrue(output.contains("Játékos: Teszt Elek (A), ellenfél: Gép (B)."));
        assertTrue(output.contains("Parancs>"));
        assertTrue(output.contains("A bemenet lezárult."));
        assertFalse(output.contains("nyert!"));
        verifyNoInteractions(randomPlayer);
    }

    // Billentyűzet helyett szövegből olvasunk, a konzol kimenetét pedig eltároljuk.
    private String runGame(String commands) {
        return runGameWithInput("Teszt Elek\n" + commands);
    }

    // A névbekérés tesztjei a teljes bemenetet maguk adják meg.
    private String runGameWithInput(String input) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();

        try (PrintStream testOutput =
                     new PrintStream(capturedOutput, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(testOutput);

            // A tesztgyőzelmek külön ideiglenes adatbázisba kerülnek.
            new Game(randomPlayer, directory.resolve("scores.db"))
                    .start(new DefaultBoardFactory().create());
        } finally {
            // Sikertelen teszt esetén is visszaállítjuk az eredeti konzolt.
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        return capturedOutput.toString(StandardCharsets.UTF_8);
    }
}