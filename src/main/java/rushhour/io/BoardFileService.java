package rushhour.io;

import rushhour.logic.BoardTextCodec;
import rushhour.model.Board;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

// A pályák UTF-8 kódolású szövegfájlból történő betöltését és mentését végzi.
public class BoardFileService {

    private final BoardTextCodec codec = new BoardTextCodec();

    public Board load(Path path) throws IOException {
        Objects.requireNonNull(path, "A fájl elérési útjának megadása kötelező.");

        // A fájl tartalmát a már tesztelt átalakító értelmezi és ellenőrzi.
        String text = Files.readString(path, StandardCharsets.UTF_8);
        return codec.parse(text);
    }

    public void save(Path path, Board board) throws IOException {
        Objects.requireNonNull(path, "A fájl elérési útjának megadása kötelező.");

        // Először ellenőrzünk és alakítunk át, csak utána nyúlunk a fájlhoz.
        String text = codec.format(board);
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }
}