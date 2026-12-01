package br.com.energyplus.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank @Email String email,
        @NotBlank String senha
) {

    @Override
    public String toString() {
        return "LoginRequestDto[email=" + email + "]";
    }
}
