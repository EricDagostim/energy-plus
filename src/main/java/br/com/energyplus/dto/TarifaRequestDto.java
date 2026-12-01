package br.com.energyplus.dto;

import br.com.energyplus.model.ClasseConsumo;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TarifaRequestDto(
        @NotBlank @Size(max = 100) String nome,
        @NotNull ClasseConsumo classe,
        @NotNull @Positive @Digits(integer = 6, fraction = 4) BigDecimal valorKwh,
        @NotNull LocalDate vigenciaInicio,
        LocalDate vigenciaFim
) {
}
