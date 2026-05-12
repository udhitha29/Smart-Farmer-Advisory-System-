package com.farmer.profitanalysis.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "profit_analyses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfitAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long farmerId;
    private String farmerName;
    private String cropName;
    private Double landSizeAcres;

    private Double seedCost;
    private Double fertilizerCost;
    private Double pesticidesAndLabourCost;
    private Double irrigationCost;
    private Double otherCost;

    private Double totalCost;
    private Double expectedYieldKg;
    private Double marketPricePerKg;
    private Double grossRevenue;
    private Double netProfit;
    private Double profitPerAcre;

    private String profitabilityStatus;
    private String analysisDate;
    private String remarks;
}