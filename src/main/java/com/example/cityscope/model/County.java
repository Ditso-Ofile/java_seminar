package com.example.cityscope.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** counties (id, cname) — one row per Hungarian county, plus Budapest. */
@Entity
@Table(name = "counties")
public class County {

    @Id
    private Integer id;

    private String cname;

    public County() {}

    public County(Integer id, String cname) {
        this.id = id;
        this.cname = cname;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCname() { return cname; }
    public void setCname(String cname) { this.cname = cname; }
}
