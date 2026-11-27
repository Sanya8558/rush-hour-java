package rushhour.model;

// A játékban végrehajtható művelet: csúsztatás vagy céljármű-kivezetés.
public sealed interface GameAction permits Move, ExitAction {

    // Mindkét művelet megadja, melyik járműre vonatkozik.
    char vehicleId();
}