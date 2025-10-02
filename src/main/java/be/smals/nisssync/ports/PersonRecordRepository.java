package be.smals.nisssync.ports;

import be.smals.nisssync.domain.PersonRow;
import java.sql.Connection;
import java.util.List;

public interface PersonRecordRepository {
    List<PersonRow> findRowsNeedingUpdate(Connection con, int batchSize) throws Exception;
    void updateNames(Connection con, String niss, String firstName, String lastName) throws Exception;
    void markError(Connection con, String niss, String message) throws Exception;
}
