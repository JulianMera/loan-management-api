package com.makertest.mytest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record LoanRequestDTO(
        @NotNull(message = "El monto del préstamo es obligatorio")
        @DecimalMin(value = "10.0", message = "El monto minimo del préstamo es de 10.0")
        BigDecimal amount,

        @NotNull(message = "El plazo del préstamo es obligatorio")
        @Min(value = 1, message = "El plazo mínimo del préstamo es de 1 mes")
        Integer termMonths
) {}
