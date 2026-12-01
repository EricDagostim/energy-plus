package br.com.energyplus.dto;

import br.com.energyplus.model.TipoCliente;

public record ClienteResumoDto(
        Long id,
        String nome,
        TipoCliente tipo
) {
}
