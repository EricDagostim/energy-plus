package br.com.energyplus.repository;

import br.com.energyplus.model.UnidadeConsumidora;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeConsumidoraRepository extends JpaRepository<UnidadeConsumidora, Long> {

    Page<UnidadeConsumidora> findByClienteId(Long clienteId, Pageable pageable);

    boolean existsByClienteId(Long clienteId);

    boolean existsByCodigoInstalacao(String codigoInstalacao);

    boolean existsByCodigoInstalacaoAndIdNot(String codigoInstalacao, Long id);
}
