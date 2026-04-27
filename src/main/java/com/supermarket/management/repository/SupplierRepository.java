package com.supermarket.management.repository;

import com.supermarket.management.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    
    Optional<Supplier> findByName(String name);
    
    boolean existsByName(String name);
    
    List<Supplier> findByNameContainingIgnoreCaseOrContactPersonContainingIgnoreCase(String name, String contactPerson);
    
    List<Supplier> findByIsActiveTrue();
}
