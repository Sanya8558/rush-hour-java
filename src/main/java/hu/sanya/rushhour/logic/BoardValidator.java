package hu.sanya.rushhour.logic;

import hu.sanya.rushhour.model.Board;
import hu.sanya.rushhour.model.Orientation;
import hu.sanya.rushhour.model.Vehicle;

import java.util.Objects;

// A pálya szabályosságát ellenőrzi; egyelőre a járművek táblahatárait vizsgálja.
public class BoardValidator {

    public void validate(Board board) {
        Objects.requireNonNull(board, "A tábla megadása kötelező.");

        for (Vehicle vehicle : board.vehicles()) {
            validateBounds(board, vehicle);
        }
    }

    // A jármű minden mezőjének a táblán belül kell lennie.
    private void validateBounds(Board board, Vehicle vehicle) {
        int row = vehicle.position().row();
        int column = vehicle.position().column();

        // Először a jármű kezdőmezőjét ellenőrizzük.
        if (row >= board.rows() || column >= board.columns()) {
            throw new IllegalArgumentException(
                    "A jármű kezdőmezője a táblán kívül van: " + vehicle.id());
        }

        // Megnézzük, hány mező áll rendelkezésre a jármű tengelye mentén.
        int available;
        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            available = board.columns() - column;
        } else {
            available = board.rows() - row;
        }

        if (vehicle.length() > available) {
            throw new IllegalArgumentException(
                    "A jármű túlnyúlik a tábla szélén: " + vehicle.id());
        }
    }
}