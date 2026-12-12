package software.ulpgc.katas;

import software.ulpgc.katas.application.PeopleReport;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infrastructure.MemoryPersonStore;
import software.ulpgc.katas.infrastructure.SqlitePersonStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class Main {
    private static final File DATABASE = new File("people.db");

    static void main(String[] args) {
        try (PersonStore store = storeFor(args)) {
            PeopleReport report = new PeopleReport(store);
            System.out.println(args.length > 1 ? report.byId(Integer.parseInt(args[1])) : report.all());
        } catch (NumberFormatException e) {
            System.err.println("Error: el id debe ser un número entero");
        } catch (SQLException | IOException | RuntimeException e) {
            System.err.println("Error: " + messageOf(e));
        }
    }

    private static PersonStore storeFor(String[] args) throws SQLException {
        String adapter = args.length > 0 ? args[0] : "sqlite";
        return switch (adapter) {
            case "sqlite" -> SqlitePersonStore.createWith(DATABASE);
            case "memory" -> MemoryPersonStore.withSamplePeople();
            default -> throw new IllegalArgumentException("Adaptador desconocido: " + adapter + " (usa sqlite o memory)");
        };
    }

    private static String messageOf(Exception e) {
        return e.getCause() == null ? e.getMessage() : e.getMessage() + " (" + e.getCause().getMessage() + ")";
    }
}
