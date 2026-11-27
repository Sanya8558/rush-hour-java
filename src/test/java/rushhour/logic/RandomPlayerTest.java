package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.GameAction;
import rushhour.model.Move;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

// A gép választását irányított véletlen értékekkel ellenőrizzük.
class RandomPlayerTest {

    private final LegalActionService actionService = mock(LegalActionService.class);
    private final Random random = mock(Random.class);
    private final RandomPlayer player = new RandomPlayer(actionService, random);
    private final Board board = new DefaultBoardFactory().create();

    @Test
    void choosesVehicleThenAction() {
        // Két jármű választható, de eltérő számú művelettel.
        Map<Character, List<GameAction>> available = new LinkedHashMap<>();
        available.put('A', List.of(new Move('A', 1)));
        available.put('C', List.of(
                new Move('C', -1),
                new Move('C', 1),
                new Move('C', 2)
        ));

        when(actionService.findActions(board)).thenReturn(available);

        // A második járművet, majd annak harmadik műveletét választjuk.
        when(random.nextInt(2)).thenReturn(1);
        when(random.nextInt(3)).thenReturn(2);

        Optional<GameAction> result = player.chooseAction(board);

        assertEquals(Optional.of(new Move('C', 2)), result);

        // A választás sorrendjét és a megadott tartományokat is ellenőrizzük.
        InOrder order = inOrder(random);
        order.verify(random).nextInt(2);
        order.verify(random).nextInt(3);
        verifyNoMoreInteractions(random);
        verify(actionService).findActions(board);
    }

    @Test
    void choosesOnlyAvailableAction() {
        GameAction action = new Move('A', 1);
        when(actionService.findActions(board))
                .thenReturn(Map.of('A', List.of(action)));
        when(random.nextInt(1)).thenReturn(0);

        assertEquals(Optional.of(action), player.chooseAction(board));

        // Egyetlen jármű és egyetlen művelet esetén is két választás történik.
        verify(random, times(2)).nextInt(1);
    }

    @Test
    void returnsEmptyWithoutRandomChoiceWhenBlocked() {
        when(actionService.findActions(board)).thenReturn(Map.of());

        assertTrue(player.chooseAction(board).isEmpty());

        // Üres lehetőséghalmaznál nem próbálunk érvénytelen indexet választani.
        verifyNoInteractions(random);
    }

    @Test
    void defaultPlayerChoosesAnAvailableAction() {
        // Itt valódi műveletgyűjtőt és valódi véletlenszám-generátort használunk.
        Map<Character, List<GameAction>> available =
                new LegalActionService().findActions(board);

        GameAction selected = new RandomPlayer().chooseAction(board).orElseThrow();

        // Nem konkrét véletlen eredményt várunk, csak szabályos választást.
        assertTrue(available.containsKey(selected.vehicleId()));
        assertTrue(available.get(selected.vehicleId()).contains(selected));
    }

    @Test
    void propagatesInvalidBoardError() {
        when(actionService.findActions(board))
                .thenThrow(new IllegalArgumentException("Hibás pálya."));

        assertThrows(IllegalArgumentException.class,
                () -> player.chooseAction(board));

        // Hibás pályát nem kezelünk egyszerűen beragadt pályaként.
        verifyNoInteractions(random);
    }

    @Test
    void rejectsMissingActionService() {
        assertThrows(NullPointerException.class,
                () -> new RandomPlayer(null, random));
    }

    @Test
    void rejectsMissingRandomGenerator() {
        assertThrows(NullPointerException.class,
                () -> new RandomPlayer(actionService, null));
    }
}