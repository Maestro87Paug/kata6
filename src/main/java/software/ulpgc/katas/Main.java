package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infrastructure.MySqlPersonStore;
import software.ulpgc.katas.infrastructure.RandomPersonStore;

import java.io.IOException;
import java.sql.*;

public class Main {
    static void main() throws SQLException, IOException {
        try (PersonStore source = new RandomPersonStore(3);
             PersonStore target = new MySqlPersonStore("//localhost:3306/people", "user", "1234")) {
            target.add(source.loadAll());
            for (Person person : target.loadAll()) {
                System.out.println(person);
            }
        };
    }

}
