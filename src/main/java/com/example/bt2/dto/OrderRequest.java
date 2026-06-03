package com.example.bt2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "totalAmount không được để trống")
    @Min(value = 1, message = "totalAmount phải lớn hơn 0")
    private Double totalAmount;
}
