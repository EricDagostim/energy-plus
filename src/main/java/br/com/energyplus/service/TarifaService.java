package br.com.energyplus.service;

import br.com.energyplus.dto.TarifaRequestDto;
import br.com.energyplus.dto.TarifaResponseDto;
import br.com.energyplus.exception.RecursoNaoEncontradoException;
import br.com.energyplus.exception.RegraNegocioException;
import br.com.energyplus.mapper.TarifaMapper;
import br.com.energyplus.model.ClasseConsumo;
import br.com.energyplus.model.Tarifa;
import br.com.energyplus.repository.TarifaRepository;
import br.com.energyplus.repository.TarifaSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class TarifaService {

    private final TarifaRepository tarifaRepository;
    private final TarifaMapper tarifaMapper;

    public TarifaService(TarifaRepository tarifaRepository, TarifaMapper tarifaMapper) {
        this.tarifaRepository = tarifaRepository;
        this.tarifaMapper = tarifaMapper;
    }

    @Transactional(readOnly = true)
    public Page<TarifaResponseDto> listar(ClasseConsumo classe, LocalDate vigenteEm, Pageable pageable) {
        return tarifaRepository.findAll(TarifaSpecifications.filtrar(classe, vigenteEm), pageable)
                .map(tarifaMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TarifaResponseDto buscar(Long id) {
        return tarifaMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public TarifaResponseDto criar(TarifaRequestDto dto) {
        validarVigencia(dto);
        return tarifaMapper.toResponse(tarifaRepository.save(tarifaMapper.toEntity(dto)));
    }

    @Transactional
    public TarifaResponseDto atualizar(Long id, TarifaRequestDto dto) {
        Tarifa tarifa = buscarEntidade(id);
        validarVigencia(dto);
        tarifaMapper.atualizar(tarifa, dto);
        return tarifaMapper.toResponse(tarifa);
    }

    @Transactional
    public void excluir(Long id) {
        tarifaRepository.delete(buscarEntidade(id));
    }

    private Tarifa buscarEntidade(Long id) {
        return tarifaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarifa não encontrada"));
    }

    private void validarVigencia(TarifaRequestDto dto) {
        if (dto.vigenciaFim() != null && !dto.vigenciaFim().isAfter(dto.vigenciaInicio())) {
            throw new RegraNegocioException("O fim da vigência deve ser posterior ao início");
        }
    }
}
