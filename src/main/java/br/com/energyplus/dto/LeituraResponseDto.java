package br.com.energyplus.dto;

import br.com.energyplus.model.TipoLeitura;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LeituraResponseDto(
        Long id,
        Long unidadeId,
        LocalDate dataLeitura,
        BigDecimal valorMedidor,
        BigDecimal consumoKwh,
        TipoLeitura tipo,
        String observacao
) {
}
