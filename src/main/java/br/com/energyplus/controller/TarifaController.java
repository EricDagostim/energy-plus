package br.com.energyplus.controller;

import br.com.energyplus.dto.TarifaRequestDto;
import br.com.energyplus.dto.TarifaResponseDto;
import br.com.energyplus.model.ClasseConsumo;
import br.com.energyplus.service.TarifaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/tarifas")
public class TarifaController {

    private final TarifaService tarifaService;

    public TarifaController(TarifaService tarifaService) {
        this.tarifaService = tarifaService;
    }

    @GetMapping
    public Page<TarifaResponseDto> listar(@RequestParam(required = false) ClasseConsumo classe,
                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vigenteEm,
                                          @PageableDefault(size = 10, sort = "vigenciaInicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return tarifaService.listar(classe, vigenteEm, pageable);
    }

    @GetMapping("/{id}")
    public TarifaResponseDto buscar(@PathVariable Long id) {
        return tarifaService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TarifaResponseDto criar(@RequestBody @Valid TarifaRequestDto dto) {
        return tarifaService.criar(dto);
    }

    @PutMapping("/{id}")
    public TarifaResponseDto atualizar(@PathVariable Long id, @RequestBody @Valid TarifaRequestDto dto) {
        return tarifaService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        tarifaService.excluir(id);
    }
}
