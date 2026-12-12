package software.ulpgc.katas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

final class TestDatabase {
    private static final Path SCRIPT = Path.of("people.sql");

    private TestDatabase() {
    }

    static Path createIn(Path folder) throws IOException, SQLException {
        Path database = folder.resolve("people.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath());
             Statement statement = connection.createStatement()) {
            for (String command : Files.readString(SCRIPT).split(";")) {
                if (!command.isBlank()) statement.execute(command);
            }
        }
        return database;
    }
}
