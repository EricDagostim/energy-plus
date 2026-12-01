package br.com.energyplus.dto;

import br.com.energyplus.model.ClasseConsumo;
import br.com.energyplus.model.TipoLigacao;

public record UnidadeConsumidoraResponseDto(
        Long id,
        String codigoInstalacao,
        String logradouro,
        String numero,
        String cidade,
        String uf,
        String cep,
        ClasseConsumo classe,
        TipoLigacao tipoLigacao,
        Boolean ativa,
        Long clienteId
) {
}
