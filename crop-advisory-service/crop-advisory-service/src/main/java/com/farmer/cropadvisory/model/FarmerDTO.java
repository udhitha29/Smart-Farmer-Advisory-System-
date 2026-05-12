package com.farmer.cropadvisory.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FarmerDTO {
    private Long id;
    private String name;
    private String phone;
    private String state;
    private String district;
    private Double landSizeAcres;
    private String soilType;
    private String irrigationType;
    private String currentCrop;
}