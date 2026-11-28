package com.example.cityscope.repository;

import com.example.cityscope.model.Population;
import com.example.cityscope.model.PopulationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PopulationRepository extends JpaRepository<Population, PopulationId> {

    List<Population> findByRyearOrderByTotalDesc(Integer ryear);

    List<Population> findByTownidOrderByRyearAsc(Integer townid);

    @Query("select max(p.ryear) from Population p")
    Integer latestYear();

    @Query("select distinct p.ryear from Population p order by p.ryear desc")
    List<Integer> years();

    /** [year, sum of total population of all towns] */
    @Query("select p.ryear, sum(p.total) from Population p group by p.ryear order by p.ryear")
    List<Object[]> totalByYear();

    /** [county name, sum of town populations] for one year */
    @Query("select p.town.county.cname, sum(p.total) from Population p where p.ryear = ?1 group by p.town.county.cname order by sum(p.total) desc")
    List<Object[]> totalByCounty(Integer ryear);

    @Modifying
    @Query("delete from Population p where p.townid = ?1")
    void deleteByTownid(Integer townid);
}
