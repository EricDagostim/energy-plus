package br.com.energyplus.repository;

import br.com.energyplus.model.ClasseConsumo;
import br.com.energyplus.model.Tarifa;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class TarifaSpecifications {

    private TarifaSpecifications() {
    }

    public static Specification<Tarifa> filtrar(ClasseConsumo classe, LocalDate vigenteEm) {
        List<Specification<Tarifa>> filtros = new ArrayList<>();
        if (classe != null) {
            filtros.add((raiz, consulta, cb) -> cb.equal(raiz.get("classe"), classe));
        }
        if (vigenteEm != null) {
            filtros.add((raiz, consulta, cb) -> cb.and(
                    cb.lessThanOrEqualTo(raiz.get("vigenciaInicio"), vigenteEm),
                    cb.or(cb.isNull(raiz.get("vigenciaFim")), cb.greaterThanOrEqualTo(raiz.get("vigenciaFim"), vigenteEm))
            ));
        }
        return Specification.allOf(filtros);
    }
}
