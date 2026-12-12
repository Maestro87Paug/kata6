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
                new Person(1, "Ada Lovelace", Instant.ofEpochSecond(-4861728000L)),
                new Person(2, "Alan Turing", Instant.ofEpochSecond(-1815350400L)),
                new Person(3, "Grace Hopper", Instant.ofEpochSecond(-1990137600L)),
                new Person(4, "Linus Torvalds", Instant.ofEpochSecond(-345600L)),
                new Person(5, "Margaret Hamilton", Instant.ofEpochSecond(-1053216000L))));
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
