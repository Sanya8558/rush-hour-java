package rushhour.model;

// Egy céljármű kivezetésére vonatkozó szándék.
// A végrehajthatóságot továbbra is az ExitService ellenőrzi.
public record ExitAction(char vehicleId) implements GameAction {

    public ExitAction {
        if (vehicleId != 'A' && vehicleId != 'B') {
            throw new IllegalArgumentException(
                    "Csak az A vagy B céljármű vezethető ki.");
        }
    }
}