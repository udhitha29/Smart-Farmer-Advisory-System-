package com.farmer.cropadvisory.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "crop_advisories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CropAdvisory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long farmerId;
    private String farmerName;
    private String soilType;
    private String season;
    private String irrigationType;
    private String state;

    @Column(name = "recommended_crop")
    private String recommendedCrop;

    @Column(name = "alternative_crop")
    private String alternativeCrop;

    @Column(name = "fertilizer_suggestion", length = 1000)
    private String fertilizerSuggestion;

    @Column(name = "pesticide_advice", length = 500)
    private String pesticideAdvice;

    @Column(name = "govt_scheme", length = 1000)
    private String govtScheme;

    @Column(name = "weather_note", length = 500)
    private String weatherNote;

    @Column(name = "advisory_date")
    private String advisoryDate;

    private String status;
}