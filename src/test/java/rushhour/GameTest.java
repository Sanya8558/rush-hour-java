package rushhour;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import rushhour.logic.DefaultBoardFactory;
import rushhour.logic.MoveService;
import rushhour.logic.RandomPlayer;
import rushhour.model.Board;
import rushhour.model.ExitAction;
import rushhour.model.Move;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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

        assertTrue(output.contains("Az ember nyert!"));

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
        assertTrue(output.contains("Az ember nyert!"));
        assertFalse(output.contains("A gép nyert!"));
        assertFalse(output.contains("Viszlát!"));
        verify(randomPlayer).chooseAction(any(Board.class));
        verifyNoMoreInteractions(randomPlayer);
    }

    // Billentyűzet helyett szövegből olvasunk, a konzol kimenetét pedig eltároljuk.
    private String runGame(String commands) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();

        try (PrintStream testOutput =
                     new PrintStream(capturedOutput, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)));
            System.setOut(testOutput);

            // A körváltási tesztek kezdőpályája nem függ a külső fájl tartalmától.
            new Game(randomPlayer).start(new DefaultBoardFactory().create());
        } finally {
            // Sikertelen teszt esetén is visszaállítjuk az eredeti konzolt.
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        return capturedOutput.toString(StandardCharsets.UTF_8);
    }
}