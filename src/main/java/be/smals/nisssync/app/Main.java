package be.smals.nisssync.app;

import be.smals.nisssync.adapters.JdbcPersonRecordRepository;
import be.smals.nisssync.adapters.SoapPersonServiceClient;
import be.smals.nisssync.ports.PersonRecordRepository;
import be.smals.nisssync.ports.PersonServiceClient;

import java.net.URI;

public final class Main {
    public static void main(String[] args) throws Exception {
        // Read from env or args
        String jdbcUrl  = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//host:1521/ORCLPDB1");
        String dbUser   = System.getenv().getOrDefault("DB_USER", "app");
        String dbPass   = System.getenv().getOrDefault("DB_PASS", "secret");
        int batchSize   = Integer.parseInt(System.getenv().getOrDefault("BATCH_SIZE", "50"));

        URI endpoint    = URI.create(System.getenv().getOrDefault("PERSON_ENDPOINT", "https://example.org/people"));
        String action   = System.getenv().getOrDefault("PERSON_SOAP_ACTION", "urn:GetPersonByNiss");

        PersonRecordRepository repo = new JdbcPersonRecordRepository();
        PersonServiceClient personClient = new SoapPersonServiceClient(endpoint, action);

        var service = new PersonSyncService(
                PersonSyncService.driverManagerFactory(jdbcUrl, dbUser, dbPass),
                repo,
                personClient,
                batchSize
        );

        service.syncOnce();
    }
}
