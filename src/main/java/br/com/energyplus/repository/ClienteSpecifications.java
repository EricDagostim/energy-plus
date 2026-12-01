package br.com.energyplus.repository;

import br.com.energyplus.model.Cliente;
import br.com.energyplus.model.TipoCliente;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClienteSpecifications {

    private ClienteSpecifications() {
    }

    public static Specification<Cliente> filtrar(String nome, TipoCliente tipo) {
        List<Specification<Cliente>> filtros = new ArrayList<>();
        if (nome != null && !nome.isBlank()) {
            String termo = "%" + nome.trim().toLowerCase(Locale.ROOT) + "%";
            filtros.add((raiz, consulta, cb) -> cb.like(cb.lower(raiz.get("nome")), termo));
        }
        if (tipo != null) {
            filtros.add((raiz, consulta, cb) -> cb.equal(raiz.get("tipo"), tipo));
        }
        return Specification.allOf(filtros);
    }
}
