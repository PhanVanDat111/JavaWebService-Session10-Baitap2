package com.example.bt2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "orderId không được để trống")
    private Long orderId;

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "amount không được để trống")
    @Min(value = 1, message = "amount phải lớn hơn 0")
    private Double amount;
}
