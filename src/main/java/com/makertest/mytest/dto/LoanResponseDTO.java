package com.makertest.mytest.dto;

import com.makertest.mytest.models.enums.LoanStatus;
import java.math.BigDecimal;

public record LoanResponseDTO(
    Long id,
    BigDecimal amount,
    Integer termMonths,
    LoanStatus status,
    String userEmail

) {}
