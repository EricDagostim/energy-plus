package br.com.energyplus.service;

import br.com.energyplus.dto.ClienteResumoDto;
import br.com.energyplus.mapper.ClienteMapper;
import br.com.energyplus.model.TipoCliente;
import br.com.energyplus.repository.ClienteRepository;
import br.com.energyplus.repository.ClienteSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResumoDto> listar(String nome, TipoCliente tipo, Pageable pageable) {
        return clienteRepository.findAll(ClienteSpecifications.filtrar(nome, tipo), pageable)
                .map(clienteMapper::toResumo);
    }
}
