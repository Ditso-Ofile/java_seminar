package com.example.cityscope.model;

import jakarta.persistence.*;

/** populations (townid, ryear, women, total) — the key is (townid, ryear). */
@Entity
@Table(name = "populations")
@IdClass(PopulationId.class)
public class Population {

    @Id
    private Integer townid;

    @Id
    private Integer ryear;

    private Integer women;

    private Integer total;

    @ManyToOne
    @JoinColumn(name = "townid", insertable = false, updatable = false)
    private Town town;

    public Population() {}

    public Population(Integer townid, Integer ryear, Integer women, Integer total) {
        this.townid = townid;
        this.ryear = ryear;
        this.women = women;
        this.total = total;
    }

    /** men = total - women (not stored, calculated) */
    public Integer getMen() {
        return (total == null || women == null) ? null : total - women;
    }

    public Integer getTownid() { return townid; }
    public void setTownid(Integer townid) { this.townid = townid; }
    public Integer getRyear() { return ryear; }
    public void setRyear(Integer ryear) { this.ryear = ryear; }
    public Integer getWomen() { return women; }
    public void setWomen(Integer women) { this.women = women; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public Town getTown() { return town; }
}
