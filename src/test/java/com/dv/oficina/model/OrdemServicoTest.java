package com.dv.oficina.model;



import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class OrdemServicoTest {

    @Test
    void somaOsSubtotaisDeTodosOsItens() {
        OrdemServico os = new OrdemServico();
        os.adicionarItem(item(TipoItem.SERVICO, 1, "80.00"));
        os.adicionarItem(item(TipoItem.PECA, 2, "35.50"));

        os.recalcularTotal();

        assertThat(os.getValorTotal()).isEqualByComparingTo("151.00");
    }

    @Test
    void naoPerdeCentavosComValoresQuePrejudicamODouble() {
        OrdemServico os = new OrdemServico();
        os.adicionarItem(item(TipoItem.PECA, 3, "0.10"));

        os.recalcularTotal();

        assertThat(os.getValorTotal()).isEqualByComparingTo("0.30");
    }

    @Test
    void multiplicaQuantidadePeloValorUnitario() {
        OrdemServico os = new OrdemServico();
        os.adicionarItem(item(TipoItem.PECA, 3, "33.33"));

        os.recalcularTotal();

        assertThat(os.getValorTotal()).isEqualByComparingTo("99.99");
    }

    @Test
    void osSemItensTemTotalZero() {
        OrdemServico os = new OrdemServico();

        os.recalcularTotal();

        assertThat(os.getValorTotal()).isEqualByComparingTo("0");
    }

    @Test
    void lucroEhVendaMenosCustoDasPecas() {
        OrdemServico os = new OrdemServico();
        os.adicionarItem(peca(2, "100.00", "60.00"));             // venda 200, custo 120
        os.adicionarItem(item(TipoItem.SERVICO, 1, "50.00"));     // venda 50, sem custo

        os.recalcularTotal();

        assertThat(os.getValorTotal()).isEqualByComparingTo("250.00");
        assertThat(os.getCustoTotal()).isEqualByComparingTo("120.00");
        assertThat(os.getLucro()).isEqualByComparingTo("130.00");
    }
    @Test
    void servicoNaoTemCusto() {
        ItemServico servico = item(TipoItem.SERVICO, 3, "40.00");

        assertThat(servico.getCustoTotal()).isEqualByComparingTo("0.00");
    }

    private ItemServico item(TipoItem tipo, int quantidade, String valor) {
        ItemServico item = new ItemServico();
        item.setTipo(tipo);
        item.setDescricao("teste");
        item.setQuantidade(quantidade);
        item.setValorUnitario(new BigDecimal(valor));
        return item;
    }

    private ItemServico peca(int quantidade, String venda, String custo) {
        ItemServico item = new ItemServico();
        item.setTipo(TipoItem.PECA);
        item.setDescricao("Peca");
        item.setQuantidade(quantidade);
        item.setValorUnitario(new BigDecimal(venda));
        item.setCustoUnitario(new BigDecimal(custo));
        return item;
    }
}