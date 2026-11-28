package rushhour.model;

import java.util.Objects;

// A ranglista egy sora: a játékos neve és győzelmeinek száma.
public record PlayerScore(String playerName, int wins) {

    public PlayerScore {
        Objects.requireNonNull(playerName, "A játékos neve kötelező.");

        // A név elején és végén lévő véletlen szóközöket eltávolítjuk.
        playerName = playerName.strip();

        if (playerName.isEmpty()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres.");
        }

        if (wins < 0) {
            throw new IllegalArgumentException(
                    "A győzelmek száma nem lehet negatív.");
        }
    }
}