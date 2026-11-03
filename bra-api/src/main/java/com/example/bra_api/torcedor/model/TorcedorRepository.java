package com.example.bra_api.torcedor.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório para operações de persistência da entidade Torcedor.
 */
@Repository
public interface TorcedorRepository extends JpaRepository<Torcedor, Long> {

    Optional<Torcedor> findByEmail(String email);

    Optional<Torcedor> findByNome(String nome);

    Optional<Torcedor> findByNomeOrEmail(String nome, String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}

