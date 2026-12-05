package com.dv.oficina.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PecaRequest(
        @NotBlank @Size(max = 200) String descricao,
        @Size(max = 40) String codigo,
        @NotNull @Positive Integer quantidade,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal custoUnitario,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal valorUnitario,
        @Size(max = 30) String numeroNota
) {}
