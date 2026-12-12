package software.ulpgc.katas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infrastructure.MemoryPersonStore;
import software.ulpgc.katas.infrastructure.SqlitePersonStore;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SqlitePersonStoreTest {
    @TempDir
    Path folder;
    private File database;
    private final PersonStore expected = MemoryPersonStore.withSamplePeople();

    @BeforeEach
    void createDatabase() throws Exception {
        database = TestDatabase.createIn(folder).toFile();
    }

    @Test
    void loadsAllPeopleFromTheTable() throws Exception {
        try (PersonStore store = SqlitePersonStore.createWith(database)) {
            assertEquals(expected.loadAll(), store.loadAll());
        }
    }

    @Test
    void loadsOnePersonById() throws Exception {
        try (PersonStore store = SqlitePersonStore.createWith(database)) {
            assertEquals(expected.load(2), store.load(2));
        }
    }

    @Test
    void unknownIdIsEmpty() throws Exception {
        try (PersonStore store = SqlitePersonStore.createWith(database)) {
            assertEquals(Optional.empty(), store.load(99));
        }
    }

    @Test
    void addedPersonIsSavedAndUpdated() throws Exception {
        Person person = new Person(2, "Nombre cambiado", Instant.ofEpochSecond(0));
        try (PersonStore store = SqlitePersonStore.createWith(database)) {
            store.add(person);
        }
        try (PersonStore store = SqlitePersonStore.createWith(database)) {
            assertEquals(Optional.of(person), store.load(2));
            assertEquals(expected.loadAll().size(), store.loadAll().size());
        }
    }

    @Test
    void missingDatabaseFailsWithoutCreatingIt() {
        File missing = folder.resolve("missing.db").toFile();
        SQLException error = assertThrows(SQLException.class, () -> SqlitePersonStore.createWith(missing));
        assertTrue(error.getMessage().contains("No existe la base de datos"));
        assertFalse(missing.exists());
    }

    @Test
    void databaseWithoutTableFailsWithMessage() throws Exception {
        File empty = Files.createFile(folder.resolve("empty.db")).toFile();
        try (PersonStore store = SqlitePersonStore.createWith(empty)) {
            RuntimeException error = assertThrows(RuntimeException.class, store::loadAll);
            assertEquals("No se pudieron cargar las personas", error.getMessage());
            assertInstanceOf(SQLException.class, error.getCause());
        }
    }

    @Test
    void includedDatabaseMatchesTheScript() throws Exception {
        try (PersonStore store = SqlitePersonStore.createWith(new File("people.db"))) {
            assertEquals(expected.loadAll(), store.loadAll());
        }
    }
}
