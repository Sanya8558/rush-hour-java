package rushhour;

import rushhour.logic.BoardValidator;
import rushhour.logic.DefaultBoardFactory;
import rushhour.logic.ExitService;
import rushhour.logic.MoveService;
import rushhour.model.Board;
import rushhour.model.ExitResult;
import rushhour.model.Move;
import rushhour.ui.BoardRenderer;
import rushhour.logic.LegalActionService;
import rushhour.logic.RandomPlayer;
import rushhour.model.ExitAction;
import rushhour.model.GameAction;
import rushhour.io.BoardFileService;
import rushhour.io.ScoreRepository;
import rushhour.model.PlayerScore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;
import java.util.List;

// A konzolos parancsokat kezeli, és váltogatja az ember és a gép körét.
public class Game {

    // A technikai eseményeket a Logback konfigurációjában megadott fájlba írja.
    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final MoveService moveService = new MoveService();
    private final ExitService exitService = new ExitService();
    private final BoardRenderer renderer = new BoardRenderer();
    private final LegalActionService legalActionService = new LegalActionService();
    private final RandomPlayer randomPlayer;
    private final BoardFileService boardFileService = new BoardFileService();
    private final Path databaseFile;

    // Normál indításkor az eredményeket a projekt data mappájában tároljuk.
    public Game() {
        this(new RandomPlayer(), Path.of("data", "scores.db"));
    }

    // A tesztek saját gépi játékost és ideiglenes adatbázisútvonalat adhatnak meg.
    Game(RandomPlayer randomPlayer, Path databaseFile) {
        this.randomPlayer = java.util.Objects.requireNonNull(randomPlayer);
        this.databaseFile = java.util.Objects.requireNonNull(databaseFile);
    }

    // Normál indításkor a külső fájlból próbáljuk betölteni a kezdőpályát.
    public void start() {
        LOGGER.info("A játék elindult.");

        try {
            start(loadInitialBoard());
        } finally {
            LOGGER.info("A játék futása befejeződött.");
        }
    }

    // A tesztek közvetlenül megadhatják a kezdőpályát, külső fájl nélkül.
    void start(Board board) {
        new BoardValidator().validate(board);

        ScoreRepository scoreRepository;

        try {
            scoreRepository = new ScoreRepository(databaseFile);
        } catch (IOException | SQLException exception) {

            LOGGER.error("Az adatbázis nem nyitható meg: {}", databaseFile, exception);

            // Ha az eredménytárolás nem készíthető elő, érthető üzenettel leállunk.
            System.out.println("Az adatbázis nem nyitható meg: " + exception.getMessage());
            return;
        }

        System.out.println("Üdvözöllek a Rush Hour játékban!");
        System.out.println("A = ember, B = gép, a többi betű = mozgatható akadály.");
        System.out.println("Az ember kezd, majd felváltva következik a géppel.");
        System.out.println("Mindkét játékos bármelyik járművet mozgathatja.");
        printHelp();
        System.out.println(renderer.render(board));

        // Csak sikeres mozgatás után adjuk át a következő kört.
        boolean machineTurn = false;

        try (Scanner scanner = new Scanner(System.in)) {
            String playerName = readPlayerName(scanner);

            // Lezárt bemenetnél név nélkül nem indítjuk el a játékmenetet.
            if (playerName == null) {
                return;
            }

            System.out.println("Játékos: " + playerName + " (A), ellenfél: Gép (B).");

            while (true) {

                if (machineTurn) {
                    Optional<GameAction> selected = randomPlayer.chooseAction(board);

                    // Ha nincs szabályos művelet, egyik játékos sem tud továbblépni.
                    if (selected.isEmpty()) {
                        System.out.println("Nincs szabályos művelet. A játék döntetlen.");
                        return;
                    }

                    GameAction action = selected.orElseThrow();

                    if (action instanceof ExitAction exitAction) {
                        System.out.println("A gép parancsa: exit " + exitAction.vehicleId());
                        ExitResult result = exitService.exit(board, exitAction.vehicleId());
                        printWinner(result, playerName, scoreRepository);
                        return;
                    }

                    if (action instanceof Move move) {
                        System.out.println(
                                "A gép parancsa: " + move.vehicleId() + " " + move.distance());
                        board = moveService.move(board, move);
                        System.out.println(renderer.render(board));
                    }

                    // Egyetlen gépi művelet után ismét az ember következik.
                    machineTurn = false;
                    continue;
                }

                // A szabályos műveletek mindkét játékos számára azonosak.
                if (legalActionService.findActions(board).isEmpty()) {
                    System.out.println("Nincs szabályos művelet. A játék döntetlen.");
                    return;
                }
                System.out.print("Parancs> ");

                // A bemenet megszűnésekor is szabályosan befejezzük a programot.
                if (!scanner.hasNextLine()) {
                    System.out.println("A bemenet lezárult.");
                    return;
                }

                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                if (input.equalsIgnoreCase("quit")) {
                    System.out.println("Viszlát!");
                    return;
                }

                if (input.equalsIgnoreCase("help")) {
                    printHelp();
                    continue;
                }

                if (input.equalsIgnoreCase("board")) {
                    System.out.println(renderer.render(board));
                    continue;
                }

                if (input.equalsIgnoreCase("scores")) {
                    printHighScores(scoreRepository);

                    // A ranglista megtekintése nem adja át a kört a gépnek.
                    continue;
                }

                try {
                    // Csak a parancsot választjuk le; a fájlútvonal szóközt is tartalmazhat.
                    String[] parts = input.split("\\s+", 2);

                    if (parts.length != 2) {
                        throw new IllegalArgumentException(
                                "Két adatot adj meg, például: A 2, exit A vagy save boards/mentes.txt.");
                    }

                    if (parts[0].equalsIgnoreCase("save")) {
                        Path path = Path.of(parts[1]);
                        boardFileService.save(path, board);

                        LOGGER.info("Pálya elmentve: {}", path);

                        System.out.println("Pálya elmentve: " + path);

                        // A mentés nem adja át a kört a gépnek.
                        continue;
                    }

                    if (parts[0].equalsIgnoreCase("load")) {
                        Path path = Path.of(parts[1]);

                        // Az aktuális táblát csak sikeres beolvasás után cseréljük le.
                        Board loadedBoard = boardFileService.load(path);
                        board = loadedBoard;

                        LOGGER.info("Pálya betöltve: {}", path);

                        System.out.println("Pálya betöltve: " + path);
                        System.out.println(renderer.render(board));

                        // A betöltött pályán az ember folytatja a játékot.
                        continue;
                    }

                    if (parts[0].equalsIgnoreCase("exit")) {
                        char vehicleId = parseVehicleId(parts[1]);
                        ExitResult result = exitService.exit(board, vehicleId);

                        printWinner(result, playerName, scoreRepository);

                        // A végső táblán már nincs újabb lépés.
                        return;
                    }

                    char vehicleId = parseVehicleId(parts[0]);
                    int distance = parseDistance(parts[1]);

                    // Csak sikeres lépés után cseréljük le az aktuális táblát.
                    board = moveService.move(board, new Move(vehicleId, distance));
                    System.out.println(renderer.render(board));

                    // Tiltott lépésnél ide nem jutunk el, ezért az ember próbálkozhat újra.
                    machineTurn = true;

                } catch (IOException | IllegalArgumentException exception) {
                    // Hibás parancs, tiltott lépés vagy fájlhiba után folytathatjuk.
                    System.out.println("Hiba: " + exception.getMessage());
                }
            }
        }
    }

    // Hiányzó, olvashatatlan vagy hibás pályafájlnál a beégetett pályát használjuk.
    private Board loadInitialBoard() {
        Path path = Path.of("boards", "default.txt");

        try {
            Board board = boardFileService.load(path);
            LOGGER.info("Kezdőpálya betöltve: {}", path);
            System.out.println("Kezdőpálya betöltve: " + path);
            return board;
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.warn("A kezdőpálya nem tölthető be, beégetett pályát használunk: {}",
                    path, exception);
            System.out.println("A kezdőpálya nem tölthető be: " + exception.getMessage());
            System.out.println("A beégetett alapértelmezett pályával indulunk.");
            return new DefaultBoardFactory().create();
        }
    }

    // Érvényes nevet kérünk; a Gép nevet az automatikus ellenfélnek tartjuk fenn.
    private String readPlayerName(Scanner scanner) {
        while (true) {
            System.out.print("Játékos neve> ");

            if (!scanner.hasNextLine()) {
                System.out.println("A bemenet lezárult.");
                return null;
            }

            String name = scanner.nextLine().strip();

            if (name.isEmpty()) {
                System.out.println("A játékos neve nem lehet üres.");
                continue;
            }

            if (name.equalsIgnoreCase("Gép")) {
                System.out.println("A Gép név foglalt. Válassz másik nevet.");
                continue;
            }

            return name;
        }
    }

    // A kivezetett céljármű tulajdonosát hirdetjük ki, és rögzítjük a győzelmét.
    private void printWinner(
            ExitResult result, String playerName, ScoreRepository scoreRepository) {
        System.out.println(renderer.render(result.board()));

        String winner = result.winnerId() == 'A' ? playerName : "Gép";
        System.out.println(winner + " nyert!");

        try {
            scoreRepository.recordWin(winner);

            // Sikeres mentést csak az adatbázis-művelet befejezése után naplózunk.
            LOGGER.info("Győzelem elmentve, céljármű: {}", result.winnerId());
            System.out.println("A győzelmet elmentettük.");
        } catch (SQLException exception) {
            // A meccs véget ért akkor is, ha az eredmény mentése nem sikerült.
            LOGGER.error("A győzelem adatbázisos mentése sikertelen.", exception);
            System.out.println("A győzelem mentése nem sikerült: " + exception.getMessage());
        }
    }

    // Kisbetűs járműazonosítót is elfogadunk, de csak egyetlen betűt.
    private char parseVehicleId(String text) {
        if (text.length() != 1) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója egyetlen A–Z közötti betű legyen.");
        }

        char id = Character.toUpperCase(text.charAt(0));

        if (id < 'A' || id > 'Z') {
            throw new IllegalArgumentException(
                    "A jármű azonosítója egyetlen A–Z közötti betű legyen.");
        }

        return id;
    }

    // A nem egész vagy túl nagy számot érthető hibaüzenettel utasítjuk el.
    private int parseDistance(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "A távolság a megengedett int tartományba eső egész szám legyen.");
        }
    }

    // Az adatbázis által rendezett eredményeket jeleníti meg.
    private void printHighScores(ScoreRepository scoreRepository) {
        try {
            List<PlayerScore> scores = scoreRepository.findHighScores();

            System.out.println("Ranglista:");

            if (scores.isEmpty()) {
                System.out.println("Még nincs mentett győzelem.");
                return;
            }

            int place = 1;

            for (PlayerScore score : scores) {
                System.out.println(
                        place + ". " + score.playerName() + " - "
                                + score.wins() + " győzelem");
                place++;
            }
        } catch (SQLException exception) {

            LOGGER.error("A ranglista lekérdezése sikertelen.", exception);

            System.out.println("A ranglista nem olvasható: " + exception.getMessage());
        }
    }

    // Az aktuálisan támogatott parancsok rövid magyarázata.
    private void printHelp() {
        System.out.println("Parancsok:");
        System.out.println("  A 2     - jármű mozgatása a saját tengelye mentén");
        System.out.println("  C -1    - negatív irányú mozgatás");
        System.out.println("  exit A  - céljármű teljes kivezetése a saját kijáratán");
        System.out.println("  board   - a tábla ismételt megjelenítése");
        System.out.println("  scores  - a mentett győzelmek ranglistája");
        System.out.println("  help    - súgó");
        System.out.println("  quit    - kilépés");
        System.out.println("Pozitív távolság: jobbra/lefelé; negatív: balra/felfelé.");
        System.out.println("  save boards/mentes.txt - az aktuális pálya mentése");
        System.out.println("  load boards/mentes.txt - pálya betöltése, az ember következik");
    }
}