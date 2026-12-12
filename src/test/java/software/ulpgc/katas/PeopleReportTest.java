package software.ulpgc.katas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.application.PeopleReport;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infrastructure.MemoryPersonStore;
import software.ulpgc.katas.infrastructure.SqlitePersonStore;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeopleReportTest {
    @TempDir
    Path folder;

    @Test
    void sqliteAndMemoryGiveTheSameReport() throws Exception {
        try (PersonStore sqlite = SqlitePersonStore.createWith(TestDatabase.createIn(folder).toFile());
             PersonStore memory = MemoryPersonStore.withSamplePeople()) {
            PeopleReport fromSqlite = new PeopleReport(sqlite);
            PeopleReport fromMemory = new PeopleReport(memory);
            assertEquals(fromMemory.all(), fromSqlite.all());
            assertEquals(fromMemory.byId(1), fromSqlite.byId(1));
        }
    }

    @Test
    void reportStartsWithTheNumberOfPeople() {
        PersonStore memory = MemoryPersonStore.withSamplePeople();
        String report = new PeopleReport(memory).all();
        assertTrue(report.startsWith("Personas: " + memory.loadAll().size() + "\n"));
    }

    @Test
    void unknownIdIsReported() {
        PeopleReport report = new PeopleReport(MemoryPersonStore.withSamplePeople());
        assertEquals("No existe ninguna persona con id 99", report.byId(99));
    }
}
