package br.com.energyplus.dto;

import br.com.energyplus.model.TipoLeitura;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LeituraRequestDto(
        @NotNull Long unidadeId,
        @NotNull @PastOrPresent LocalDate dataLeitura,
        @NotNull @PositiveOrZero BigDecimal valorMedidor,
        @NotNull TipoLeitura tipo,
        @Size(max = 255) String observacao
) {
}
