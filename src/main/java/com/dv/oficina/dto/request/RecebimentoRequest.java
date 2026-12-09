package com.dv.oficina.dto.request;

import com.dv.oficina.model.FormaPagamento;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecebimentoRequest(
        @NotNull FormaPagamento forma,
        BigDecimal taxaPercentual,
        BigDecimal taxaValor,
        LocalDate data
) {}
