CREATE TABLE IF NOT EXISTS people (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    birthday INTEGER NOT NULL
);

INSERT INTO people (id, name, birthday) VALUES (1, 'Ada Lovelace', -4861728000);
INSERT INTO people (id, name, birthday) VALUES (2, 'Alan Turing', -1815350400);
INSERT INTO people (id, name, birthday) VALUES (3, 'Grace Hopper', -1990137600);
INSERT INTO people (id, name, birthday) VALUES (4, 'Linus Torvalds', -345600);
INSERT INTO people (id, name, birthday) VALUES (5, 'Margaret Hamilton', -1053216000);
