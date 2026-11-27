package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.GameAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

// A gép először járművet, majd annak egyik szabályos műveletét választja ki.
public class RandomPlayer {

    private final LegalActionService legalActionService;
    private final Random random;

    // A játékban használható alapértelmezett összeállítás.
    public RandomPlayer() {
        this(new LegalActionService(), new Random());
    }

    // A függőségek átadhatók, így a véletlen választás tesztben irányítható.
    public RandomPlayer(LegalActionService legalActionService, Random random) {
        this.legalActionService = Objects.requireNonNull(
                legalActionService, "A műveletgyűjtő megadása kötelező.");
        this.random = Objects.requireNonNull(
                random, "A véletlenszám-generátor megadása kötelező.");
    }

    public Optional<GameAction> chooseAction(Board board) {
        Map<Character, List<GameAction>> available = legalActionService.findActions(board);

        // Beragadt pályán nincs választható művelet, ezért üres eredményt adunk.
        if (available.isEmpty()) {
            return Optional.empty();
        }

        // Minden mozgatható jármű egy listával szerepel, így azonos eséllyel választható.
        List<List<GameAction>> vehicleActions = new ArrayList<>(available.values());
        int vehicleIndex = random.nextInt(vehicleActions.size());

        List<GameAction> actions = vehicleActions.get(vehicleIndex);

        // A kiválasztott jármű műveletei közül is egyenletesen választunk.
        int actionIndex = random.nextInt(actions.size());

        return Optional.of(actions.get(actionIndex));
    }
}