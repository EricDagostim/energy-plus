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
    public LeituraResponseDto atualizar(Long id, LeituraRequestDto dto, Long clienteId) {
        Leitura leitura = buscarDoCliente(id, clienteId);
        Long unidadeId = leitura.getUnidadeConsumidora().getId();

        if (!unidadeId.equals(dto.unidadeId())) {
            throw new RegraNegocioException("A leitura não pode ser transferida para outra unidade consumidora");
        }

        if (leituraRepository.existsByUnidadeConsumidoraIdAndDataLeituraAndIdNot(
                unidadeId, dto.dataLeitura(), id)) {
            throw new ConflitoException("A unidade já possui uma leitura nesta data");
        }

        Leitura anteriorAntiga = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndIdNotAndDataLeituraBeforeOrderByDataLeituraDesc(
                        unidadeId, id, leitura.getDataLeitura())
                .orElse(null);
        Leitura seguinteAntiga = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndIdNotAndDataLeituraAfterOrderByDataLeituraAsc(
                        unidadeId, id, leitura.getDataLeitura())
                .orElse(null);

        Leitura anteriorNova = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndIdNotAndDataLeituraBeforeOrderByDataLeituraDesc(
                        unidadeId, id, dto.dataLeitura())
                .orElse(null);
        Leitura seguinteNova = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndIdNotAndDataLeituraAfterOrderByDataLeituraAsc(
                        unidadeId, id, dto.dataLeitura())
                .orElse(null);

        if (anteriorNova != null
                && dto.valorMedidor().compareTo(anteriorNova.getValorMedidor()) < 0) {
            throw new RegraNegocioException("O valor do medidor não pode ser menor que o da leitura anterior");
        }
        if (seguinteNova != null
                && dto.valorMedidor().compareTo(seguinteNova.getValorMedidor()) > 0) {
            throw new RegraNegocioException("O valor do medidor não pode ser maior que o da leitura seguinte");
        }

        leituraMapper.atualizar(leitura, dto);
        leitura.setConsumoKwh(anteriorNova == null
                ? BigDecimal.ZERO
                : dto.valorMedidor().subtract(anteriorNova.getValorMedidor()));

        if (seguinteNova != null) {
            seguinteNova.setConsumoKwh(seguinteNova.getValorMedidor().subtract(dto.valorMedidor()));
        }

        if (seguinteAntiga != null
                && (seguinteNova == null || !seguinteAntiga.getId().equals(seguinteNova.getId()))) {
            seguinteAntiga.setConsumoKwh(anteriorAntiga == null
                    ? BigDecimal.ZERO
                    : seguinteAntiga.getValorMedidor().subtract(anteriorAntiga.getValorMedidor()));
        }

        return leituraMapper.toResponse(leitura);
    }

    @Transactional
    public void excluir(Long id, Long clienteId) {
        Leitura leitura = buscarDoCliente(id, clienteId);
        Long unidadeId = leitura.getUnidadeConsumidora().getId();

        Leitura anterior = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndIdNotAndDataLeituraBeforeOrderByDataLeituraDesc(
                        unidadeId, id, leitura.getDataLeitura())
                .orElse(null);
        Leitura seguinte = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndIdNotAndDataLeituraAfterOrderByDataLeituraAsc(
                        unidadeId, id, leitura.getDataLeitura())
                .orElse(null);

        leituraRepository.delete(leitura);

        if (seguinte != null) {
            seguinte.setConsumoKwh(anterior == null
                    ? BigDecimal.ZERO
                    : seguinte.getValorMedidor().subtract(anterior.getValorMedidor()));
        }
    }

    @Transactional
    public LeituraResponseDto criar(LeituraRequestDto dto, Long clienteId) {
        UnidadeConsumidora unidade = unidadeService.buscarDoCliente(dto.unidadeId(), clienteId);
        if (leituraRepository.existsByUnidadeConsumidoraIdAndDataLeitura(unidade.getId(), dto.dataLeitura())) {
            throw new ConflitoException("A unidade já possui uma leitura nesta data");
        }

        Leitura anterior = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndDataLeituraBeforeOrderByDataLeituraDesc(
                        unidade.getId(), dto.dataLeitura())
                .orElse(null);
        Leitura seguinte = leituraRepository
                .findFirstByUnidadeConsumidoraIdAndDataLeituraAfterOrderByDataLeituraAsc(
                        unidade.getId(), dto.dataLeitura())
                .orElse(null);

        if (anterior != null && dto.valorMedidor().compareTo(anterior.getValorMedidor()) < 0) {
            throw new RegraNegocioException("O valor do medidor não pode ser menor que o da leitura anterior");
        }
        if (seguinte != null && dto.valorMedidor().compareTo(seguinte.getValorMedidor()) > 0) {
            throw new RegraNegocioException("O valor do medidor não pode ser maior que o da leitura seguinte");
        }

        Leitura leitura = leituraMapper.toEntity(dto);
        leitura.setUnidadeConsumidora(unidade);
        leitura.setConsumoKwh(anterior == null
                ? BigDecimal.ZERO
                : dto.valorMedidor().subtract(anterior.getValorMedidor()));

        Leitura salva = leituraRepository.save(leitura);

        if (seguinte != null) {
            seguinte.setConsumoKwh(seguinte.getValorMedidor().subtract(dto.valorMedidor()));
        }

        return leituraMapper.toResponse(salva);
    }
}
