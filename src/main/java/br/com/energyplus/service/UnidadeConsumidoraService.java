package br.com.energyplus.service;

import br.com.energyplus.dto.UnidadeConsumidoraRequestDto;
import br.com.energyplus.dto.UnidadeConsumidoraResponseDto;
import br.com.energyplus.exception.AcessoNegadoException;
import br.com.energyplus.exception.ConflitoException;
import br.com.energyplus.exception.RecursoNaoEncontradoException;
import br.com.energyplus.mapper.UnidadeConsumidoraMapper;
import br.com.energyplus.model.UnidadeConsumidora;
import br.com.energyplus.repository.ClienteRepository;
import br.com.energyplus.repository.LeituraRepository;
import br.com.energyplus.repository.UnidadeConsumidoraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnidadeConsumidoraService {

    private final UnidadeConsumidoraRepository unidadeRepository;
    private final ClienteRepository clienteRepository;
    private final LeituraRepository leituraRepository;
    private final UnidadeConsumidoraMapper unidadeMapper;

    public UnidadeConsumidoraService(UnidadeConsumidoraRepository unidadeRepository,
                                     ClienteRepository clienteRepository,
                                     LeituraRepository leituraRepository,
                                     UnidadeConsumidoraMapper unidadeMapper) {
        this.unidadeRepository = unidadeRepository;
        this.clienteRepository = clienteRepository;
        this.leituraRepository = leituraRepository;
        this.unidadeMapper = unidadeMapper;
    }

    @Transactional(readOnly = true)
    public Page<UnidadeConsumidoraResponseDto> listar(Long clienteId, Pageable pageable) {
        return unidadeRepository.findByClienteId(clienteId, pageable).map(unidadeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UnidadeConsumidoraResponseDto buscar(Long id, Long clienteId) {
        return unidadeMapper.toResponse(buscarDoCliente(id, clienteId));
    }

    @Transactional
    public UnidadeConsumidoraResponseDto criar(UnidadeConsumidoraRequestDto dto, Long clienteId) {
        if (unidadeRepository.existsByCodigoInstalacao(dto.codigoInstalacao())) {
            throw new ConflitoException("Já existe uma unidade com este código de instalação");
        }
        UnidadeConsumidora unidade = unidadeMapper.toEntity(dto);
        unidade.setCliente(clienteRepository.getReferenceById(clienteId));
        return unidadeMapper.toResponse(unidadeRepository.save(unidade));
    }

    @Transactional
    public UnidadeConsumidoraResponseDto atualizar(Long id, UnidadeConsumidoraRequestDto dto, Long clienteId) {
        UnidadeConsumidora unidade = buscarDoCliente(id, clienteId);
        if (unidadeRepository.existsByCodigoInstalacaoAndIdNot(dto.codigoInstalacao(), id)) {
            throw new ConflitoException("Já existe uma unidade com este código de instalação");
        }
        unidadeMapper.atualizar(unidade, dto);
        return unidadeMapper.toResponse(unidade);
    }

    @Transactional
    public void excluir(Long id, Long clienteId) {
        UnidadeConsumidora unidade = buscarDoCliente(id, clienteId);
        if (leituraRepository.existsByUnidadeConsumidoraId(id)) {
            throw new ConflitoException("Não é possível excluir uma unidade que já tem leituras");
        }
        unidadeRepository.delete(unidade);
    }

    UnidadeConsumidora buscarDoCliente(Long id, Long clienteId) {
        UnidadeConsumidora unidade = unidadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Unidade consumidora não encontrada"));
        if (!unidade.getCliente().getId().equals(clienteId)) {
            throw new AcessoNegadoException("A unidade consumidora não pertence ao cliente autenticado");
        }
        return unidade;
    }
}
