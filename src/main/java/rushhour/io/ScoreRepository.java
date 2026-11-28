package rushhour.io;

import rushhour.model.PlayerScore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// A játékosok győzelmeit SQLite-adatbázisban tárolja és ranglistaként lekéri.
public class ScoreRepository {

    private final String databaseUrl;

    public ScoreRepository(Path databaseFile) throws IOException, SQLException {
        Objects.requireNonNull(databaseFile, "Az adatbázis fájljának megadása kötelező.");

        Path absolutePath = databaseFile.toAbsolutePath();

        // A hiányzó szülőmappákat létrehozzuk az adatbázis megnyitása előtt.
        Files.createDirectories(absolutePath.getParent());
        databaseUrl = "jdbc:sqlite:" + absolutePath;

        initialize();
    }

    // A tábla csak akkor jön létre, ha még nem létezik; a korábbi adatok megmaradnak.
    private void initialize() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS player_scores (
                    player_name TEXT PRIMARY KEY NOT NULL,
                    wins INTEGER NOT NULL CHECK (wins BETWEEN 0 AND 2147483647)
                )
                """;

        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public void recordWin(String playerName) throws SQLException {
        // A név ellenőrzését és a szélső szóközök levágását az adatmodell végzi.
        String normalizedName = new PlayerScore(playerName, 0).playerName();

        String sql = """
                INSERT INTO player_scores (player_name, wins)
                VALUES (?, 1)
                ON CONFLICT(player_name)
                DO UPDATE SET wins = player_scores.wins + 1
                """;

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // A név adatként kerül az SQL-be, nem a parancs szövegéhez fűzzük hozzá.
            statement.setString(1, normalizedName);
            statement.executeUpdate();
        }
    }

    public List<PlayerScore> findHighScores() throws SQLException {
        String sql = """
                SELECT player_name, wins
                FROM player_scores
                ORDER BY wins DESC, player_name ASC
                """;

        List<PlayerScore> scores = new ArrayList<>();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            // Az adatbázis sorait a program saját adatmodelljére alakítjuk.
            while (results.next()) {
                scores.add(new PlayerScore(
                        results.getString("player_name"),
                        results.getInt("wins")));
            }
        }

        return List.copyOf(scores);
    }

    // Minden művelet saját kapcsolatot nyit, amelyet a try blokk automatikusan lezár.
    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }
}