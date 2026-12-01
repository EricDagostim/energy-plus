package br.com.energyplus.controller;

import br.com.energyplus.dto.ClienteResumoDto;
import br.com.energyplus.model.TipoCliente;
import br.com.energyplus.service.ClienteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
}
