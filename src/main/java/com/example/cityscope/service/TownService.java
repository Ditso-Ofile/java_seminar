package com.example.cityscope.service;

import com.example.cityscope.model.County;
import com.example.cityscope.model.Town;
import com.example.cityscope.repository.CountyRepository;
import com.example.cityscope.repository.PopulationRepository;
import com.example.cityscope.repository.TownRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Shared create / update / delete logic for the CRUD page and the REST API. */
@Service
public class TownService {

    private final TownRepository towns;
    private final CountyRepository counties;
    private final PopulationRepository populations;

    public TownService(TownRepository towns, CountyRepository counties, PopulationRepository populations) {
        this.towns = towns;
        this.counties = counties;
        this.populations = populations;
    }

    /** Looks up the real county from the id sent by a form or JSON body. Returns null if none was given. */
    public County resolveCounty(County c) {
        if (c == null || c.getId() == null) return null;
        return counties.findById(c.getId())
                .orElseThrow(() -> new IllegalArgumentException("County not found: " + c.getId()));
    }

    /** Creates a new town with the next free id. */
    @Transactional
    public Town create(Town t) {
        Town fresh = new Town(towns.maxId() + 1, t.getTname().trim(), resolveCounty(t.getCounty()),
                Boolean.TRUE.equals(t.getCountyseat()), Boolean.TRUE.equals(t.getCountylevel()));
        return towns.save(fresh);
    }

    /** Updates an existing town's fields. */
    @Transactional
    public Town update(Integer id, Town t) {
        Town existing = towns.findById(id).orElseThrow(() -> new IllegalArgumentException("Town not found: " + id));
        existing.setTname(t.getTname().trim());
        existing.setCounty(resolveCounty(t.getCounty()));
        existing.setCountyseat(Boolean.TRUE.equals(t.getCountyseat()));
        existing.setCountylevel(Boolean.TRUE.equals(t.getCountylevel()));
        return towns.save(existing);
    }

    /** Deletes a town together with its population rows (they reference the town). */
    @Transactional
    public void delete(Integer id) {
        populations.deleteByTownid(id);
        towns.deleteById(id);
    }
}
