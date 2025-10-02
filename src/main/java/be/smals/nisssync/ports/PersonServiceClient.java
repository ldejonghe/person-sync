package be.smals.nisssync.ports;

import be.smals.nisssync.domain.PersonDetails;

public interface PersonServiceClient {
    /**
     * Fetch authoritative person details by NISS from an external system.
     * Implementation may be SOAP/REST/file/etc.
     */
    PersonDetails fetchDetailsByNiss(String niss) throws Exception;
}
