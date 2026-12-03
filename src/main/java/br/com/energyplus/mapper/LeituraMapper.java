package br.com.energyplus.mapper;

import br.com.energyplus.dto.LeituraRequestDto;
import br.com.energyplus.dto.LeituraResponseDto;
import br.com.energyplus.model.Leitura;
import org.springframework.stereotype.Component;

@Component
public class LeituraMapper {

    public Leitura toEntity(LeituraRequestDto dto) {
        Leitura leitura = new Leitura();
        leitura.setDataLeitura(dto.dataLeitura());
        leitura.setValorMedidor(dto.valorMedidor());
        leitura.setTipo(dto.tipo());
        leitura.setObservacao(dto.observacao());
        return leitura;
    }

    public void atualizar(Leitura leitura, LeituraRequestDto dto) {
        leitura.setDataLeitura(dto.dataLeitura());
        leitura.setValorMedidor(dto.valorMedidor());
        leitura.setTipo(dto.tipo());
        leitura.setObservacao(dto.observacao());
    }

    public LeituraResponseDto toResponse(Leitura leitura) {
        return new LeituraResponseDto(
                leitura.getId(),
                leitura.getUnidadeConsumidora().getId(),
                leitura.getDataLeitura(),
                leitura.getValorMedidor(),
                leitura.getConsumoKwh(),
                leitura.getTipo(),
                leitura.getObservacao()
        );
    }
}
