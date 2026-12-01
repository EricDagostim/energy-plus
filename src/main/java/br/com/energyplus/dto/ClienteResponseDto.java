package br.com.energyplus.dto;

import br.com.energyplus.model.TipoCliente;

import java.time.LocalDateTime;

public record ClienteResponseDto(
        Long id,
        String nome,
        String documento,
        TipoCliente tipo,
        String email,
        String telefone,
        LocalDateTime dataCadastro
) {
}
