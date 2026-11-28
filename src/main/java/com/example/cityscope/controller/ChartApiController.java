package com.example.cityscope.controller;

import com.example.cityscope.repository.PopulationRepository;
import com.example.cityscope.repository.TownRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Data for the Chart.js charts. */
@RestController
@RequestMapping("/api/chart")
public class ChartApiController {

    private final TownRepository towns;
    private final PopulationRepository populations;

    public ChartApiController(TownRepository towns, PopulationRepository populations) {
        this.towns = towns;
        this.populations = populations;
    }

    @GetMapping("/towns-by-county")
    public Map<String, Object> townsByCounty() {
        return toChart(towns.countTownsByCounty());
    }

    @GetMapping("/population-by-year")
    public Map<String, Object> populationByYear() {
        return toChart(populations.totalByYear());
    }

    @GetMapping("/population-by-county")
    public Map<String, Object> populationByCounty(@RequestParam(required = false) Integer year) {
        int y = year != null ? year : populations.latestYear();
        Map<String, Object> m = new java.util.LinkedHashMap<>(toChart(populations.totalByCounty(y)));
        m.put("year", y);
        return m;
    }

    private static Map<String, Object> toChart(List<Object[]> rows) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Object[] r : rows) {
            labels.add(String.valueOf(r[0]));
            values.add((Number) r[1]);
        }
        return Map.of("labels", labels, "values", values);
    }
}
