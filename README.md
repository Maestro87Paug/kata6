# Kata 6 · Persistencia con SQLite

La aplicación lee personas de una base SQLite y muestra un resumen por consola. La lectura pasa por la interfaz `PersonStore`, que hace de puerto de salida. `SqlitePersonStore` es el adaptador de SQLite y `MemoryPersonStore` es un adaptador en memoria con los mismos datos. El caso de uso `PeopleReport` solo conoce el puerto, así que funciona igual con los dos adaptadores.

## Compilar y ejecutar

Hace falta JDK 26 y Maven 3.9. Desde la raíz del repositorio:

```sh
mvn package
java -jar target/kata6-1.0-SNAPSHOT.jar             # SQLite, todas las personas
java -jar target/kata6-1.0-SNAPSHOT.jar sqlite 2    # SQLite, persona con id 2
java -jar target/kata6-1.0-SNAPSHOT.jar memory      # adaptador en memoria
java -jar target/kata6-1.0-SNAPSHOT.jar memory 2
```

`mvn package` también ejecuta los tests. La aplicación lee `people.db` de la carpeta desde la que se ejecuta, que es la raíz del repositorio. Desde IntelliJ se puede ejecutar `Main` con los mismos argumentos.

Salida esperada:

```text
Personas: 5
1 | Ada Lovelace | 1815-12-10
2 | Alan Turing | 1912-06-23
3 | Grace Hopper | 1906-12-09
4 | Linus Torvalds | 1969-12-28
5 | Margaret Hamilton | 1936-08-17
```

## Base de datos

`people.db` está incluida en el repositorio. Se creó con el script [people.sql](people.sql), que define la tabla `people (id, name, birthday)` e inserta cinco filas. La fecha de nacimiento se guarda como segundos Unix. Para volver a crearla se puede ejecutar el script con cualquier cliente SQLite, por ejemplo `sqlite3 people.db < people.sql` o la pestaña Database de IntelliJ.

## Dependencias

| Dependencia | Versión | Uso |
| --- | --- | --- |
| `org.xerial:sqlite-jdbc` | 3.54.1.0 | Driver JDBC de SQLite |
| `com.mysql:mysql-connector-j` | 26.10.0 | Driver del adaptador MySQL del proyecto base |
| `com.google.code.gson:gson` | 2.15.0 | JSON del adaptador `RandomPersonStore` |
| `org.junit.jupiter:junit-jupiter` | 5.12.2 | Tests |

Maven Shade genera un JAR ejecutable con todas las dependencias.

## Estructura

| Clase | Papel |
| --- | --- |
| `architecture/Person` | Entidad del dominio. No sabe nada de JDBC. |
| `architecture/PersonStore` | Puerto de salida: `load(id)`, `loadAll()`, `add(...)` y `close()`. |
| `application/PeopleReport` | Caso de uso. Recibe un `PersonStore` y genera el resumen. |
| `infrastructure/SqlitePersonStore` | Adaptador SQLite: conexión, consultas, mapeo de filas y errores. |
| `infrastructure/MemoryPersonStore` | Adaptador en memoria con los mismos datos que `people.sql`. |
| `infrastructure/MySqlPersonStore`, `RandomPersonStore` | Adaptadores del proyecto base (MySQL y API remota). No se usan en esta entrega. |
| `Main` | Elige el adaptador según el primer argumento y muestra el resumen. |

En `SqlitePersonStore`:

- **Conexión:** `createWith(file)` comprueba que el fichero existe antes de conectar. Sin esa comprobación, SQLite crearía una base vacía sin avisar.
- **Consultas:** la consulta por id usa `PreparedStatement` con un parámetro (`WHERE id = ?`), sin concatenar valores en el SQL.
- **Mapeo:** `personIn(cursor)` convierte cada fila en un `Person`. El `ResultSet` no sale del adaptador.
- **Errores:** cada `SQLException` se envuelve con un mensaje que explica qué operación falló y conserva la causa. Los fallos no se esconden devolviendo listas vacías.
- **Recursos:** `Statement`, `PreparedStatement` y `ResultSet` se cierran con try-with-resources. `Main` cierra el puerto de la misma forma.

Para sustituir SQLite por otro almacenamiento basta con escribir otra clase que implemente `PersonStore` y crearla en `Main.storeFor`. `PeopleReport` y `Person` no cambian.

## Verificación

`mvn package` ejecuta 10 tests:

- `SqlitePersonStoreTest` (7):
  - carga todas las personas y una por id;
  - un id inexistente devuelve vacío;
  - guarda y actualiza una persona y lo comprueba al reabrir la base;
  - una base inexistente da error y no se crea;
  - una base sin la tabla da un error con mensaje;
  - la `people.db` incluida coincide con el script.
- `PeopleReportTest` (3):
  - SQLite y memoria producen exactamente el mismo resumen;
  - el resumen empieza con el número de personas;
  - un id inexistente se indica en el resumen.

Comprobaciones manuales con el JAR:

| Comando | Resultado |
| --- | --- |
| `java -jar target/kata6-1.0-SNAPSHOT.jar` | Las 5 personas desde SQLite |
| `java -jar target/kata6-1.0-SNAPSHOT.jar memory` | La misma salida desde memoria |
| `java -jar target/kata6-1.0-SNAPSHOT.jar sqlite 2` | `2 \| Alan Turing \| 1912-06-23` |
| `java -jar target/kata6-1.0-SNAPSHOT.jar sqlite 99` | `No existe ninguna persona con id 99` |
| `java -jar target/kata6-1.0-SNAPSHOT.jar sqlite dos` | `Error: el id debe ser un número entero` |
| Renombrar `people.db` y ejecutar | `Error: No existe la base de datos .../people.db`, y no se crea ninguna base nueva |

## Repeticiones

La kata se repitió tres veces desde el mismo punto de partida, el commit `create project` con el código del profesor. Cada repetición está en su rama y sigue la misma secuencia de commits: script y base, adaptador SQLite, adaptador en memoria, caso de uso, `pom.xml`, `Main` y tests.

| Rama | Variación |
| --- | --- |
| `repeticion-1` | Tres personas: Ada Lovelace, Alan Turing y Grace Hopper |
| `repeticion-2` | Otras tres personas: Edsger Dijkstra, Donald Knuth y Tim Berners-Lee |
| `repeticion-3` | Cuatro personas: las de la repetición 1 más Linus Torvalds |
| `develop` / `master` | Versión final con cinco personas |

En todas las ramas pasan los 10 tests y se comprobaron los mismos casos manuales.

## Vídeo

Pendiente de añadir el enlace (máximo 7 minutos).
