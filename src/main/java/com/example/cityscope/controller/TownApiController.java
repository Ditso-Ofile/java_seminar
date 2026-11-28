package com.example.cityscope.controller;

import com.example.cityscope.model.Population;
import com.example.cityscope.model.Town;
import com.example.cityscope.repository.PopulationRepository;
import com.example.cityscope.repository.TownRepository;
import com.example.cityscope.service.TownService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** JSON REST API for the towns table. GET is public, POST/PUT/DELETE need the ADMIN role. */
@RestController
@RequestMapping("/api/towns")
public class TownApiController {

    private final TownRepository towns;
    private final PopulationRepository populations;
    private final TownService service;

    public TownApiController(TownRepository towns, PopulationRepository populations, TownService service) {
        this.towns = towns;
        this.populations = populations;
        this.service = service;
    }

    @GetMapping
    public List<Town> all() {
        return towns.findAllByOrderByTnameAsc();
    }

    @GetMapping("/{id}")
    public Town one(@PathVariable Integer id) {
        return towns.findById(id).orElseThrow(() -> notFound());
    }

    @GetMapping("/{id}/populations")
    public List<Population> populations(@PathVariable Integer id) {
        if (!towns.existsById(id)) throw notFound();
        return populations.findByTownidOrderByRyearAsc(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Town create(@Valid @RequestBody Town t) {
        if (towns.existsByTnameIgnoreCase(t.getTname().trim()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A town with this name already exists");
        try {
            return service.create(t);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Town update(@PathVariable Integer id, @Valid @RequestBody Town t) {
        if (!towns.existsById(id)) throw notFound();
        if (towns.existsByTnameIgnoreCaseAndIdNot(t.getTname().trim(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another town already has this name");
        try {
            return service.update(id, t);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        if (!towns.existsById(id)) throw notFound();
        service.delete(id);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Town not found");
    }
}
