package com.tpi.logistica.clientes.repositories;

import com.tpi.logistica.clientes.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio para la entidad Cliente
 * PK: dni (String)
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, String> {
    Optional<Cliente> findByDni(String dni);
}
