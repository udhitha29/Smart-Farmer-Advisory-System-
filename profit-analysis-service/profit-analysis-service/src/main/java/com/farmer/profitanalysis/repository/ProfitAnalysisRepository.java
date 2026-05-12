package com.farmer.profitanalysis.repository;

import com.farmer.profitanalysis.model.ProfitAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfitAnalysisRepository extends JpaRepository<ProfitAnalysis, Long> {
    List<ProfitAnalysis> findByFarmerId(Long farmerId);
    List<ProfitAnalysis> findByCropName(String cropName);
}