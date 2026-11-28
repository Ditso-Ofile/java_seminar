package com.example.cityscope.model;

import java.io.Serializable;
import java.util.Objects;

/** Composite key of the populations table: (townid, ryear). */
public class PopulationId implements Serializable {

    private Integer townid;
    private Integer ryear;

    public PopulationId() {}

    public PopulationId(Integer townid, Integer ryear) {
        this.townid = townid;
        this.ryear = ryear;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PopulationId other)) return false;
        return Objects.equals(townid, other.townid) && Objects.equals(ryear, other.ryear);
    }

    @Override
    public int hashCode() {
        return Objects.hash(townid, ryear);
    }
}
