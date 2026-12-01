package br.com.energyplus.mapper;

import br.com.energyplus.dto.TarifaRequestDto;
import br.com.energyplus.dto.TarifaResponseDto;
import br.com.energyplus.model.Tarifa;
import org.springframework.stereotype.Component;

@Component
public class TarifaMapper {

    public Tarifa toEntity(TarifaRequestDto dto) {
        Tarifa tarifa = new Tarifa();
        atualizar(tarifa, dto);
        return tarifa;
    }

    public void atualizar(Tarifa tarifa, TarifaRequestDto dto) {
        tarifa.setNome(dto.nome());
        tarifa.setClasse(dto.classe());
        tarifa.setValorKwh(dto.valorKwh());
        tarifa.setVigenciaInicio(dto.vigenciaInicio());
        tarifa.setVigenciaFim(dto.vigenciaFim());
    }

    public TarifaResponseDto toResponse(Tarifa tarifa) {
        return new TarifaResponseDto(
                tarifa.getId(),
                tarifa.getNome(),
                tarifa.getClasse(),
                tarifa.getValorKwh(),
                tarifa.getVigenciaInicio(),
                tarifa.getVigenciaFim()
        );
    }
}
