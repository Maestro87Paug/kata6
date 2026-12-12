package software.ulpgc.katas.application;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

public class PeopleReport {
    private final PersonStore store;

    public PeopleReport(PersonStore store) {
        this.store = store;
    }

    public String all() {
        List<Person> people = store.loadAll();
        return "Personas: " + people.size() + "\n" + people.stream()
                .map(this::line)
                .collect(Collectors.joining("\n"));
    }

    public String byId(int id) {
        return store.load(id)
                .map(this::line)
                .orElse("No existe ninguna persona con id " + id);
    }

    private String line(Person person) {
        LocalDate birthday = LocalDate.ofInstant(person.birthday(), ZoneOffset.UTC);
        return person.id() + " | " + person.name() + " | " + birthday;
    }
}
