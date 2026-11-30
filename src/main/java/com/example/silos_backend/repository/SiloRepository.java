package com.example.silos_backend.repository;

import com.example.silos_backend.model.Silo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SiloRepository extends JpaRepository<Silo, Integer> {
}