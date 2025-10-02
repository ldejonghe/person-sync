package org.ldejonghe.personapp;

import org.junit.jupiter.api.Test;

import be.smals.nisssync.domain.PersonDetails;
import be.smals.nisssync.ports.PersonServiceClient;

import static org.junit.jupiter.api.Assertions.*;

class PersonServiceClientTest {

    @Test
    void testFetchDetailsByNiss() throws Exception {
        //since one PersonServiceClient has one abstract method,  it’s a functional interface. 
    	//That means we can implement it with a lambda instead of writing a full class.
    	PersonServiceClient client = niss -> new PersonDetails("John", "Doe");
        PersonDetails details = client.fetchDetailsByNiss("12345678901");
        assertEquals("John", details.firstName());
        assertEquals("Doe", details.lastName());
    }
}
