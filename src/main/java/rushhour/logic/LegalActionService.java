package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.ExitAction;
import rushhour.model.GameAction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Járművenként összegyűjti a szabályos csúsztatásokat és kivezetéseket.
public class LegalActionService {

    private final BoardValidator boardValidator = new BoardValidator();
    private final MoveService moveService = new MoveService();
    private final ExitService exitService = new ExitService();

    public Map<Character, List<GameAction>> findActions(Board board) {
        boardValidator.validate(board);

        // Csak olyan jármű kerül az eredménybe, amelynek van szabályos művelete.
        Map<Character, List<GameAction>> result = new LinkedHashMap<>();

        for (Vehicle vehicle : board.vehicles()) {
            List<GameAction> actions = findVehicleActions(board, vehicle);

            if (!actions.isEmpty()) {
                result.put(vehicle.id(), List.copyOf(actions));
            }
        }

        // A hívó nem módosíthatja az összegyűjtött eredményt.
        return Collections.unmodifiableMap(result);
    }

    private List<GameAction> findVehicleActions(Board board, Vehicle vehicle) {
        List<GameAction> actions = new ArrayList<>();
        boolean horizontal = vehicle.orientation() == Orientation.HORIZONTAL;

        int position = horizontal
                ? vehicle.position().column() : vehicle.position().row();
        int size = horizontal ? board.columns() : board.rows();

        // Negatív irányban a kezdőpozícióig, pozitívban a túlsó szélig próbálkozunk.
        addSlides(board, vehicle, -1, position, actions);
        addSlides(board, vehicle, 1, size - position - vehicle.length(), actions);

        if (vehicle.id() == 'A' || vehicle.id() == 'B') {
            addExit(board, vehicle.id(), actions);
        }

        return actions;
    }

    // A távolságokat egytől növeljük, hogy a hosszú lépések is bekerüljenek.
    private void addSlides(
            Board board,
            Vehicle vehicle,
            int direction,
            int maximum,
            List<GameAction> actions) {
        for (int steps = 1; steps <= maximum; steps++) {
            Move move = new Move(vehicle.id(), direction * steps);

            try {
                // Próbalépés: az új táblát itt nem használjuk fel.
                moveService.move(board, move);
                actions.add(move);
            } catch (IllegalArgumentException exception) {
                // Az első akadályon a hosszabb lépések sem juthatnak át.
                break;
            }
        }
    }

    // A kivezetés külön választható művelet, ha a saját kijáratig szabad az út.
    private void addExit(Board board, char vehicleId, List<GameAction> actions) {
        try {
            exitService.exit(board, vehicleId);
            actions.add(new ExitAction(vehicleId));
        } catch (IllegalArgumentException exception) {
            // Az akadályozott kivezetést kihagyjuk a lehetőségek közül.
        }
    }
}