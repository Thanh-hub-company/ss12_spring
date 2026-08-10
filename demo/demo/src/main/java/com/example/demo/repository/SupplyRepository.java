package com.example.demo.repository;

import com.example.demo.entity.Supply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplyRepository extends JpaRepository<Supply, Long> {

    List<Supply> findByIsDeletedFalse();

    Optional<Supply> findByIdAndIsDeletedFalse(Long id);

    @Query("SELECT s FROM Supply s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')) AND s.isDeleted = false")
    List<Supply> searchByName(@Param("name") String name);
}