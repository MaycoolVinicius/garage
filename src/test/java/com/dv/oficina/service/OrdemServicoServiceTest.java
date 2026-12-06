package com.dv.oficina.service;

import com.dv.oficina.dto.request.OrdemServicoRequest;
import com.dv.oficina.dto.request.PecaRequest;
import com.dv.oficina.dto.request.ServicoRequest;
import com.dv.oficina.dto.response.OrdemServicoResponse;
import com.dv.oficina.model.Cliente;
import com.dv.oficina.model.ItemServico;
import com.dv.oficina.model.OrdemServico;
import com.dv.oficina.model.TipoItem;
import com.dv.oficina.repository.ClienteRepository;
import com.dv.oficina.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdemServicoServiceTest {

    @Mock ClienteRepository clienteRepository;
    @Mock OrdemServicoRepository ordemServicoRepository;
    @InjectMocks OrdemServicoService service;

    @Test
    void buscaOClientePeloTelefoneApenasComDigitos() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        service.criar(request("Maria", "(41) 99999-0000", "abc1d23", null, null, servicoSimples()));

        verify(clienteRepository).findByTelefone("41999990000");
    }

    @Test
    void reaproveitaClienteExistenteEmVezDeCriarOutro() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        OrdemServicoResponse resposta = service.criar(
                request("Nome Diferente", "41999990000", "abc1d23", null, null, servicoSimples()));

        verify(clienteRepository, never()).save(any());
        assertThat(resposta.nomeCliente()).isEqualTo("Maria");
    }

    @Test
    void criaClienteNovoComTelefoneSoComDigitosENomeSemEspacos() {
        when(clienteRepository.findByTelefone("41999990000")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        salvarOsRetornandoOMesmoObjeto();

        service.criar(request("  Joao  ", "(41) 99999-0000", "abc1d23", null, null, servicoSimples()));

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).save(captor.capture());
        assertThat(captor.getValue().getNome()).isEqualTo("JOAO");
        assertThat(captor.getValue().getTelefone()).isEqualTo("41999990000");
    }

    @Test
    void gravaAPlacaEmMaiusculasESemEspacos() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        OrdemServicoResponse resposta = service.criar(
                request("Maria", "41999990000", "  abc1d23 ", null, null, servicoSimples()));

        assertThat(resposta.placa()).isEqualTo("ABC1D23");
    }

    @Test
    void modeloEObservacoesEmBrancoViramNulo() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        service.criar(request("Maria", "41999990000", "abc1d23", "   ", "", servicoSimples()));

        ArgumentCaptor<OrdemServico> captor = ArgumentCaptor.forClass(OrdemServico.class);
        verify(ordemServicoRepository).save(captor.capture());
        assertThat(captor.getValue().getModelo()).isNull();
        assertThat(captor.getValue().getObservacoes()).isNull();
    }

    @Test
    void totalEhCalculadoNoServidorASomarOsItens() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        OrdemServicoResponse resposta = service.criar(requestCompleto(
                List.of(new PecaRequest("Pastilha", "PS-10", 2,
                        new BigDecimal("20.00"), new BigDecimal("35.50"), null)),
                List.of(new ServicoRequest("Alinhamento", 1, new BigDecimal("80.00")))));

        assertThat(resposta.valorTotal()).isEqualByComparingTo("151.00");
    }

    @Test
    void pecaSemCodigoRecebeCodigoGenerico000() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        service.criar(requestCompleto(
                List.of(new PecaRequest("Válvula", "  ", 1,
                        new BigDecimal("3.00"), new BigDecimal("7.50"), "  ")),
                List.of()));

        ItemServico item = osSalva().getItens().get(0);
        assertThat(item.getTipo()).isEqualTo(TipoItem.PECA);
        assertThat(item.getCodigo()).isEqualTo("000");
        assertThat(item.getNumeroNota()).isNull();
        assertThat(item.getCustoUnitario()).isEqualByComparingTo("3.00");
    }

    @Test
    void custoETotalDeCustoELucroSaoCalculadosNoServidor() {
        when(clienteRepository.findByTelefone("41999990000"))
                .thenReturn(Optional.of(cliente("Maria", "41999990000")));
        salvarOsRetornandoOMesmoObjeto();

        OrdemServicoResponse resposta = service.criar(requestCompleto(
                List.of(new PecaRequest("Pneu", "PN-1", 2,
                        new BigDecimal("60.00"), new BigDecimal("100.00"), "NF-1")),
                List.of(new ServicoRequest("Montagem", 1, new BigDecimal("50.00")))));

        assertThat(resposta.valorTotal()).isEqualByComparingTo("250.00");
        assertThat(resposta.custoTotal()).isEqualByComparingTo("120.00");
        assertThat(resposta.lucro()).isEqualByComparingTo("130.00");
    }

    private OrdemServico osSalva() {
        ArgumentCaptor<OrdemServico> captor = ArgumentCaptor.forClass(OrdemServico.class);
        verify(ordemServicoRepository).save(captor.capture());
        return captor.getValue();
    }

    private void salvarOsRetornandoOMesmoObjeto() {
        when(ordemServicoRepository.save(any(OrdemServico.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    private Cliente cliente(String nome, String telefone) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setTelefone(telefone);
        return c;
    }

    private ServicoRequest servicoSimples() {
        return new ServicoRequest("Alinhamento", 1, new BigDecimal("100.00"));
    }

    private OrdemServicoRequest request(String nome, String telefone, String placa,
                                        String modelo, String observacoes,
                                        ServicoRequest... servicos) {
        return new OrdemServicoRequest(nome, telefone, placa, modelo, null, observacoes,
                List.of(), List.of(servicos));
    }

    private OrdemServicoRequest requestCompleto(List<PecaRequest> pecas,
                                                List<ServicoRequest> servicos) {
        return new OrdemServicoRequest("Maria", "41999990000", "abc1d23", null, null, null,
                pecas, servicos);
    }

    @Test
    void nomeModeloEDescricoesSaoGravadosEmMaiusculas() {
        when(clienteRepository.findByTelefone("41999990000")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        salvarOsRetornandoOMesmoObjeto();

        service.criar(new OrdemServicoRequest(
                "  joão da silva ", "41999990000", "abc-1d23", "gol 1.0 ação", null, null,
                List.of(new PecaRequest("pastilha de freio", "ps-10", 1,
                        new BigDecimal("20.00"), new BigDecimal("35.50"), null)),
                List.of(new ServicoRequest("alinhamento", 1, new BigDecimal("80.00")))));

        OrdemServico os = osSalva();
        assertThat(os.getCliente().getNome()).isEqualTo("JOÃO DA SILVA");
        assertThat(os.getPlaca()).isEqualTo("ABC1D23");
        assertThat(os.getModelo()).isEqualTo("GOL 1.0 AÇÃO");
        assertThat(os.getItens().get(0).getDescricao()).isEqualTo("PASTILHA DE FREIO");
        assertThat(os.getItens().get(0).getCodigo()).isEqualTo("PS-10");
        assertThat(os.getItens().get(1).getDescricao()).isEqualTo("ALINHAMENTO");
    }
}