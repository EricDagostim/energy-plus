package br.com.energyplus.controller;

import br.com.energyplus.dto.ClienteRequestDto;
import br.com.energyplus.dto.ClienteResponseDto;
import br.com.energyplus.dto.ClienteResumoDto;
import br.com.energyplus.model.TipoCliente;
import br.com.energyplus.service.ClienteService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public Page<ClienteResumoDto> listar(@RequestParam(required = false) String nome,
                                         @RequestParam(required = false) TipoCliente tipo,
                                         @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return clienteService.listar(nome, tipo, pageable);
    }

    @GetMapping("/{id}")
    public ClienteResponseDto buscar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return clienteService.buscar(id, Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/{id}")
    public ClienteResponseDto atualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                        @RequestBody @Valid ClienteRequestDto dto) {
        return clienteService.atualizar(id, dto, Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        clienteService.excluir(id, Long.valueOf(jwt.getSubject()));
    }
}
