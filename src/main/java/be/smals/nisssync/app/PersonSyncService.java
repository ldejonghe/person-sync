package be.smals.nisssync.app;

import be.smals.nisssync.domain.PersonDetails;
import be.smals.nisssync.domain.PersonRow;
import be.smals.nisssync.ports.PersonRecordRepository;
import be.smals.nisssync.ports.PersonServiceClient;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

public final class PersonSyncService {

    private final Supplier<Connection> connectionFactory;
    private final PersonRecordRepository repository;
    private final PersonServiceClient personServiceClient;
    private final int batchSize;

    public PersonSyncService(Supplier<Connection> connectionFactory,
                             PersonRecordRepository repository,
                             PersonServiceClient personServiceClient,
                             int batchSize) {
        this.connectionFactory = connectionFactory;
        this.repository = repository;
        this.personServiceClient = personServiceClient;
        this.batchSize = batchSize;
    }

    public void syncOnce() throws Exception {
        try (Connection con = connectionFactory.get()) {
            con.setAutoCommit(false);
            List<PersonRow> rows = repository.findRowsNeedingUpdate(con, batchSize);

            for (PersonRow row : rows) {
                String niss = row.niss();
                try {
                    PersonDetails details = withRetry(() -> {
						try {
							return personServiceClient.fetchDetailsByNiss(niss);
						} catch (Exception e) {
							
							e.printStackTrace();
							throw new RuntimeException(e);
						}
					}, 3, Duration.ofSeconds(1));
                    repository.updateNames(con, niss, details.firstName(), details.lastName());
                } catch (Exception e) {
                    repository.markError(con, niss, e.getMessage());
                }
            }
            con.commit();
        } catch (SQLException ex) {
            throw ex;
        }
    }

    private static <T> T withRetry(java.util.function.Supplier<T> op, int maxAttempts, Duration backoff) throws Exception {
        int attempt = 0;
        while (true) {
            try {
                return op.get();
            } catch (Exception ex) {
                attempt++;
                if (attempt >= maxAttempts) throw ex;
                try { Thread.sleep(backoff.toMillis()); } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw ex;
                }
            }
        }
    }

    public static Supplier<Connection> driverManagerFactory(String url, String user, String pass) {
        return () -> {
            try {
                return DriverManager.getConnection(url, user, pass);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        };
    }
}
