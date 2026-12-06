package com.dv.oficina.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrdemServicoRequest(
        @NotBlank @Size(max = 120) String nomeCliente,
        @NotBlank @Size(max = 20)
        @Pattern(regexp = "^(?:\\D*\\d){10,11}\\D*$", message = "telefone deve ter 10 ou 11 dígitos")
        String telefone,
        @NotBlank
        @Pattern(regexp = "^\\s*[A-Za-z]{3}-?\\d[A-Za-z0-9]\\d{2}\\s*$",
                message = "placa inválida: use 7 caracteres, ex.: ABC1D23")
        String placa,
        @Size(max = 80) String modelo,
        @PositiveOrZero @Max(9_999_999) Integer km,
        @Size(max = 1000) String observacoes,
        List<@Valid PecaRequest> pecas,
        List<@Valid ServicoRequest> servicos
) {

        @AssertTrue(message = "informe ao menos uma peça ou um serviço")
        @JsonIgnore
        public boolean isPossuiItens() {
                return (pecas != null && !pecas.isEmpty())
                        || (servicos != null && !servicos.isEmpty());
        }
}