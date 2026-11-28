package com.example.cityscope.repository;

import com.example.cityscope.model.Town;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TownRepository extends JpaRepository<Town, Integer> {

    List<Town> findAllByOrderByTnameAsc();

    List<Town> findByCountyIdOrderByTnameAsc(Integer countyId);

    List<Town> findByCountyseatTrueOrderByTnameAsc();

    boolean existsByTnameIgnoreCase(String tname);

    /** true if another town (different id) already has this name */
    boolean existsByTnameIgnoreCaseAndIdNot(String tname, Integer id);

    @Query("select coalesce(max(t.id), 0) from Town t")
    Integer maxId();

    /** [county name, number of towns] — used by the chart and the county table */
    @Query("select t.county.cname, count(t) from Town t group by t.county.cname order by count(t) desc")
    List<Object[]> countTownsByCounty();
}
