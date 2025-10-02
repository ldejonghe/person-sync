package be.smals.nisssync.domain;

import java.util.Objects;

public final class PersonDetails {
    private final String firstName;
    private final String lastName;

    public PersonDetails(String firstName, String lastName) {
        this.firstName = Objects.requireNonNull(firstName, "firstName");
        this.lastName = Objects.requireNonNull(lastName, "lastName");
    }

    public String firstName() { return firstName; }
    public String lastName()  { return lastName; }
}
