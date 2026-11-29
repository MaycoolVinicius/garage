package com.dv.oficina.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ServicoRequest(
        @NotBlank @Size(max = 200) String descricao,
        @NotNull @Positive Integer quantidade,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal valorUnitario
) {}
