package br.com.energyplus.mapper;

import br.com.energyplus.dto.UnidadeConsumidoraRequestDto;
import br.com.energyplus.dto.UnidadeConsumidoraResponseDto;
import br.com.energyplus.model.UnidadeConsumidora;
import org.springframework.stereotype.Component;

@Component
public class UnidadeConsumidoraMapper {

    public UnidadeConsumidora toEntity(UnidadeConsumidoraRequestDto dto) {
        UnidadeConsumidora unidade = new UnidadeConsumidora();
        atualizar(unidade, dto);
        return unidade;
    }

    public void atualizar(UnidadeConsumidora unidade, UnidadeConsumidoraRequestDto dto) {
        unidade.setCodigoInstalacao(dto.codigoInstalacao());
        unidade.setLogradouro(dto.logradouro());
        unidade.setNumero(dto.numero());
        unidade.setCidade(dto.cidade());
        unidade.setUf(dto.uf());
        unidade.setCep(dto.cep());
        unidade.setClasse(dto.classe());
        unidade.setTipoLigacao(dto.tipoLigacao());
        unidade.setAtiva(dto.ativa());
    }

    public UnidadeConsumidoraResponseDto toResponse(UnidadeConsumidora unidade) {
        return new UnidadeConsumidoraResponseDto(
                unidade.getId(),
                unidade.getCodigoInstalacao(),
                unidade.getLogradouro(),
                unidade.getNumero(),
                unidade.getCidade(),
                unidade.getUf(),
                unidade.getCep(),
                unidade.getClasse(),
                unidade.getTipoLigacao(),
                unidade.getAtiva(),
                unidade.getCliente().getId()
        );
    }
}
