package com.farmer.profitanalysis.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CropAdvisoryDTO {
    private Long id;
    private Long farmerId;
    private String farmerName;
    private String recommendedCrop;
    private String season;
    private String soilType;
    private String advisoryDate;
}