package com.dv.oficina.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PlacaRequestTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    private boolean placaInvalida(String placa) {
        var request = new OrdemServicoRequest("Maria", "41999990000", placa, null, null, null,
                List.of(), List.of(new ServicoRequest("Alinhamento", 1, new BigDecimal("80.00"))));
        return validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("placa"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC1234", "ABC1D23", "abc1d23", "ABC-1234", " ABC1D23 "})
    void aceitaPlacasValidas(String placa) {
        assertThat(placaInvalida(placa)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC12345", "AB1D234", "ABCDEFG", "1234567", "ABC12"})
    void rejeitaPlacasInvalidas(String placa) {
        assertThat(placaInvalida(placa)).isTrue();
    }
}