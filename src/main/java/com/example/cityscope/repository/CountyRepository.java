package com.example.cityscope.repository;

import com.example.cityscope.model.County;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CountyRepository extends JpaRepository<County, Integer> {
    List<County> findAllByOrderByCnameAsc();
}
