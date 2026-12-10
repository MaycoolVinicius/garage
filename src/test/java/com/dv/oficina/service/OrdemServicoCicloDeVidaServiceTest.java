package com.dv.oficina.service;

import com.dv.oficina.dto.request.CancelarRequest;
import com.dv.oficina.dto.request.EncerrarRequest;
import com.dv.oficina.dto.request.RecebimentoRequest;
import com.dv.oficina.exception.RegraDeNegocioException;
import com.dv.oficina.model.*;
import com.dv.oficina.repository.ClienteRepository;
import com.dv.oficina.repository.OrdemServicoRepository;
import com.dv.oficina.repository.OsHistoricoStatusRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdemServicoCicloDeVidaServiceTest {

    @Mock
    ClienteRepository clienteRepository;
    @Mock
    OrdemServicoRepository ordemServicoRepository;
    @Mock
    OsHistoricoStatusRepository historicoRepository;

    @InjectMocks
    OrdemServicoService service;

    private OrdemServico osAberta() {
        Cliente cliente = new Cliente();
        cliente.setNome("JOAO");
        cliente.setTelefone("11999999999");

        ItemServico item = new ItemServico();
        item.setTipo(TipoItem.SERVICO);
        item.setDescricao("ALINHAMENTO");
        item.setQuantidade(1);
        item.setValorUnitario(new BigDecimal("100.00"));

        OrdemServico os = new OrdemServico();
        os.setCliente(cliente);
        os.setPlaca("ABC1D23");
        os.adicionarItem(item);
        os.recalcularTotal();
        return os;
    }

    private OsHistoricoStatus historicoGravado() {
        ArgumentCaptor<OsHistoricoStatus> captor =
                ArgumentCaptor.forClass(OsHistoricoStatus.class);
        verify(historicoRepository).save(captor.capture());
        return captor.getValue();
    }

    @Test
    void encerrarAVistaGravaHistoricoDeAbertaParaEncerrada() {
        OrdemServico os = osAberta();
        when(ordemServicoRepository.findById(1L)).thenReturn(Optional.of(os));

        var resp = service.encerrar(1L,
                new EncerrarRequest(false, null, FormaPagamento.PIX, null, null));

        assertThat(resp.status()).isEqualTo(StatusOs.ENCERRADA);
        OsHistoricoStatus h = historicoGravado();
        assertThat(h.getStatusAnterior()).isEqualTo(StatusOs.ABERTA);
        assertThat(h.getStatusNovo()).isEqualTo(StatusOs.ENCERRADA);
        assertThat(h.getMotivo()).isNull();
    }

    @Test
    void encerrarOsJaEncerradaFalhaESemGravarHistorico() {
        OrdemServico os = osAberta();
        os.encerrarAVista(FormaPagamento.PIX, null, null, LocalDateTime.now());
        when(ordemServicoRepository.findById(1L)).thenReturn(Optional.of(os));

        assertThatThrownBy(() -> service.encerrar(1L,
                new EncerrarRequest(false, null, FormaPagamento.PIX, null, null)))
                .isInstanceOf(RegraDeNegocioException.class);

        verify(historicoRepository, never()).save(any());
    }

    @Test
    void cancelarGravaOMotivoNoHistorico() {
        OrdemServico os = osAberta();
        when(ordemServicoRepository.findById(1L)).thenReturn(Optional.of(os));

        service.cancelar(1L, new CancelarRequest("Cliente desistiu"));

        OsHistoricoStatus h = historicoGravado();
        assertThat(h.getStatusNovo()).isEqualTo(StatusOs.CANCELADA);
        assertThat(h.getMotivo()).isEqualTo("Cliente desistiu");
    }

    @Test
    void reabrirGravaHistoricoDeEncerradaParaAberta() {
        OrdemServico os = osAberta();
        os.encerrarAVista(FormaPagamento.PIX, null, null, LocalDateTime.now());
        when(ordemServicoRepository.findById(1L)).thenReturn(Optional.of(os));

        service.reabrir(1L);

        OsHistoricoStatus h = historicoGravado();
        assertThat(h.getStatusAnterior()).isEqualTo(StatusOs.ENCERRADA);
        assertThat(h.getStatusNovo()).isEqualTo(StatusOs.ABERTA);
    }

    @Test
    void receberNaoGravaHistoricoEUsaHojeQuandoSemData() {
        OrdemServico os = osAberta();
        os.encerrarAPrazo(LocalDate.now().plusDays(15), LocalDateTime.now());
        when(ordemServicoRepository.findById(1L)).thenReturn(Optional.of(os));

        var resp = service.receber(1L,
                new RecebimentoRequest(FormaPagamento.PIX, null, null, null));

        assertThat(resp.dataRecebimento()).isEqualTo(LocalDate.now());
        assertThat(resp.formaPagamento()).isEqualTo(FormaPagamento.PIX);
        verify(historicoRepository, never()).save(any());
    }

    @Test
    void osInexistenteDa404() {
        when(ordemServicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reabrir(99L))
                .isInstanceOf(ResponseStatusException.class);

        verify(historicoRepository, never()).save(any());
    }
}
