package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SupplyResponse {
    private Long id;
    private String name;
    private String specification;
    private String provider;
    private Integer quantity;
    private Boolean isDeleted;
}
