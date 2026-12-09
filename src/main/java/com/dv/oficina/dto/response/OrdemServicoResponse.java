package com.dv.oficina.dto.response;

import com.dv.oficina.dto.response.ItemResponse;
import com.dv.oficina.model.FormaPagamento;
import com.dv.oficina.model.StatusOs;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoResponse(
        Long id,
        String nomeCliente,
        String telefone,
        String placa,
        String modelo,
        Integer km,
        String observacoes,
        LocalDateTime dataAbertura,
        List<ItemResponse> itens,
        BigDecimal valorTotal,
        BigDecimal custoTotal,
        BigDecimal lucro,
        StatusOs status,
        boolean aPrazo,
        LocalDateTime dataEncerramento,
        LocalDate dataVencimento,
        FormaPagamento formaPagamento,
        BigDecimal taxaPercentual,
        BigDecimal taxaValor,
        LocalDate dataRecebimento,
        String motivoCancelamento,
        BigDecimal lucroAposTaxas
) {}