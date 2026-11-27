package br.com.energyplus.dto;

public record AutenticacaoResponseDto(
        String token,
        String tipo,
        long expiraEmSegundos,
        ClienteResponseDto cliente
) {
}
