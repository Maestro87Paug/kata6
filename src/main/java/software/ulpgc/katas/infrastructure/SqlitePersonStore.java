package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlitePersonStore implements PersonStore {
    private static final String SELECT_ALL = "SELECT id, name, birthday FROM people ORDER BY id";
    private static final String SELECT_BY_ID = "SELECT id, name, birthday FROM people WHERE id = ?";
    private static final String ADD_PERSON = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                birthday = excluded.birthday
            """;

    private final Connection connection;

    public static PersonStore createWith(File file) throws SQLException {
        if (!file.isFile()) {
            throw new SQLException("No existe la base de datos " + file.getAbsolutePath());
        }
        return new SqlitePersonStore(file);
    }

    private SqlitePersonStore(File file) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
    }

    @Override
    public Optional<Person> load(int id) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setInt(1, id);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(personIn(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo cargar la persona " + id, e);
        }
    }

    @Override
    public List<Person> loadAll() {
        try (Statement statement = connection.createStatement();
             ResultSet cursor = statement.executeQuery(SELECT_ALL)) {
            List<Person> people = new ArrayList<>();
            while (cursor.next()) {
                people.add(personIn(cursor));
            }
            return people;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron cargar las personas", e);
        }
    }

    @Override
    public void add(Person person) {
        add(List.of(person));
    }

    @Override
    public void add(List<Person> people) {
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(ADD_PERSON)) {
                for (Person person : people) {
                    bind(statement, person);
                    statement.addBatch();
                }
                statement.executeBatch();
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("No se pudieron guardar las personas", e);
        } finally {
            resetAutoCommit();
        }
    }

    private void bind(PreparedStatement statement, Person person) throws SQLException {
        statement.setInt(1, person.id());
        statement.setString(2, person.name());
        statement.setLong(3, person.birthday().getEpochSecond());
    }

    private Person personIn(ResultSet cursor) throws SQLException {
        return new Person(
                cursor.getInt("id"),
                cursor.getString("name"),
                Instant.ofEpochSecond(cursor.getLong("birthday")));
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo deshacer la transacción", e);
        }
    }

    private void resetAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo restaurar el modo autocommit", e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new IOException("No se pudo cerrar la base de datos", e);
        }
    }
}
