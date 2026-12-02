package rushhour.model;

import java.util.Objects;

// A folytatható játékállás: pálya, emberi játékos neve és következő kör.
// A fájlkezelő ezt menti és tölti majd vissza,
// a Game pedig ezek alapján állítja vissza a játékmenetet.
public record GameState(Board board, String playerName, Turn turn) {

    public GameState {
        Objects.requireNonNull(board, "A tábla megadása kötelező.");
        Objects.requireNonNull(playerName, "A játékos neve kötelező.");
        Objects.requireNonNull(turn, "A következő játékos megadása kötelező.");

        // A szélső szóközöket eltávolítjuk, a néven belülieket megtartjuk.
        playerName = playerName.strip();

        if (playerName.isEmpty()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres.");
        }

        // A mentésben is az ember nevét tároljuk; a Gép az ellenfél neve.
        if (playerName.equalsIgnoreCase("Gép")) {
            throw new IllegalArgumentException("A Gép név az ellenfél számára fenntartott.");
        }

        // A konzolon is egyetlen sorban adjuk meg a nevet.
        if (playerName.contains("\n") || playerName.contains("\r")) {
            throw new IllegalArgumentException("A játékos neve nem tartalmazhat sortörést.");
        }
    }
}