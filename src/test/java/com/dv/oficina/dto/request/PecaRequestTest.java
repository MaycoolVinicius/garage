package com.dv.oficina.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PecaRequestTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    private PecaRequest peca(String custo, String codigo, String nota) {
        return new PecaRequest(
                "Pivô", codigo, 1,
                custo == null ? null : new BigDecimal(custo),
                new BigDecimal("100.00"),
                nota);
    }

    @Test
    void custoEhObrigatorio() {
        var violacoes = validator.validate(peca(null, "ABC", null));

        assertThat(violacoes).hasSize(1);
    }

    @Test
    void rejeitaCustoComTresCasasDecimais() {
        var violacoes = validator.validate(peca("12.345", "ABC", null));

        assertThat(violacoes).hasSize(1);
    }

    @Test
    void aceitaPecaSemCodigoENota() {
        var violacoes = validator.validate(peca("60.00", null, null));

        assertThat(violacoes).isEmpty();
    }
}