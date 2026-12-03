package br.com.energyplus.controller;

import br.com.energyplus.dto.LeituraRequestDto;
import br.com.energyplus.dto.LeituraResponseDto;
import br.com.energyplus.service.LeituraService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

@RestController
@RequestMapping("/leituras")
public class LeituraController {

    private final LeituraService leituraService;

    public LeituraController(LeituraService leituraService) {
        this.leituraService = leituraService;
    }

    @GetMapping
    public Page<LeituraResponseDto> listar(@AuthenticationPrincipal Jwt jwt,
                                           @RequestParam(required = false) Long unidadeId,
                                           @PageableDefault(size = 10, sort = "dataLeitura", direction = Sort.Direction.DESC) Pageable pageable) {
        return leituraService.listar(unidadeId, Long.valueOf(jwt.getSubject()), pageable);
    }

    @GetMapping("/{id}")
    public LeituraResponseDto buscar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return leituraService.buscar(id, Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/{id}")
    public LeituraResponseDto atualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                        @RequestBody @Valid LeituraRequestDto dto) {
        return leituraService.atualizar(id, dto, Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        leituraService.excluir(id, Long.valueOf(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeituraResponseDto criar(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid LeituraRequestDto dto) {
        return leituraService.criar(dto, Long.valueOf(jwt.getSubject()));
    }
}
