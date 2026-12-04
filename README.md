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

## Building a report

The report template lives one directory above this repository, so the compile root is the parent directory:

```bash
typst compile --root .. jobsheet/jobsheet11/reports/jobsheet11.typ jobsheet/jobsheet11/reports/jobsheet11.pdf
```

## Known limitations

- JDBC driver jars are not committed; download them per machine.
- Screenshots are taken manually, so the report images are not reproducible from the source alone.
