package com.example.bt2.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "balance không được để trống")
    private Double balance;
}
