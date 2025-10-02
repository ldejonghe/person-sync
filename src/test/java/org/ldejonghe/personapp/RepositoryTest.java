package org.ldejonghe.personapp;

import be.smals.nisssync.adapters.JdbcPersonRecordRepository;
import be.smals.nisssync.ports.PersonRecordRepository;
import be.smals.nisssync.domain.PersonRow;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryTest {

    private static final String JDBC_URL =
            "jdbc:h2:mem:test;MODE=Oracle;DB_CLOSE_DELAY=-1"; // Oracle mode for ROWNUM + SYSTIMESTAMP

    private final PersonRecordRepository repository = new JdbcPersonRecordRepository();

    @Test
    void testUpdateNames() throws Exception {
        try (Connection con = DriverManager.getConnection(JDBC_URL)) {
            createSchema(con);

            // Seed a row with missing names
            try (Statement st = con.createStatement()) {
                st.execute("INSERT INTO person (niss, first_name, last_name, updated_at) " +
                           "VALUES ('123', NULL, NULL, SYSTIMESTAMP)");
            }

            // Exercise
            repository.updateNames(con, "123", "New", "Name");

            // Verify names updated
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT first_name, last_name, updated_at FROM person WHERE niss = ?")) {
                ps.setString(1, "123");
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next(), "Row for niss=123 should exist");
                    assertEquals("New", rs.getString(1));
                    assertEquals("Name", rs.getString(2));
                    assertNotNull(rs.getTimestamp(3), "updated_at should be set");
                }
            }
        }
    }

    @Test
    void testFindRowsNeedingUpdate_usesRownumLimit() throws Exception {
        try (Connection con = DriverManager.getConnection(JDBC_URL)) {
            createSchema(con);

            // Rows needing update: missing first or last name
            try (Statement st = con.createStatement()) {
                st.execute("INSERT INTO person (niss, first_name, last_name, updated_at) " +
                           "VALUES ('A', NULL, 'X', SYSTIMESTAMP)");
                st.execute("INSERT INTO person (niss, first_name, last_name, updated_at) " +
                           "VALUES ('B', 'Y', NULL, SYSTIMESTAMP)");
                st.execute("INSERT INTO person (niss, first_name, last_name, updated_at) " +
                           "VALUES ('C', NULL, NULL, SYSTIMESTAMP)");
                // Not needing update
                st.execute("INSERT INTO person (niss, first_name, last_name, updated_at) " +
                           "VALUES ('D', 'John', 'Doe', SYSTIMESTAMP)");
            }

            // Ask for 2 rows max (ROWNUM <= ?)
            List<PersonRow> rows = repository.findRowsNeedingUpdate(con, 2);
            assertNotNull(rows);
            assertEquals(2, rows.size(), "Should return at most the batch size (2)");
            assertTrue(rows.stream().allMatch(r ->
                    r.niss().equals("A") || r.niss().equals("B") || r.niss().equals("C")));
        }
    }

    @Test
    void testMarkError_setsLastErrorAndTimestamp() throws Exception {
        try (Connection con = DriverManager.getConnection(JDBC_URL)) {
            createSchema(con);

            // Seed a row
            try (Statement st = con.createStatement()) {
                st.execute("INSERT INTO person (niss, first_name, last_name, updated_at) " +
                           "VALUES ('999', 'Old', 'Name', SYSTIMESTAMP)");
            }

            // Exercise
            repository.markError(con, "999", "Boom!");

            // Verify
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT last_error, updated_at FROM person WHERE niss = ?")) {
                ps.setString(1, "999");
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Boom!", rs.getString(1));
                    assertNotNull(rs.getTimestamp(2), "updated_at should be set by markError");
                }
            }
        }
    }

    /** Creates the schema expected by JdbcPersonRecordRepository. */
    private static void createSchema(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS person (
                  niss        VARCHAR2(20) PRIMARY KEY,
                  first_name  VARCHAR2(100),
                  last_name   VARCHAR2(100),
                  updated_at  TIMESTAMP,
                  last_error  CLOB
                )
            """);
        }
    }
}
