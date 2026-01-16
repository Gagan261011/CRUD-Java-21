package com.example.oms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateAddressRequest {
    @NotBlank
    private String address;
    @NotBlank
    private String city;
    @NotBlank
    private String country;
}
