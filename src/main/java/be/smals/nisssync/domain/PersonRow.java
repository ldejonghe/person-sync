package be.smals.nisssync.domain;

import java.util.Objects;

public final class PersonRow {
    private final String niss;

    public PersonRow(String niss) {
        this.niss = Objects.requireNonNull(niss, "niss");
    }

    public String niss() { return niss; }
}
