package com.example.turner.repository;

import com.example.turner.model.OfferedService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferedServiceRepository extends JpaRepository<OfferedService, Long>{
    List<OfferedService> findByActiveTrue();

}
