package br.com.energyplus.repository;

import br.com.energyplus.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long>, JpaSpecificationExecutor<Cliente> {

    Optional<Cliente> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByDocumento(String documento);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByDocumentoAndIdNot(String documento, Long id);
}
