package br.com.energyplus.service;

import br.com.energyplus.dto.LeituraRequestDto;
import br.com.energyplus.dto.LeituraResponseDto;
import br.com.energyplus.exception.AcessoNegadoException;
import br.com.energyplus.exception.ConflitoException;
import br.com.energyplus.exception.RecursoNaoEncontradoException;
import br.com.energyplus.exception.RegraNegocioException;
import br.com.energyplus.mapper.LeituraMapper;
import br.com.energyplus.model.Leitura;
import br.com.energyplus.model.UnidadeConsumidora;
import br.com.energyplus.repository.LeituraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class LeituraService {

    private final LeituraRepository leituraRepository;
    private final UnidadeConsumidoraService unidadeService;
    private final LeituraMapper leituraMapper;

    public LeituraService(LeituraRepository leituraRepository, UnidadeConsumidoraService unidadeService,
                          LeituraMapper leituraMapper) {
        this.leituraRepository = leituraRepository;
        this.unidadeService = unidadeService;
        this.leituraMapper = leituraMapper;
    }

    @Transactional(readOnly = true)
    public Page<LeituraResponseDto> listar(Long unidadeId, Long clienteId, Pageable pageable) {
        if (unidadeId == null) {
            return leituraRepository.findByUnidadeConsumidoraClienteId(clienteId, pageable).map(leituraMapper::toResponse);
        }
        unidadeService.buscarDoCliente(unidadeId, clienteId);
        return leituraRepository.findByUnidadeConsumidoraId(unidadeId, pageable).map(leituraMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public LeituraResponseDto buscar(Long id, Long clienteId) {
        return leituraMapper.toResponse(buscarDoCliente(id, clienteId));
    }

    Leitura buscarDoCliente(Long id, Long clienteId) {
        Leitura leitura = leituraRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Leitura não encontrada"));
        if (!leitura.getUnidadeConsumidora().getCliente().getId().equals(clienteId)) {
            throw new AcessoNegadoException("A leitura não pertence ao cliente autenticado");
        }
        return leitura;
    }

    @Transactional
    public LeituraResponseDto criar(LeituraRequestDto dto, Long clienteId) {
        UnidadeConsumidora unidade = unidadeService.buscarDoCliente(dto.unidadeId(), clienteId);
        if (leituraRepository.existsByUnidadeConsumidoraIdAndDataLeitura(unidade.getId(), dto.dataLeitura())) {
            throw new ConflitoException("A unidade já possui uma leitura nesta data");
        }
        BigDecimal valorAnterior = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndDataLeituraBeforeOrderByDataLeituraDesc(unidade.getId(), dto.dataLeitura())
                .map(Leitura::getValorMedidor)
                .orElse(dto.valorMedidor());
        if (dto.valorMedidor().compareTo(valorAnterior) < 0) {
            throw new RegraNegocioException("O valor do medidor não pode ser menor que o da leitura anterior");
        }
        Leitura leitura = leituraMapper.toEntity(dto);
        leitura.setUnidadeConsumidora(unidade);
        leitura.setConsumoKwh(dto.valorMedidor().subtract(valorAnterior));
        return leituraMapper.toResponse(leituraRepository.save(leitura));
    }
}
