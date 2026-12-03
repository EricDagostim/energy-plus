package br.com.energyplus.service;

import br.com.energyplus.dto.ClienteRequestDto;
import br.com.energyplus.dto.ClienteResponseDto;
import br.com.energyplus.dto.ClienteResumoDto;
import br.com.energyplus.exception.AcessoNegadoException;
import br.com.energyplus.exception.ConflitoException;
import br.com.energyplus.exception.RecursoNaoEncontradoException;
import br.com.energyplus.mapper.ClienteMapper;
import br.com.energyplus.model.Cliente;
import br.com.energyplus.model.TipoCliente;
import br.com.energyplus.repository.ClienteRepository;
import br.com.energyplus.repository.ClienteSpecifications;
import br.com.energyplus.repository.UnidadeConsumidoraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UnidadeConsumidoraRepository unidadeRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository,
                          UnidadeConsumidoraRepository unidadeRepository,
                          ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.unidadeRepository = unidadeRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResumoDto> listar(String nome, TipoCliente tipo, Pageable pageable) {
        return clienteRepository.findAll(ClienteSpecifications.filtrar(nome, tipo), pageable)
                .map(clienteMapper::toResumo);
    }

    @Transactional(readOnly = true)
    public ClienteResponseDto buscar(Long id, Long clienteId) {
        return clienteMapper.toResponse(buscarProprio(id, clienteId));
    }

    @Transactional
    public ClienteResponseDto atualizar(Long id, ClienteRequestDto dto, Long clienteId) {
        Cliente cliente = buscarProprio(id, clienteId);
        if (clienteRepository.existsByEmailAndIdNot(dto.email(), id)) {
            throw new ConflitoException("Já existe um cliente com este e-mail");
        }
        if (clienteRepository.existsByDocumentoAndIdNot(dto.documento(), id)) {
            throw new ConflitoException("Já existe um cliente com este documento");
        }
        clienteMapper.atualizar(cliente, dto);
        return clienteMapper.toResponse(cliente);
    }

    @Transactional
    public void excluir(Long id, Long clienteId) {
        Cliente cliente = buscarProprio(id, clienteId);
        if (unidadeRepository.existsByClienteId(id)) {
            throw new ConflitoException("Não é possível excluir um cliente que ainda tem unidades consumidoras");
        }
        clienteRepository.delete(cliente);
    }

    private Cliente buscarProprio(Long id, Long clienteId) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
        if (!cliente.getId().equals(clienteId)) {
            throw new AcessoNegadoException("O cadastro pertence a outro cliente");
        }
        return cliente;
    }
}
