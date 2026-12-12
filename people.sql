CREATE TABLE IF NOT EXISTS people (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    birthday INTEGER NOT NULL
);

INSERT INTO people (id, name, birthday) VALUES (1, 'Edsger Dijkstra', -1251072000);
INSERT INTO people (id, name, birthday) VALUES (2, 'Donald Knuth', -1009065600);
INSERT INTO people (id, name, birthday) VALUES (3, 'Tim Berners-Lee', -459734400);
