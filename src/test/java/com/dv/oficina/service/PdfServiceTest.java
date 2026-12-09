package com.dv.oficina.service;

import com.dv.oficina.dto.response.ConfiguracaoResponse;
import com.dv.oficina.dto.response.ItemResponse;
import com.dv.oficina.dto.response.OrdemServicoResponse;
import com.dv.oficina.model.StatusOs;
import com.dv.oficina.model.TipoItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PdfServiceTest {

    @Test
    void pdfDoClienteNuncaMostraCustoNotaNemLucro() throws Exception {
        var peca = new ItemResponse(TipoItem.PECA, "Peca Teste Unica", 1,
                new BigDecimal("100.00"), new BigDecimal("100.00"),
                "COD-1", new BigDecimal("61.37"), "NF-SEGREDO-999");
        var os = new OrdemServicoResponse(
                1L, "Cliente Visivel", "41999990000", "ABC1D23", "Modelo X", 1000,
                null, LocalDateTime.of(2026, 11, 28, 10, 0),
                List.of(peca),
                new BigDecimal("100.00"),
                new BigDecimal("61.37"),
                new BigDecimal("38.63"),
                StatusOs.ABERTA,   // status
                false,             // aPrazo
                null,              // dataEncerramento
                null,              // dataVencimento
                null,              // formaPagamento
                null,              // taxaPercentual
                null,              // taxaValor
                null,              // dataRecebimento
                null,              // motivoCancelamento
                new BigDecimal("60.00")     // mesmo valor do lucro
                );

        ConfiguracaoService configuracaoService = mock(ConfiguracaoService.class);
        when(configuracaoService.buscar()).thenReturn(mock(ConfiguracaoResponse.class));

        PdfService pdfService = new PdfService(motorDeTemplates(), configuracaoService);

        String texto = extrairTexto(pdfService.gerarPdf(os));

        // controle positivo: prova que o PDF foi gerado com conteúdo
        assertThat(texto).contains("Peca Teste Unica", "Cliente Visivel");
        // o que o cliente nunca pode ver
        assertThat(texto)
                .doesNotContain("61,37", "61.37")
                .doesNotContain("38,63", "38.63")
                .doesNotContain("NF-SEGREDO-999");
    }

    private SpringTemplateEngine motorDeTemplates() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    private String extrairTexto(byte[] pdf) throws Exception {
        try (PDDocument documento = PDDocument.load(pdf)) {
            return new PDFTextStripper().getText(documento);
        }
    }
}