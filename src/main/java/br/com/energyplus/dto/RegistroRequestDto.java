package br.com.energyplus.dto;

import br.com.energyplus.model.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroRequestDto(
        @NotBlank String nome,
        @NotBlank @Size(min = 11, max = 14) String documento,
        @NotNull TipoCliente tipo,
        @NotBlank @Email String email,
        String telefone,
        @NotBlank @Size(min = 8, max = 72) String senha
) {

    @Override
    public String toString() {
        return "RegistroRequestDto[nome=" + nome + ", email=" + email + "]";
    }
}
