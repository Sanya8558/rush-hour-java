package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Side;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// A pálya szöveges leírását és a Board objektumot alakítja át egymásba.
public class BoardTextCodec {

    private final BoardValidator validator = new BoardValidator();

    public Board parse(String text) {
        Objects.requireNonNull(text, "A pályaleírás megadása kötelező.");

        int rows = 0;
        int columns = 0;
        List<Vehicle> vehicles = new ArrayList<>();
        List<Exit> exits = new ArrayList<>();
        String[] lines = text.split("\\R");

        for (int index = 0; index < lines.length; index++) {
            String line = lines[index].trim();

            // Az üres sorok és a teljes soros megjegyzések nem tartalmaznak adatot.
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split("\\s+");

            try {
                if (rows == 0) {
                    // Az első adatsornak mindig a tábla méretét kell megadnia.
                    if (!parts[0].equals("BOARD")) {
                        throw new IllegalArgumentException(
                                "Az első adatsor BOARD legyen.");
                    }

                    requireFieldCount(parts, 3);
                    rows = parsePositive(parts[1]);
                    columns = parsePositive(parts[2]);
                    continue;
                }

                switch (parts[0]) {
                    case "VEHICLE" -> vehicles.add(parseVehicle(parts));
                    case "EXIT" -> exits.add(parseExit(parts));
                    default -> throw new IllegalArgumentException(
                            "Ismeretlen vagy ismételt sortípus: " + parts[0]);
                }
            } catch (IllegalArgumentException exception) {
                // A hibás sor számát is megadjuk, hogy könnyebb legyen javítani a fájlt.
                throw new IllegalArgumentException(
                        "Hibás pályaleírás a(z) " + (index + 1) + ". sorban: "
                                + exception.getMessage(), exception);
            }
        }

        if (rows == 0) {
            throw new IllegalArgumentException("Hiányzik a BOARD sor.");
        }

        // A helyes fájlformátum mellett a játékszabályoknak is teljesülniük kell.
        Board board = new Board(rows, columns, vehicles, exits);
        validator.validate(board);
        return board;
    }

    public String format(Board board) {
        // Csak szabályos, mindkét céljárművet tartalmazó pályát mentünk.
        validator.validate(board);

        StringBuilder text = new StringBuilder();
        text.append("BOARD ").append(board.rows())
                .append(' ').append(board.columns()).append('\n');

        for (Vehicle vehicle : board.vehicles()) {
            text.append("VEHICLE ").append(vehicle.id())
                    .append(' ').append(vehicle.orientation())
                    .append(' ').append(vehicle.length())
                    .append(' ').append(vehicle.position().row() + 1)
                    .append(' ').append(vehicle.position().column() + 1)
                    .append('\n');
        }

        for (Exit exit : board.exits()) {
            text.append("EXIT ").append(exit.vehicleId())
                    .append(' ').append(exit.side())
                    .append(' ').append(exit.index() + 1)
                    .append('\n');
        }

        return text.toString();
    }

    // A fájlban egytől induló koordinátákat a modellhez nullától indulóra váltjuk.
    private Vehicle parseVehicle(String[] parts) {
        requireFieldCount(parts, 6);

        char id = parseIdentifier(parts[1]);
        Orientation orientation = Orientation.valueOf(parts[2]);
        int length = parsePositive(parts[3]);
        int row = parsePositive(parts[4]) - 1;
        int column = parsePositive(parts[5]) - 1;

        return new Vehicle(id, orientation, length, new Position(row, column));
    }

    // Bal és jobb oldalon sorindexet, felül és alul oszlopindexet tárolunk.
    private Exit parseExit(String[] parts) {
        requireFieldCount(parts, 4);

        char id = parseIdentifier(parts[1]);
        Side side = Side.valueOf(parts[2]);
        int index = parsePositive(parts[3]) - 1;

        return new Exit(id, side, index);
    }

    // A hiányzó és a felesleges adatok egyaránt hibás sort jelentenek.
    private void requireFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(
                    "A sorban " + expected + " szóközzel elválasztott adat szükséges.");
        }
    }

    private char parseIdentifier(String text) {
        if (text.length() != 1 || text.charAt(0) < 'A' || text.charAt(0) > 'Z') {
            throw new IllegalArgumentException(
                    "A járműazonosító egyetlen nagy A–Z betű legyen.");
        }

        return text.charAt(0);
    }

    // A méretek, hosszúságok és a fájlbeli koordináták csak pozitívak lehetnek.
    private int parsePositive(String text) {
        int value;

        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "A megengedett int tartományba eső egész szám szükséges: " + text,
                    exception);
        }

        if (value < 1) {
            throw new IllegalArgumentException("Pozitív egész szám szükséges: " + text);
        }

        return value;
    }
}