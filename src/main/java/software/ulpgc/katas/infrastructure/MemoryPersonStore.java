package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class MemoryPersonStore implements PersonStore {
    private final Map<Integer, Person> people = new TreeMap<>();

    public static PersonStore withSamplePeople() {
        MemoryPersonStore store = new MemoryPersonStore();
        store.add(List.of(
                new Person(1, "Edsger Dijkstra", Instant.ofEpochSecond(-1251072000L)),
                new Person(2, "Donald Knuth", Instant.ofEpochSecond(-1009065600L)),
                new Person(3, "Tim Berners-Lee", Instant.ofEpochSecond(-459734400L))));
        return store;
    }

    @Override
    public Optional<Person> load(int id) {
        return Optional.ofNullable(people.get(id));
    }

    @Override
    public List<Person> loadAll() {
        return List.copyOf(people.values());
    }

    @Override
    public void add(Person person) {
        people.put(person.id(), person);
    }

    @Override
    public void add(List<Person> people) {
        people.forEach(this::add);
    }

    @Override
    public void close() {
    }
}
