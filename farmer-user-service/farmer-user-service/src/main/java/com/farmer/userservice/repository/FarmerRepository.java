package com.farmer.userservice.repository;

import com.farmer.userservice.model.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    List<Farmer> findByState(String state);
    boolean existsByPhone(String phone);
}