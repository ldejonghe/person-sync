package be.smals.nisssync.adapters;

import be.smals.nisssync.domain.PersonRow;
import be.smals.nisssync.ports.PersonRecordRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public final class JdbcPersonRecordRepository implements PersonRecordRepository {

    // Oracle-friendly pagination via ROWNUM
    private static final String FIND_SQL =
        "SELECT niss FROM person WHERE (first_name IS NULL OR last_name IS NULL) " +
        "AND niss IS NOT NULL AND ROWNUM <= ?";

    private static final String UPDATE_SQL =
        "UPDATE person SET first_name = ?, last_name = ?, updated_at = SYSTIMESTAMP WHERE niss = ?";

    private static final String ERROR_SQL =
        "UPDATE person SET last_error = ?, updated_at = SYSTIMESTAMP WHERE niss = ?";

    @Override
    public List<PersonRow> findRowsNeedingUpdate(Connection con, int batchSize) throws Exception {
        try (PreparedStatement ps = con.prepareStatement(FIND_SQL)) {
            ps.setInt(1, batchSize);
            try (ResultSet rs = ps.executeQuery()) {
                List<PersonRow> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new PersonRow(rs.getString(1)));
                }
                return out;
            }
        }
    }

    @Override
    public void updateNames(Connection con, String niss, String firstName, String lastName) throws Exception {
        try (PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, niss);
            int updated = ps.executeUpdate();
            if (updated != 1) {
                throw new IllegalStateException("Expected to update 1 row for niss=" + niss + ", but updated=" + updated);
            }
        }
    }

    @Override
    public void markError(Connection con, String niss, String message) throws Exception {
        try (PreparedStatement ps = con.prepareStatement(ERROR_SQL)) {
            String msg = message;
            if (msg != null && msg.length() > 4000) {
                msg = msg.substring(0, 4000);
            }
            ps.setString(1, msg);
            ps.setString(2, niss);
            ps.executeUpdate();
        }
    }
}
