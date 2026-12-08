package com.dv.oficina.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrdemServicoCicloDeVidaTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 6, 10, 0);

    @Test
    void novaOsComecaAberta() {
        assertThat(new OrdemServico().getStatus()).isEqualTo(StatusOs.ABERTA);
    }

    @Test
    void encerrarAVistaGravaFormaDataEStatus() {
        OrdemServico os = osAberta("200.00");

        os.encerrarAVista(FormaPagamento.PIX, null, null, AGORA);

        assertThat(os.getStatus()).isEqualTo(StatusOs.ENCERRADA);
        assertThat(os.getFormaPagamento()).isEqualTo(FormaPagamento.PIX);
        assertThat(os.isAPrazo()).isFalse();
        assertThat(os.getDataEncerramento()).isEqualTo(AGORA);
        assertThat(os.getDataRecebimento()).isEqualTo(LocalDate.of(2026, 12, 6));
    }

    @Test
    void naoEncerraOsSemItens() {
        OrdemServico os = new OrdemServico();

        assertThatThrownBy(() -> os.encerrarAVista(FormaPagamento.PIX, null, null, AGORA))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void naoEncerraSemFormaDePagamento() {
        OrdemServico os = osAberta("200.00");

        assertThatThrownBy(() -> os.encerrarAVista(null, null, null, AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void naoEncerraDuasVezes() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAVista(FormaPagamento.DINHEIRO, null, null, AGORA);

        assertThatThrownBy(() -> os.encerrarAVista(FormaPagamento.PIX, null, null, AGORA))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void taxaPercentualNoCreditoCalculaOValorDaTaxa() {
        OrdemServico os = osAberta("200.00");

        os.encerrarAVista(FormaPagamento.CREDITO, new BigDecimal("3.00"), null, AGORA);

        assertThat(os.getTaxaPercentual()).isEqualByComparingTo("3.00");
        assertThat(os.getTaxaValor()).isEqualByComparingTo("6.00");
    }

    @Test
    void taxaEmValorNoDebitoCalculaOPercentual() {
        OrdemServico os = osAberta("200.00");

        os.encerrarAVista(FormaPagamento.DEBITO, null, new BigDecimal("1.00"), AGORA);

        assertThat(os.getTaxaPercentual()).isEqualByComparingTo("0.50");
        assertThat(os.getTaxaValor()).isEqualByComparingTo("1.00");
    }

    @Test
    void taxaSoSeAplicaACartao() {
        OrdemServico os = osAberta("200.00");

        assertThatThrownBy(() ->
                os.encerrarAVista(FormaPagamento.PIX, new BigDecimal("3.00"), null, AGORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lucroAposTaxasDescontaATaxaDoCartao() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAVista(FormaPagamento.CREDITO, new BigDecimal("3.00"), null, AGORA);

        assertThat(os.getLucro()).isEqualByComparingTo("200.00");
        assertThat(os.getLucroAposTaxas()).isEqualByComparingTo("194.00");
    }

    @Test
    void encerrarAPrazoExigeVencimentoENaoRecebeAinda() {
        OrdemServico os = osAberta("200.00");

        assertThatThrownBy(() -> os.encerrarAPrazo(null, AGORA))
                .isInstanceOf(IllegalArgumentException.class);

        os.encerrarAPrazo(LocalDate.of(2026, 12, 21), AGORA);

        assertThat(os.getStatus()).isEqualTo(StatusOs.ENCERRADA);
        assertThat(os.isAPrazo()).isTrue();
        assertThat(os.getDataVencimento()).isEqualTo(LocalDate.of(2026, 12, 21));
        assertThat(os.getFormaPagamento()).isNull();
        assertThat(os.getDataRecebimento()).isNull();
    }

    @Test
    void registrarRecebimentoDeVendaAPrazo() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAPrazo(LocalDate.of(2026, 12, 21), AGORA);

        os.registrarRecebimento(FormaPagamento.CREDITO, new BigDecimal("3.00"), null,
                LocalDate.of(2026, 12, 20));

        assertThat(os.getFormaPagamento()).isEqualTo(FormaPagamento.CREDITO);
        assertThat(os.getTaxaValor()).isEqualByComparingTo("6.00");
        assertThat(os.getDataRecebimento()).isEqualTo(LocalDate.of(2026, 12, 20));
    }

    @Test
    void naoRegistraRecebimentoDeVendaQueNaoEAPrazo() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAVista(FormaPagamento.PIX, null, null, AGORA);

        assertThatThrownBy(() -> os.registrarRecebimento(
                FormaPagamento.PIX, null, null, LocalDate.of(2026, 12, 7)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void naoRegistraRecebimentoDuasVezes() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAPrazo(LocalDate.of(2026, 12, 21), AGORA);
        os.registrarRecebimento(FormaPagamento.PIX, null, null, LocalDate.of(2026, 12, 20));

        assertThatThrownBy(() -> os.registrarRecebimento(
                FormaPagamento.PIX, null, null, LocalDate.of(2026, 12, 21)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cancelarExigeMotivo() {
        OrdemServico os = osAberta("200.00");

        assertThatThrownBy(() -> os.cancelar("   "))
                .isInstanceOf(IllegalArgumentException.class);

        os.cancelar("Cliente desistiu");

        assertThat(os.getStatus()).isEqualTo(StatusOs.CANCELADA);
        assertThat(os.getMotivoCancelamento()).isEqualTo("Cliente desistiu");
    }

    @Test
    void osCanceladaEDefinitiva() {
        OrdemServico os = osAberta("200.00");
        os.cancelar("Cliente desistiu");

        assertThatThrownBy(os::reabrir).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> os.encerrarAVista(FormaPagamento.PIX, null, null, AGORA))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> os.cancelar("outra vez"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void reabrirApagaPagamentoETaxa() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAVista(FormaPagamento.CREDITO, new BigDecimal("3.00"), null, AGORA);

        os.reabrir();

        assertThat(os.getStatus()).isEqualTo(StatusOs.ABERTA);
        assertThat(os.getFormaPagamento()).isNull();
        assertThat(os.getTaxaPercentual()).isNull();
        assertThat(os.getTaxaValor()).isNull();
        assertThat(os.getDataRecebimento()).isNull();
        assertThat(os.getDataEncerramento()).isNull();
        assertThat(os.isAPrazo()).isFalse();
    }

    @Test
    void soReabreOsEncerrada() {
        OrdemServico os = osAberta("200.00");

        assertThatThrownBy(os::reabrir).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void naoAlteraOsItensDeOsEncerrada() {
        OrdemServico os = osAberta("200.00");
        os.encerrarAVista(FormaPagamento.PIX, null, null, AGORA);

        assertThatThrownBy(() -> os.adicionarItem(new ItemServico()))
                .isInstanceOf(IllegalStateException.class);
    }

    private OrdemServico osAberta(String valor) {
        OrdemServico os = new OrdemServico();
        ItemServico item = new ItemServico();
        item.setTipo(TipoItem.SERVICO);
        item.setDescricao("teste");
        item.setQuantidade(1);
        item.setValorUnitario(new BigDecimal(valor));
        os.adicionarItem(item);
        os.recalcularTotal();
        return os;
    }
}