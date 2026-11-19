package com.leangsim.tailorshop.dto.brand;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BrandUpdateDto {

    @NotBlank
    private String name;

    private String description;
}
