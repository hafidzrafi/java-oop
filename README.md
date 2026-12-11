# Object Oriented Programming

Lab work for Object Oriented Programming, semester 3, Polinema Informatics Engineering. Java exercises, lab reports in Typst, and lecture slides, one directory per jobsheet.

## Requirements

- JDK 17 or newer (`javac`, `java`)
- Typst (`typst compile`) for the reports
- A JDBC driver jar in the jobsheet `lib/` directory when the exercise talks to a database

## Running an exercise

From the repository root:

```bash
javac -d out jobsheet/jobsheet11/src/*.java
java -cp out jobsheet.jobsheet11.src.Main
```

Each jobsheet declares its package to match its directory, so the class is always addressed by its fully qualified name.

Exercises that talk to a database also need the driver on the classpath. Jobsheet 14 uses SQLite:

```bash
javac -d out -cp jobsheet/jobsheet14/lib/sqlite-jdbc-3.54.1.0.jar \
    $(find jobsheet/jobsheet14/src -name '*.java')
java --enable-native-access=ALL-UNNAMED \
    -cp "jobsheet/jobsheet14/lib/sqlite-jdbc-3.54.1.0.jar:out" \
    jobsheet.jobsheet14.src.experiments.frontend.TestBackend
```

The flag only silences the native-access warning that sqlite-jdbc triggers on JDK 24 and newer. The database is created from `jobsheet/jobsheet14/db/schema.sql`; recreate it the same way if it goes missing.

Both commands also work from `jobsheet/jobsheet14`, with `lib/sqlite-jdbc-3.54.1.0.jar:../../out` as the classpath. The database path is resolved against whichever of the two directories you start in.

## Building a report

The report template lives one directory above this repository, so the compile root is the parent directory:

```bash
typst compile --root .. jobsheet/jobsheet11/reports/jobsheet11.typ jobsheet/jobsheet11/reports/jobsheet11.pdf
```

## Known limitations

- JDBC driver jars are not committed; download them per machine.
- Screenshots are taken manually, so the report images are not reproducible from the source alone.
