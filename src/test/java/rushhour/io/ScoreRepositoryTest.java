package rushhour.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.PlayerScore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A győzelmek tárolását valódi, ideiglenes SQLite-adatbázisban ellenőrzi.
class ScoreRepositoryTest {

    @TempDir
    Path directory;

    @Test
    void createsDatabaseAndMissingDirectories() throws IOException, SQLException {
        Path file = directory.resolve("adatok").resolve("eredmenyek.db");

        ScoreRepository repository = new ScoreRepository(file);

        assertTrue(Files.isRegularFile(file));
        assertTrue(repository.findHighScores().isEmpty());
    }

    @Test
    void recordsFirstWin() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        repository.recordWin("Sándor");

        assertEquals(
                List.of(new PlayerScore("Sándor", 1)),
                repository.findHighScores());
    }

    @Test
    void incrementsExistingPlayersWins() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        repository.recordWin("Sándor");
        repository.recordWin("Sándor");
        repository.recordWin("Sándor");

        assertEquals(
                List.of(new PlayerScore("Sándor", 3)),
                repository.findHighScores());
    }

    @Test
    void sortsByWinsThenByName() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        // Az adatokat szándékosan nem a várt ranglista sorrendjében mentjük.
        repository.recordWin("Bela");
        repository.recordWin("Cecil");
        repository.recordWin("Anna");
        repository.recordWin("Cecil");

        assertEquals(
                List.of(
                        new PlayerScore("Cecil", 2),
                        new PlayerScore("Anna", 1),
                        new PlayerScore("Bela", 1)),
                repository.findHighScores());
    }

    @Test
    void preservesScoresWhenRepositoryIsReopened() throws IOException, SQLException {
        Path file = directory.resolve("tartos.db");
        ScoreRepository first = new ScoreRepository(file);
        first.recordWin("Sándor");

        // Ugyanazt a fájlt új objektummal nyitjuk meg: az adatnak meg kell maradnia.
        ScoreRepository reopened = new ScoreRepository(file);

        assertEquals(
                List.of(new PlayerScore("Sándor", 1)),
                reopened.findHighScores());

        reopened.recordWin("Sándor");

        assertEquals(
                List.of(new PlayerScore("Sándor", 2)),
                first.findHighScores());
    }

    @Test
    void trimsSurroundingWhitespaceInNames() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        repository.recordWin("  Sándor  ");
        repository.recordWin("Sándor");

        assertEquals(
                List.of(new PlayerScore("Sándor", 2)),
                repository.findHighScores());
    }

    @Test
    void treatsDifferentLetterCasesAsSeparateNames() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        repository.recordWin("Anna");
        repository.recordWin("anna");

        assertEquals(
                List.of(new PlayerScore("Anna", 1), new PlayerScore("anna", 1)),
                repository.findHighScores());
    }

    @Test
    void storesSqlLikeNameAsOrdinaryText() throws IOException, SQLException {
        ScoreRepository repository = createRepository();
        String unusualName = "O'Brien'); DROP TABLE player_scores; --";

        // A név SQL-re hasonlító része is adat marad, nem végrehajtandó parancs.
        repository.recordWin(unusualName);
        repository.recordWin(unusualName);

        assertEquals(
                List.of(new PlayerScore(unusualName, 2)),
                repository.findHighScores());
    }

    @Test
    void returnsUnmodifiableScores() throws IOException, SQLException {
        ScoreRepository repository = createRepository();
        repository.recordWin("Sándor");

        List<PlayerScore> scores = repository.findHighScores();

        assertThrows(
                UnsupportedOperationException.class,
                () -> scores.add(new PlayerScore("Másik", 1)));
    }

    @Test
    void rejectsBlankNameWithoutSavingIt() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("   "));
        assertTrue(repository.findHighScores().isEmpty());
    }

    @Test
    void rejectsMissingNameWithoutSavingIt() throws IOException, SQLException {
        ScoreRepository repository = createRepository();

        assertThrows(NullPointerException.class, () -> repository.recordWin(null));
        assertTrue(repository.findHighScores().isEmpty());
    }

    @Test
    void rejectsMissingDatabasePath() {
        assertThrows(NullPointerException.class, () -> new ScoreRepository(null));
    }

    @Test
    void rejectsParentPathThatIsAFile() throws IOException {
        Path parentFile = directory.resolve("nem-mappa");
        Files.writeString(parentFile, "Ez fájl, nem könyvtár.");

        assertThrows(
                IOException.class,
                () -> new ScoreRepository(parentFile.resolve("eredmenyek.db")));
    }

    // Minden teszt saját ideiglenes adatbázist használ.
    private ScoreRepository createRepository() throws IOException, SQLException {
        return new ScoreRepository(directory.resolve("eredmenyek.db"));
    }
}