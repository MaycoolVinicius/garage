package com.dv.oficina.model;

import com.dv.oficina.exception.RegraDeNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordem_servico")
@Getter
@Setter
@NoArgsConstructor
public class OrdemServico {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false, length = 10)
    private String placa;

    @Column(length = 80)
    private String modelo;

    private Integer km;

    @Column(length = 1000)
    private String observacoes;

    @Column(nullable = false)
    private LocalDateTime dataAbertura = LocalDateTime.now();

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemServico> itens = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    @Setter(AccessLevel.NONE)
    private StatusOs status = StatusOs.ABERTA;

    @Setter(AccessLevel.NONE)
    private LocalDateTime dataEncerramento;

    @Column(name = "a_prazo", nullable = false)
    @Setter(AccessLevel.NONE)
    private boolean aPrazo;

    @Setter(AccessLevel.NONE)
    private LocalDate dataVencimento;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    @Setter(AccessLevel.NONE)
    private FormaPagamento formaPagamento;

    @Column(precision = 5, scale = 2)
    @Setter(AccessLevel.NONE)
    private BigDecimal taxaPercentual;

    @Column(precision = 12, scale = 2)
    @Setter(AccessLevel.NONE)
    private BigDecimal taxaValor;

    @Setter(AccessLevel.NONE)
    private LocalDate dataRecebimento;

    @Column(length = 300)
    @Setter(AccessLevel.NONE)
    private String motivoCancelamento;

    public void adicionarItem(ItemServico item) {
        exigirStatus(StatusOs.ABERTA, "alterar os itens de");
        item.setOrdemServico(this);
        itens.add(item);
    }

    public void recalcularTotal() {
        this.valorTotal = itens.stream()
                .map(ItemServico::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getCustoTotal() {
        return itens.stream()
                .map(ItemServico::getCustoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getLucro() {
        BigDecimal venda = itens.stream()
                .map(ItemServico::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return venda.subtract(getCustoTotal());
    }

    public BigDecimal getLucroAposTaxas() {
        BigDecimal taxa = taxaValor == null ? BigDecimal.ZERO : taxaValor;
        return getLucro().subtract(taxa);
    }

    public void encerrarAVista(FormaPagamento forma, BigDecimal taxaPercentual,
                               BigDecimal taxaValor, LocalDateTime agora) {
        exigirStatus(StatusOs.ABERTA, "encerrar");
        exigirItens();
        exigirForma(forma);
        recalcularTotal();
        definirTaxa(forma, taxaPercentual, taxaValor);
        this.formaPagamento = forma;
        this.aPrazo = false;
        this.dataVencimento = null;
        this.dataRecebimento = agora.toLocalDate();
        this.dataEncerramento = agora;
        this.status = StatusOs.ENCERRADA;
    }

    public void encerrarAPrazo(LocalDate vencimento, LocalDateTime agora) {
        exigirStatus(StatusOs.ABERTA, "encerrar");
        exigirItens();
        if (vencimento == null) {
            throw new IllegalArgumentException("Informe a data de vencimento.");
        }
        recalcularTotal();
        this.aPrazo = true;
        this.dataVencimento = vencimento;
        this.formaPagamento = null;
        this.taxaPercentual = null;
        this.taxaValor = null;
        this.dataRecebimento = null;
        this.dataEncerramento = agora;
        this.status = StatusOs.ENCERRADA;
    }

    public void registrarRecebimento(FormaPagamento forma, BigDecimal taxaPercentual,
                                     BigDecimal taxaValor, LocalDate data) {
        exigirStatus(StatusOs.ENCERRADA, "registrar recebimento de");
        if (!aPrazo) {
            throw new IllegalStateException("Esta OS não foi vendida a prazo.");
        }
        if (dataRecebimento != null) {
            throw new IllegalStateException("O recebimento desta OS já foi registrado.");
        }
        exigirForma(forma);
        if (data == null) {
            throw new IllegalArgumentException("Informe a data do recebimento.");
        }
        definirTaxa(forma, taxaPercentual, taxaValor);
        this.formaPagamento = forma;
        this.dataRecebimento = data;
    }

    public void cancelar(String motivo) {
        if (status == StatusOs.CANCELADA) {
            throw new IllegalStateException("A OS já está cancelada.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Informe o motivo do cancelamento.");
        }
        this.motivoCancelamento = motivo.trim();
        this.status = StatusOs.CANCELADA;
    }

    public void reabrir() {
        exigirStatus(StatusOs.ENCERRADA, "reabrir");
        this.formaPagamento = null;
        this.taxaPercentual = null;
        this.taxaValor = null;
        this.aPrazo = false;
        this.dataVencimento = null;
        this.dataRecebimento = null;
        this.dataEncerramento = null;
        this.status = StatusOs.ABERTA;
    }

    private void exigirStatus(StatusOs esperado, String acao) {
        if (status != esperado) {
            throw new RegraDeNegocioException(
                    "Não é possível " + acao + " uma OS " + status.name().toLowerCase() + ".");
        }
    }

    private void exigirItens() {
        if (itens.isEmpty()) {
            throw new IllegalStateException("A OS precisa ter ao menos um item.");
        }
    }

    private void exigirForma(FormaPagamento forma) {
        if (forma == null) {
            throw new IllegalArgumentException("Informe a forma de pagamento.");
        }
    }

    private void definirTaxa(FormaPagamento forma, BigDecimal percentual, BigDecimal valor) {
        boolean cartao = forma == FormaPagamento.CREDITO || forma == FormaPagamento.DEBITO;
        if (!cartao) {
            if (percentual != null || valor != null) {
                throw new IllegalArgumentException(
                        "A taxa só se aplica a cartão de crédito ou débito.");
            }
            this.taxaPercentual = null;
            this.taxaValor = null;
            return;
        }
        if (valor == null && percentual != null) {
            valor = valorTotal.multiply(percentual).divide(CEM, 2, RoundingMode.HALF_UP);
        } else if (percentual == null && valor != null && valorTotal.signum() > 0) {
            percentual = valor.multiply(CEM).divide(valorTotal, 2, RoundingMode.HALF_UP);
        }
        this.taxaPercentual = percentual;
        this.taxaValor = valor;
    }
}