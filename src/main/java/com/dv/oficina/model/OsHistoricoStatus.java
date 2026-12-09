package com.dv.oficina.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "os_historico_status")
@Getter
@NoArgsConstructor
public class OsHistoricoStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id")
    private OrdemServico ordemServico;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior")
    private StatusOs statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo")
    private StatusOs statusNovo;

    private String motivo;

    private LocalDateTime em;

    public OsHistoricoStatus(OrdemServico os, StatusOs anterior, StatusOs novo,
                             String motivo, LocalDateTime em) {
        this.ordemServico = os;
        this.statusAnterior = anterior;
        this.statusNovo = novo;
        this.motivo = motivo;
        this.em = em;
    }
}