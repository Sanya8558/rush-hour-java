package rushhour.model;

import java.util.Objects;

// A sikeres kivezetés eredménye: a végső tábla és a nyertes céljármű azonosítója.
public record ExitResult(Board board, char winnerId) {

    public ExitResult {
        Objects.requireNonNull(board, "A végső tábla megadása kötelező.");

        if (winnerId != 'A' && winnerId != 'B') {
            throw new IllegalArgumentException(
                    "Csak az A vagy B céljármű tulajdonosa nyerhet.");
        }
    }
}