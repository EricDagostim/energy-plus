package br.com.energyplus.dto;

import br.com.energyplus.model.ClasseConsumo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TarifaResponseDto(
        Long id,
        String nome,
        ClasseConsumo classe,
        BigDecimal valorKwh,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFim
) {
}
