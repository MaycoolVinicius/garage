package com.dv.oficina.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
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
}