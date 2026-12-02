package br.com.energyplus.controller;

import br.com.energyplus.dto.UnidadeConsumidoraRequestDto;
import br.com.energyplus.dto.UnidadeConsumidoraResponseDto;
import br.com.energyplus.service.UnidadeConsumidoraService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/unidades")
public class UnidadeConsumidoraController {

    private final UnidadeConsumidoraService unidadeService;

    public UnidadeConsumidoraController(UnidadeConsumidoraService unidadeService) {
        this.unidadeService = unidadeService;
    }

    @GetMapping
    public Page<UnidadeConsumidoraResponseDto> listar(@AuthenticationPrincipal Jwt jwt,
                                                      @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return unidadeService.listar(Long.valueOf(jwt.getSubject()), pageable);
    }

    @GetMapping("/{id}")
    public UnidadeConsumidoraResponseDto buscar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return unidadeService.buscar(id, Long.valueOf(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadeConsumidoraResponseDto criar(@AuthenticationPrincipal Jwt jwt,
                                               @RequestBody @Valid UnidadeConsumidoraRequestDto dto) {
        return unidadeService.criar(dto, Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/{id}")
    public UnidadeConsumidoraResponseDto atualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                   @RequestBody @Valid UnidadeConsumidoraRequestDto dto) {
        return unidadeService.atualizar(id, dto, Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        unidadeService.excluir(id, Long.valueOf(jwt.getSubject()));
    }
}
