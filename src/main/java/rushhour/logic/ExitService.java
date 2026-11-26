package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.ExitResult;
import rushhour.model.Move;
import rushhour.model.Vehicle;

import java.util.List;

// A céljárművet a saját kijáratán kivezeti, és visszaadja a győzelem eredményét.
public class ExitService {

    private final BoardValidator boardValidator = new BoardValidator();
    private final MoveService moveService = new MoveService();

    public ExitResult exit(Board board, char vehicleId) {
        boardValidator.validate(board);

        // Semleges akadály nem hagyhatja el a táblát.
        if (vehicleId != 'A' && vehicleId != 'B') {
            throw new IllegalArgumentException(
                    "Csak az A vagy B céljármű vezethető ki.");
        }

        // Az előzetes pályaellenőrzés garantálja a céljármű és kijárata jelenlétét.
        Vehicle hero = board.vehicles().stream()
                .filter(vehicle -> vehicle.id() == vehicleId)
                .findFirst()
                .orElseThrow();

        Exit exit = board.exits().stream()
                .filter(candidate -> candidate.vehicleId() == vehicleId)
                .findFirst()
                .orElseThrow();

        int distance = distanceToEdge(board, hero, exit);

        // A MoveService a teljes út szabadságát is ellenőrzi a kijáratig.
        // Ha a jármű már a szélen áll, nincs szükség belső csúsztatásra.
        Board atEdge = board;
        if (distance != 0) {
            atEdge = moveService.move(board, new Move(vehicleId, distance));
        }

        // A teljesen kivezetett céljármű már nem szerepel a végső táblán.
        List<Vehicle> remaining = atEdge.vehicles().stream()
                .filter(vehicle -> vehicle.id() != vehicleId)
                .toList();

        Board finalBoard = new Board(
                atEdge.rows(), atEdge.columns(), remaining, atEdge.exits());

        // A győztes a kivezetett céljármű tulajdonosa.
        return new ExitResult(finalBoard, vehicleId);
    }

    // Előjeles távolság a saját kijárat melletti szélső helyzetig.
    private int distanceToEdge(Board board, Vehicle hero, Exit exit) {
        return switch (exit.side()) {
            case LEFT -> -hero.position().column();
            case RIGHT -> board.columns() - hero.position().column() - hero.length();
            case TOP -> -hero.position().row();
            case BOTTOM -> board.rows() - hero.position().row() - hero.length();
        };
    }
}