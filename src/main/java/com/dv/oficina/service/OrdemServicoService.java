package com.dv.oficina.service;

import com.dv.oficina.dto.OrdemServicoResumo;
import com.dv.oficina.dto.request.OrdemServicoRequest;
import com.dv.oficina.dto.response.ItemResponse;
import com.dv.oficina.dto.response.OrdemServicoResponse;
import com.dv.oficina.model.Cliente;
import com.dv.oficina.model.ItemServico;
import com.dv.oficina.model.OrdemServico;
import com.dv.oficina.model.TipoItem;
import com.dv.oficina.repository.ClienteRepository;
import com.dv.oficina.repository.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class OrdemServicoService {

    private static final String CODIGO_GENERICO = "000";
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final ClienteRepository clienteRepository;
    private final OrdemServicoRepository ordemServicoRepository;

    @Transactional
    public OrdemServicoResponse criar(OrdemServicoRequest request) {
        String telefone = apenasDigitos(request.telefone());

        Cliente cliente = clienteRepository.findByTelefone(telefone)
                .orElseGet(() -> {
                    Cliente novo = new Cliente();
                    novo.setNome(maiusculo(request.nomeCliente()));
                    novo.setTelefone(telefone);
                    return clienteRepository.save(novo);
                });

        OrdemServico os = new OrdemServico();
        os.setCliente(cliente);
        os.setPlaca(normalizarPlaca(request.placa()));
        os.setModelo(maiusculoOuNulo(request.modelo()));
        os.setKm(request.km());
        os.setObservacoes(textoOuNulo(request.observacoes()));

        if (request.pecas() != null) {
            request.pecas().forEach(p -> {
                ItemServico item = new ItemServico();
                item.setTipo(TipoItem.PECA);
                item.setDescricao(maiusculo(p.descricao()));
                item.setCodigo(codigoOuGenerico(p.codigo()));
                item.setQuantidade(p.quantidade());
                item.setCustoUnitario(p.custoUnitario());
                item.setValorUnitario(p.valorUnitario());
                item.setNumeroNota(textoOuNulo(p.numeroNota()));
                os.adicionarItem(item);
            });
        }

        if (request.servicos() != null) {
            request.servicos().forEach(s -> {
                ItemServico item = new ItemServico();
                item.setTipo(TipoItem.SERVICO);
                item.setDescricao(maiusculo(s.descricao()));
                item.setQuantidade(s.quantidade());
                item.setValorUnitario(s.valorUnitario());
                os.adicionarItem(item);
            });
        }

        os.recalcularTotal();

        return paraResponse(ordemServicoRepository.save(os));
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscarPorId(Long id) {
        OrdemServico os = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ordem de serviço não encontrada: " + id));
        return paraResponse(os);
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResumo> listar(String busca) {
        var pagina = PageRequest.of(0, 50);
        String termo = busca == null ? "" : busca.trim();

        List<OrdemServico> resultado;
        if (termo.isEmpty()) {
            resultado = ordemServicoRepository.findAllByOrderByDataAberturaDesc(pagina);
        } else {
            boolean pareceTelefone = termo.matches("[\\d\\s()+.\\-]+");
            String digitos = pareceTelefone ? apenasDigitos(termo) : "";
            resultado = ordemServicoRepository.buscar(termo, digitos, pagina);
        }

        return resultado.stream()
                .map(os -> new OrdemServicoResumo(
                        os.getId(),
                        os.getCliente().getNome(),
                        os.getPlaca(),
                        os.getDataAbertura(),
                        os.getValorTotal()))
                .toList();
    }

    private OrdemServicoResponse paraResponse(OrdemServico os) {
        var itens = os.getItens().stream()
                .map(i -> new ItemResponse(
                        i.getTipo(), i.getDescricao(), i.getQuantidade(),
                        i.getValorUnitario(), i.getSubtotal(),
                        i.getCodigo(), i.getCustoUnitario(), i.getNumeroNota()))
                .toList();

        return new OrdemServicoResponse(
                os.getId(),
                os.getCliente().getNome(),
                os.getCliente().getTelefone(),
                os.getPlaca(),
                os.getModelo(),
                os.getKm(),
                os.getObservacoes(),
                os.getDataAbertura(),
                itens,
                os.getValorTotal(),
                os.getCustoTotal(),
                os.getLucro());
    }

    private String textoOuNulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private String maiusculo(String texto) {
        return texto.trim().toUpperCase(PT_BR);
    }

    private String maiusculoOuNulo(String texto) {
        String limpo = textoOuNulo(texto);
        return limpo == null ? null : limpo.toUpperCase(PT_BR);
    }

    private String normalizarPlaca(String placa) {
        return placa.replaceAll("[^A-Za-z0-9]", "").toUpperCase(PT_BR);
    }

    private String codigoOuGenerico(String codigo) {
        return (codigo == null || codigo.isBlank())
                ? CODIGO_GENERICO
                : codigo.trim().toUpperCase(PT_BR);
    }

    private String apenasDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }
}