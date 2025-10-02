# niss-sync (JDK 17, Maven)

Minimal program that:
- Reads rows from DB (JDBC PreparedStatements)
- For each `niss`, fetches authoritative person details via a technology-agnostic `PersonServiceClient` (SOAP impl provided)
- Updates DB with `first_name`, `last_name`
- Zero runtime dependencies (besides your JDBC driver)

## Build

```bash
mvn -q clean package
```

## Run

Set environment variables for DB and person service:

- `DB_URL` (e.g. `jdbc:oracle:thin:@//host:1521/ORCLPDB1`)
- `DB_USER`
- `DB_PASS`
- `BATCH_SIZE` (default: 50)
- `PERSON_ENDPOINT` (e.g. `https://example.org/people`)
- `PERSON_SOAP_ACTION` (e.g. `urn:GetPersonByNiss`)

```bash
java -jar target/niss-sync-1.0.0.jar
```

> Note: You must provide your JDBC driver on the JVM classpath if it is not in the system extensions (e.g., `-cp ojdbc11.jar:target/niss-sync-1.0.0.jar` and use `-jar` alternative with `-cp` if needed). Alternately, place the driver in the JDK's module path and run with `--add-modules` if using JPMS.

## SQL assumptions

Table `persons` has columns:
- `niss` (PK or unique)
- `first_name`
- `last_name`
- `updated_at` (timestamp)
- `last_error` (optional TEXT/VARCHAR2)

SQL uses `ROWNUM <= ?` to limit batch size (portable for Oracle). Adjust for your DB.

## Replace transport

`PersonServiceClient` is the goal-oriented port. Only the current adapter (`SoapPersonServiceClient`) is SOAP. You can add `RestPersonServiceClient` later without touching the service.
