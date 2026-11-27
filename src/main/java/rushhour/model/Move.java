package rushhour.model;

// Egy jármű elmozdítása a saját tengelye mentén.
// Pozitív távolság: jobbra vagy lefelé; negatív: balra vagy felfelé.
public record Move(char vehicleId, int distance) implements GameAction {

    public Move {
        if (vehicleId < 'A' || vehicleId > 'Z') {
            throw new IllegalArgumentException(
                    "A jármű azonosítója A és Z közötti nagybetű legyen.");
        }

        // A helyben maradás nem számít lépésnek.
        if (distance == 0) {
            throw new IllegalArgumentException(
                    "A lépés távolsága nem lehet nulla.");
        }
    }
}