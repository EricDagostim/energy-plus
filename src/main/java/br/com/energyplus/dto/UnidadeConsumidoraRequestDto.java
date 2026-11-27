package br.com.energyplus.dto;

import br.com.energyplus.model.ClasseConsumo;
import br.com.energyplus.model.TipoLigacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UnidadeConsumidoraRequestDto(
        @NotBlank String codigoInstalacao,
        @NotBlank String logradouro,
        @NotBlank String numero,
        @NotBlank String cidade,
        @NotBlank @Pattern(regexp = "[A-Z]{2}") String uf,
        @NotBlank @Pattern(regexp = "\\d{8}") String cep,
        @NotNull ClasseConsumo classe,
        @NotNull TipoLigacao tipoLigacao,
        @NotNull Boolean ativa
) {
}
