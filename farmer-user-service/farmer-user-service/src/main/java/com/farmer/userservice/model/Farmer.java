package com.farmer.userservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "farmers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Farmer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private String email;
    private String state;
    private String district;
    private Double landSizeAcres;
    private String currentCrop;
    private String village;

    @Enumerated(EnumType.STRING)
    private SoilType soilType;

    @Enumerated(EnumType.STRING)
    private IrrigationType irrigationType;

    public enum SoilType {
        CLAY, SANDY, LOAMY, BLACK, RED, ALLUVIAL
    }

    public enum IrrigationType {
        RAINFED, CANAL, BOREWELL, DRIP, SPRINKLER
    }
}