package rushhour.io;

import rushhour.logic.BoardTextCodec;
import rushhour.model.Board;
import rushhour.model.GameState;
import rushhour.model.Turn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

// A teljes játékállást menti: pálya, játékosnév és következő kör.
// A régi, csak pályát tartalmazó fájlokat is be tudja tölteni.
public class GameStateFileService {

    // A fejléc megkülönbözteti a játékmentést az egyszerű pályafájltól.
    // Az 1 a mentési formátum verziója.
    private static final String HEADER = "RUSH_HOUR_SAVE 1";

    private final BoardTextCodec codec = new BoardTextCodec();

    public void save(Path path, GameState state) throws IOException {
        Objects.requireNonNull(path, "A fájl elérési útja kötelező.");
        Objects.requireNonNull(state, "A játékállás megadása kötelező.");

        // Előbb ellenőrizzük és szöveggé alakítjuk a pályát.
        // Hibás pálya miatt így nem írjuk felül a meglévő fájlt.
        String boardText = codec.format(state.board());

        // A játékos neve a PLAYER utáni teljes szöveg lehet,
        // ezért a néven belüli szóközök is megmaradnak.
        String text = HEADER + "\n"
                + "PLAYER " + state.playerName() + "\n"
                + "TURN " + state.turn().name() + "\n"
                + boardText;

        // A szülőmappának léteznie kell.
        // A meglévő célfájlt felülírjuk.
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }

    public GameState load(Path path, String currentPlayerName) throws IOException {
        Objects.requireNonNull(path, "A fájl elérési útja kötelező.");

        String text = Files.readString(path, StandardCharsets.UTF_8);

        // A régi pályafájlban nincs játékosnév és kör.
        // Ilyenkor megtartjuk a jelenlegi nevet, és az ember következik.
        if (!text.startsWith("RUSH_HOUR_SAVE")) {
            Board board = codec.parse(text);
            return new GameState(board, currentPlayerName, Turn.HUMAN);
        }

        // Legfeljebb négy részre bontunk:
        // fejléc, játékosnév, következő kör, teljes pályaleírás.
        // A negyedik részben megmarad a pálya összes további sora.
        String[] parts = text.split("\\R", 4);

        if (parts.length != 4 || !parts[0].equals(HEADER)) {
            throw new IllegalArgumentException("Hibás vagy nem támogatott játékmentés.");
        }

        if (!parts[1].startsWith("PLAYER ") || !parts[2].startsWith("TURN ")) {
            throw new IllegalArgumentException("Hiányzó játékosnév vagy köradat a mentésben.");
        }

        // Levágjuk a mezőneveket; a játékosnév belső szóközeit nem bontjuk fel.
        String playerName = parts[1].substring("PLAYER ".length());
        String turnText = parts[2].substring("TURN ".length());

        Turn turn;
        try {
            turn = Turn.valueOf(turnText);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "A következő kör HUMAN vagy MACHINE legyen.", exception);
        }

        // A pálya és a játékállás ellenőrzése is lefut.
        Board board = codec.parse(parts[3]);
        return new GameState(board, playerName, turn);
    }
}