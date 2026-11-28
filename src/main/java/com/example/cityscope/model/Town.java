package com.example.cityscope.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** towns (id, tname, countyid, countyseat, countylevel) — towns and the districts of Budapest. */
@Entity
@Table(name = "towns")
public class Town {

    @Id
    private Integer id;

    @NotBlank
    @Size(max = 60)
    @Column(unique = true)
    private String tname;

    @ManyToOne
    @JoinColumn(name = "countyid")
    private County county;

    /** true if the town is the seat of its county */
    private Boolean countyseat = false;

    /** true if the town has county-level rights */
    private Boolean countylevel = false;

    public Town() {}

    public Town(Integer id, String tname, County county, Boolean countyseat, Boolean countylevel) {
        this.id = id;
        this.tname = tname;
        this.county = county;
        this.countyseat = countyseat;
        this.countylevel = countylevel;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTname() { return tname; }
    public void setTname(String tname) { this.tname = tname; }
    public County getCounty() { return county; }
    public void setCounty(County county) { this.county = county; }
    public Boolean getCountyseat() { return countyseat; }
    public void setCountyseat(Boolean countyseat) { this.countyseat = countyseat; }
    public Boolean getCountylevel() { return countylevel; }
    public void setCountylevel(Boolean countylevel) { this.countylevel = countylevel; }
}
