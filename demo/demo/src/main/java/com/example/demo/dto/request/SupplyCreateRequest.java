package com.example.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupplyCreateRequest {

    @NotBlank(message = "Tên vật tư không được để trống")
    private String name;

    private String specification;
    private String provider;
    private Integer quantity;
}
