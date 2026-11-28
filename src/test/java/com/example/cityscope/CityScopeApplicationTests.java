package com.example.cityscope;

import com.example.cityscope.repository.CountyRepository;
import com.example.cityscope.repository.PopulationRepository;
import com.example.cityscope.repository.TownRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class CityScopeApplicationTests {

    @Autowired CountyRepository counties;
    @Autowired TownRepository towns;
    @Autowired PopulationRepository populations;

    @Test
    void townsDatabaseIsImported() {
        assertEquals(20, counties.count());
        assertEquals(368, towns.count());
        assertEquals(6259, populations.count());
    }
}
