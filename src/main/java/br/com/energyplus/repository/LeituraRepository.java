package br.com.energyplus.repository;

import br.com.energyplus.model.Leitura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface LeituraRepository extends JpaRepository<Leitura, Long> {

    Page<Leitura> findByUnidadeConsumidoraId(Long unidadeId, Pageable pageable);

    Page<Leitura> findByUnidadeConsumidoraClienteId(Long clienteId, Pageable pageable);

    boolean existsByUnidadeConsumidoraId(Long unidadeId);

    boolean existsByUnidadeConsumidoraIdAndDataLeitura(Long unidadeId, LocalDate dataLeitura);

    Optional<Leitura> findFirstByUnidadeConsumidoraIdAndDataLeituraBeforeOrderByDataLeituraDesc(Long unidadeId, LocalDate dataLeitura);
}
