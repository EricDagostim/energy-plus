package br.com.energyplus.mapper;

import br.com.energyplus.dto.ClienteRequestDto;
import br.com.energyplus.dto.ClienteResponseDto;
import br.com.energyplus.dto.ClienteResumoDto;
import br.com.energyplus.dto.RegistroRequestDto;
import br.com.energyplus.model.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(RegistroRequestDto dto) {
        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setDocumento(dto.documento());
        cliente.setTipo(dto.tipo());
        cliente.setEmail(dto.email());
        cliente.setTelefone(dto.telefone());
        return cliente;
    }

    public void atualizar(Cliente cliente, ClienteRequestDto dto) {
        cliente.setNome(dto.nome());
        cliente.setDocumento(dto.documento());
        cliente.setTipo(dto.tipo());
        cliente.setEmail(dto.email());
        cliente.setTelefone(dto.telefone());
    }

    public ClienteResponseDto toResponse(Cliente cliente) {
        return new ClienteResponseDto(
                cliente.getId(),
                cliente.getNome(),
                cliente.getDocumento(),
                cliente.getTipo(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getDataCadastro()
        );
    }

    public ClienteResumoDto toResumo(Cliente cliente) {
        return new ClienteResumoDto(cliente.getId(), cliente.getNome(), cliente.getTipo());
    }
}
