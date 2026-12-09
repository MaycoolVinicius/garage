package com.dv.oficina.dto.request;

import com.dv.oficina.model.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EncerrarRequest(
        boolean aPrazo,
        LocalDate dataVencimento,
        FormaPagamento forma,
        BigDecimal taxaPercentual,
        BigDecimal taxaValor
) {}
